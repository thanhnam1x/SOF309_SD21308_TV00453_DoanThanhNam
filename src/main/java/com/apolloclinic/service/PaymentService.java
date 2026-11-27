package com.apolloclinic.service;

import com.apolloclinic.config.AppConfig;
import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.dao.PaymentDAO;
import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.util.ValidationUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service quản lý Thanh toán, Hóa đơn, Hoàn tiền và Xử lý SePay Webhook.
 * Sử dụng thông tin ngân hàng tập trung từ {@link AppConfig} (MB Bank - 0365283599).
 */
public class PaymentService {

    private static final Pattern MA_LICH_HEN_PATTERN = Pattern.compile("(APL\\d+)", Pattern.CASE_INSENSITIVE);

    private final PaymentDAO paymentDAO;
    private final SchedulingDAO schedulingDAO;

    public PaymentService() {
        this(new PaymentDAO(), new SchedulingDAO());
    }

    public PaymentService(PaymentDAO paymentDAO, SchedulingDAO schedulingDAO) {
        this.paymentDAO = paymentDAO;
        this.schedulingDAO = schedulingDAO;
    }

    // =========================================================================
    // SePay VietQR & Webhook Processing
    // =========================================================================

    /**
     * Tạo URL ảnh VietQR từ cấu hình AppConfig.
     */
    public String buildVietQrUrl(BigDecimal amount, String addInfo) {
        return AppConfig.buildVietQrUrl(amount, addInfo);
    }

    public String getBankBrand() {
        return AppConfig.getSepayBankBrand();
    }

    public String getBankAccountNumber() {
        return AppConfig.getSepayAccountNumber();
    }

    public String getBankAccountHolder() {
        return AppConfig.getSepayAccountHolder();
    }

    /**
     * Phân tích JSON payload từ SePay Webhook và thực hiện đối soát thanh toán tự động.
     */
    public Map<String, Object> processSePayWebhookPayload(String jsonPayload) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (ValidationUtil.isBlank(jsonPayload)) {
            result.put("error", "Empty payload");
            return result;
        }

        JsonObject json = JsonParser.parseString(jsonPayload).getAsJsonObject();
        String code = getJsonString(json, "code");
        String content = getJsonString(json, "content");

        String maThanhToan = extractMaLichHen(code);
        if (maThanhToan == null) {
            maThanhToan = extractMaLichHen(content);
        }
        if (maThanhToan == null) {
            maThanhToan = ValidationUtil.isNotBlank(code) ? code.trim() : content;
        }

        BigDecimal transferAmount = getJsonDecimal(json, "transferAmount");
        if (transferAmount == null) {
            transferAmount = getJsonDecimal(json, "amount");
        }
        if (transferAmount == null) {
            transferAmount = BigDecimal.ZERO;
        }

        String referenceCode = getJsonString(json, "referenceCode");
        if (ValidationUtil.isBlank(referenceCode)) {
            referenceCode = getJsonString(json, "id");
        }
        if (ValidationUtil.isBlank(referenceCode)) {
            referenceCode = "SEPAY-" + System.currentTimeMillis();
        }

        return processSePayWebhook(maThanhToan, transferAmount, referenceCode);
    }

    /**
     * Xử lý đối soát thanh toán SePay trong một Transaction nguyên tử (có kiểm tra idempotency).
     */
    public Map<String, Object> processSePayWebhook(String maThanhToan, BigDecimal soTien, String maGiaoDichNgoai) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (ValidationUtil.isBlank(maThanhToan)) {
            result.put("error", "Thiếu mã thanh toán.");
            return result;
        }

        String trimmedCode = maThanhToan.trim();
        String trimmedExtId = ValidationUtil.isNotBlank(maGiaoDichNgoai) ? maGiaoDichNgoai.trim() : null;

        String checkExtSql = "SELECT giao_dich_id, hoa_don_id FROM giao_dich "
                + "WHERE nha_cung_cap = 'SEPAY' AND ma_giao_dich_ngoai = ? LIMIT 1";
        String lockInvoiceSql = "SELECT hd.hoa_don_id, hd.ma_hoa_don, hd.phai_thanh_toan, hd.trang_thai AS trang_thai_hd, "
                + "lh.lich_hen_id, lh.ma_lich_hen, lh.trang_thai AS trang_thai_lh "
                + "FROM hoa_don hd "
                + "JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id "
                + "WHERE lh.ma_lich_hen = ? OR hd.ma_hoa_don = ? FOR UPDATE";
        String insertGdSql = "INSERT INTO giao_dich "
                + "(hoa_don_id, ma_giao_dich_ngoai, phuong_thuc, nha_cung_cap, ma_thanh_toan, "
                + "loai_giao_dich, thoi_gian_giao_dich, so_tien, trang_thai, idempotency_key) "
                + "VALUES (?, ?, 'CHUYEN_KHOAN', 'SEPAY', ?, 'TIEN_VAO', NOW(), ?, 'THANH_CONG', ?)";
        String updateHdSql = "UPDATE hoa_don SET trang_thai = 'DA_THANH_TOAN' WHERE hoa_don_id = ?";
        String updateLhSql = "UPDATE lich_hen SET trang_thai = 'DA_XAC_NHAN' "
                + "WHERE lich_hen_id = ? AND trang_thai = 'CHO_XAC_NHAN'";
        String insertHistorySql = "INSERT INTO lich_su_lich_hen "
                + "(lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                + "VALUES (?, 'CHO_XAC_NHAN', 'DA_XAC_NHAN', 'THANH_TOAN_SEPAY', ?, NULL)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (trimmedExtId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(checkExtSql)) {
                        ps.setString(1, trimmedExtId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                conn.rollback();
                                result.put("success", true);
                                result.put("idempotent", true);
                                result.put("hoaDonId", rs.getLong("hoa_don_id"));
                                result.put("message", "Giao dịch đã được xử lý trước đó.");
                                return result;
                            }
                        }
                    }
                }

                long hoaDonId;
                String maHoaDon;
                BigDecimal phaiThanhToan;
                String trangThaiHd;
                long lichHenId;
                String maLichHen;

                try (PreparedStatement ps = conn.prepareStatement(lockInvoiceSql)) {
                    ps.setString(1, trimmedCode);
                    ps.setString(2, trimmedCode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("error", "Không tìm thấy hóa đơn hoặc lịch hẹn khớp mã thanh toán.");
                            return result;
                        }
                        hoaDonId = rs.getLong("hoa_don_id");
                        maHoaDon = rs.getString("ma_hoa_don");
                        phaiThanhToan = rs.getBigDecimal("phai_thanh_toan");
                        trangThaiHd = rs.getString("trang_thai_hd");
                        lichHenId = rs.getLong("lich_hen_id");
                        maLichHen = rs.getString("ma_lich_hen");
                    }
                }

                if ("DA_THANH_TOAN".equals(trangThaiHd)) {
                    conn.rollback();
                    result.put("success", true);
                    result.put("idempotent", true);
                    result.put("hoaDonId", hoaDonId);
                    result.put("lichHenId", lichHenId);
                    result.put("maLichHen", maLichHen);
                    result.put("maHoaDon", maHoaDon);
                    result.put("message", "Hóa đơn đã được thanh toán trước đó.");
                    return result;
                }

                if (soTien != null && phaiThanhToan != null && soTien.compareTo(phaiThanhToan) < 0) {
                    conn.rollback();
                    result.put("error", "Số tiền chuyển khoản nhỏ hơn số tiền phải thanh toán.");
                    return result;
                }

                BigDecimal amountToRecord = (soTien != null) ? soTien : phaiThanhToan;
                String idempotencyKey = (trimmedExtId != null) ? "SEPAY_" + trimmedExtId : null;

                try (PreparedStatement ps = conn.prepareStatement(insertGdSql)) {
                    ps.setLong(1, hoaDonId);
                    if (trimmedExtId != null) {
                        ps.setString(2, trimmedExtId);
                    } else {
                        ps.setNull(2, Types.VARCHAR);
                    }
                    ps.setString(3, trimmedCode);
                    ps.setBigDecimal(4, amountToRecord);
                    if (idempotencyKey != null) {
                        ps.setString(5, idempotencyKey);
                    } else {
                        ps.setNull(5, Types.VARCHAR);
                    }
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateHdSql)) {
                    ps.setLong(1, hoaDonId);
                    ps.executeUpdate();
                }

                int updatedLh;
                try (PreparedStatement ps = conn.prepareStatement(updateLhSql)) {
                    ps.setLong(1, lichHenId);
                    updatedLh = ps.executeUpdate();
                }

                if (updatedLh > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(insertHistorySql)) {
                        ps.setLong(1, lichHenId);
                        ps.setString(2, "Thanh toán tự động SePay (" + AppConfig.getSepayBankBrand()
                                + " " + AppConfig.getSepayAccountNumber() + ")");
                        ps.executeUpdate();
                    }
                }

                // Tự động đưa bệnh nhân vào hàng đợi khám của Bác sĩ & gửi thông báo
                AppointmentService.enqueueAndNotifyDoctor(conn, lichHenId, "SePay VietQR");

                conn.commit();
                result.put("success", true);
                result.put("hoaDonId", hoaDonId);
                result.put("maHoaDon", maHoaDon);
                result.put("lichHenId", lichHenId);
                result.put("maLichHen", maLichHen);
                result.put("soTien", amountToRecord);
                return result;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                e.printStackTrace();
                result.put("error", "Lỗi khi xử lý webhook thanh toán: " + e.getMessage());
                return result;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("error", "Không thể kết nối cơ sở dữ liệu.");
            return result;
        }
    }

    // =========================================================================
    // Invoice & Payment Management
    // =========================================================================

    public Map<String, Object> findPaymentInfoByMaLichHen(String maLichHen) {
        if (ValidationUtil.isBlank(maLichHen)) {
            return null;
        }
        return schedulingDAO.findPaymentInfoByMaLichHen(maLichHen.trim());
    }

    public List<Map<String, Object>> findAllInvoices(String keyword, String status) {
        return paymentDAO.findAllInvoices(keyword, status);
    }

    public List<Map<String, Object>> findInvoicesByPatient(Long benhNhanId) {
        return paymentDAO.findInvoicesByPatient(benhNhanId);
    }

    public Map<String, Object> findInvoiceDetailById(Long hoaDonId) {
        return paymentDAO.findInvoiceDetailById(hoaDonId);
    }

    public Map<String, Object> createInvoice(Long lichHenId, Long benhNhanId, BigDecimal giamGia,
                                             BigDecimal thue, List<Map<String, Object>> items,
                                             Long nguoiTaoId) {
        return paymentDAO.createInvoice(lichHenId, benhNhanId, giamGia, thue, items, nguoiTaoId);
    }

    public boolean updateInvoiceStatus(Long hoaDonId, String newStatus) {
        return paymentDAO.updateInvoiceStatus(hoaDonId, newStatus);
    }

    public Map<String, Object> payWithCash(Long hoaDonId, BigDecimal soTien, String ghiChu, Long thuNganId) {
        Map<String, Object> res = paymentDAO.payWithCash(hoaDonId, soTien, ghiChu, thuNganId);
        if (Boolean.TRUE.equals(res.get("success")) && hoaDonId != null) {
            Map<String, Object> detail = paymentDAO.findInvoiceDetailById(hoaDonId);
            if (detail != null && detail.get("lichHenId") instanceof Number) {
                long lhId = ((Number) detail.get("lichHenId")).longValue();
                AppointmentService.enqueueAndNotifyDoctor(lhId, "Tiền mặt tại quầy");
            }
        }
        return res;
    }

    public List<Map<String, Object>> findAllTransactions(String keyword, String phuongThuc, String trangThai) {
        return paymentDAO.findAllTransactions(keyword, phuongThuc, trangThai);
    }

    public List<Map<String, Object>> findTransactionsByInvoice(Long hoaDonId) {
        return paymentDAO.findTransactionsByInvoice(hoaDonId);
    }

    public Map<String, Object> requestRefund(Long giaoDichId, BigDecimal soTien, String lyDo, Long nguoiDuyetId) {
        return paymentDAO.requestRefund(giaoDichId, soTien, lyDo, nguoiDuyetId);
    }

    public List<Map<String, Object>> findAllRefunds() {
        return paymentDAO.findAllRefunds();
    }

    public Map<String, Object> getRevenueSummary(LocalDate fromDate, LocalDate toDate) {
        return paymentDAO.getRevenueSummary(fromDate, toDate);
    }

    // =========================================================================
    // JSON & Code Extraction Helpers
    // =========================================================================

    private String extractMaLichHen(String text) {
        if (ValidationUtil.isBlank(text)) {
            return null;
        }
        Matcher matcher = MA_LICH_HEN_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).toUpperCase();
        }
        return null;
    }

    private String getJsonString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        JsonElement el = obj.get(key);
        return el.isJsonPrimitive() ? el.getAsString() : el.toString();
    }

    private BigDecimal getJsonDecimal(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        try {
            return obj.get(key).getAsBigDecimal();
        } catch (Exception e) {
            String raw = getJsonString(obj, key);
            if (ValidationUtil.isBlank(raw)) {
                return null;
            }
            try {
                return new BigDecimal(raw.trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
    }
}
