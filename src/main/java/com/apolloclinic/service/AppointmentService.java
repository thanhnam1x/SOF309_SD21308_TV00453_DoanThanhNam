package com.apolloclinic.service;

import com.apolloclinic.config.AppConfig;
import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.model.ChuyenKhoa;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Service quản lý Đặt lịch khám:
 * - Kiểm tra xung đột khung giờ & giới hạn sức chứa (chống overbooking).
 * - Khởi tạo lịch hẹn + hóa đơn trong một transaction nguyên tử.
 * - Hủy, đổi lịch và cập nhật trạng thái lịch hẹn.
 */
public class AppointmentService {

    private final SchedulingDAO schedulingDAO;

    public AppointmentService() {
        this(new SchedulingDAO());
    }

    public AppointmentService(SchedulingDAO schedulingDAO) {
        this.schedulingDAO = schedulingDAO;
    }

    /**
     * Kiểm tra khung giờ còn chỗ, đúng bác sĩ, không đóng/khóa và bệnh nhân chưa đặt trùng.
     */
    public Map<String, Object> checkSlotAvailability(Long khungGioId, Long bacSiId, Long benhNhanId) {
        Map<String, Object> res = new HashMap<>();
        res.put("available", false);

        if (khungGioId == null) {
            res.put("error", "Thiếu thông tin khung giờ khám.");
            return res;
        }

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            return checkSlotAvailability(conn, khungGioId, bacSiId, benhNhanId, false);
        } catch (SQLException e) {
            e.printStackTrace();
            res.put("error", "Không thể kiểm tra trạng thái khung giờ: " + e.getMessage());
            return res;
        }
    }

    private Map<String, Object> checkSlotAvailability(Connection conn, Long khungGioId, Long bacSiId,
                                                      Long benhNhanId, boolean lockForUpdate) throws SQLException {
        Map<String, Object> res = new HashMap<>();
        res.put("available", false);

        String lockSlotSql = "SELECT suc_chua, trang_thai, bac_si_id FROM khung_gio_kham WHERE khung_gio_id = ?"
                + (lockForUpdate ? " FOR UPDATE" : "");
        String countBookedSql = "SELECT COUNT(*) FROM lich_hen WHERE khung_gio_id = ? AND trang_thai NOT IN ('DA_HUY', 'TU_CHOI')";
        String checkDupSql = "SELECT COUNT(*) FROM lich_hen WHERE khung_gio_id = ? AND benh_nhan_id = ? "
                + "AND trang_thai NOT IN ('DA_HUY', 'TU_CHOI')";

        int sucChua;
        String slotTrangThai;
        long slotBacSiId;
        try (PreparedStatement ps = conn.prepareStatement(lockSlotSql)) {
            ps.setLong(1, khungGioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    res.put("error", "Khung giờ khám không tồn tại.");
                    return res;
                }
                sucChua = rs.getInt("suc_chua");
                slotTrangThai = rs.getString("trang_thai");
                slotBacSiId = rs.getLong("bac_si_id");
            }
        }

        if ("DA_DAY".equals(slotTrangThai) || "DONG".equals(slotTrangThai)
                || "KHOA".equals(slotTrangThai) || "HUY".equals(slotTrangThai)) {
            res.put("error", "Khung giờ khám đã đầy hoặc đã đóng.");
            return res;
        }

        long effectiveBacSiId = (bacSiId != null) ? bacSiId : slotBacSiId;
        if (effectiveBacSiId != slotBacSiId) {
            res.put("error", "Khung giờ khám không thuộc bác sĩ đã chọn.");
            return res;
        }

        int booked = 0;
        try (PreparedStatement ps = conn.prepareStatement(countBookedSql)) {
            ps.setLong(1, khungGioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    booked = rs.getInt(1);
                }
            }
        }
        if (booked >= sucChua) {
            res.put("error", "Khung giờ khám đã hết chỗ (overbooking blocked).");
            return res;
        }

        if (benhNhanId != null) {
            int dupCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(checkDupSql)) {
                ps.setLong(1, khungGioId);
                ps.setLong(2, benhNhanId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        dupCount = rs.getInt(1);
                    }
                }
            }
            if (dupCount > 0) {
                res.put("error", "Bệnh nhân đã có lịch hẹn trong khung giờ này.");
                return res;
            }
        }

        res.put("available", true);
        res.put("sucChua", sucChua);
        res.put("booked", booked);
        res.put("effectiveBacSiId", effectiveBacSiId);
        return res;
    }

    /**
     * Đặt lịch khám và khởi tạo hóa đơn thanh toán trong một Transaction nguyên tử.
     */
    public Map<String, Object> createAppointmentBooking(Long benhNhanId, Long bacSiId, Long khungGioId,
                                                      List<Long> dichVuIds, String lyDoKham, String trieuChung,
                                                      Long nguoiThucHienId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (benhNhanId == null || khungGioId == null || dichVuIds == null || dichVuIds.isEmpty()) {
            result.put("error", "Thiếu thông tin bệnh nhân, khung giờ hoặc dịch vụ.");
            return result;
        }

        Set<Long> uniqueDichVuIds = new LinkedHashSet<>();
        for (Long id : dichVuIds) {
            if (id != null) {
                uniqueDichVuIds.add(id);
            }
        }
        if (uniqueDichVuIds.isEmpty()) {
            result.put("error", "Vui lòng chọn ít nhất một dịch vụ hợp lệ.");
            return result;
        }

        String insertLichHenSql = "INSERT INTO lich_hen (ma_lich_hen, benh_nhan_id, bac_si_id, khung_gio_id, "
                + "ly_do_kham, trieu_chung_ban_dau, trang_thai, kenh_dat, nguoi_xu_ly_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'CHO_XAC_NHAN', 'WEB', ?)";
        String findServicePriceSql = "SELECT dv.ten_dich_vu, bg.bang_gia_id, bg.don_gia "
                + "FROM dich_vu dv "
                + "LEFT JOIN bang_gia_dich_vu bg ON bg.bang_gia_id = ("
                + "  SELECT bg2.bang_gia_id FROM bang_gia_dich_vu bg2 "
                + "  WHERE bg2.dich_vu_id = dv.dich_vu_id "
                + "    AND bg2.hieu_luc_tu <= NOW() "
                + "    AND (bg2.hieu_luc_den IS NULL OR bg2.hieu_luc_den > NOW()) "
                + "  ORDER BY bg2.hieu_luc_tu DESC, bg2.bang_gia_id DESC LIMIT 1"
                + ") WHERE dv.dich_vu_id = ? AND dv.trang_thai = 'HOAT_DONG'";
        String insertDetailSql = "INSERT INTO chi_tiet_lich_hen "
                + "(lich_hen_id, dich_vu_id, bang_gia_id, ten_dich_vu_snapshot, don_gia, so_luong, thanh_tien) "
                + "VALUES (?, ?, ?, ?, ?, 1, ?)";
        String insertHistorySql = "INSERT INTO lich_su_lich_hen "
                + "(lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                + "VALUES (?, NULL, 'CHO_XAC_NHAN', 'DAT_LICH', ?, ?)";
        String markSlotFullSql = "UPDATE khung_gio_kham SET trang_thai = 'DA_DAY' WHERE khung_gio_id = ?";
        String insertHoaDonSql = "INSERT INTO hoa_don (ma_hoa_don, lich_hen_id, benh_nhan_id, tong_tien, "
                + "giam_gia, thue, phai_thanh_toan, trang_thai, nguoi_tao_id) "
                + "VALUES (?, ?, ?, ?, 0, 0, ?, 'CHUA_THANH_TOAN', ?)";
        String insertCthdSql = "INSERT INTO chi_tiet_hoa_don "
                + "(hoa_don_id, dich_vu_id, ten_hang_muc, so_luong, don_gia, thanh_tien) "
                + "VALUES (?, ?, ?, 1, ?, ?)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Map<String, Object> slotCheck = checkSlotAvailability(conn, khungGioId, bacSiId, benhNhanId, true);
                if (!Boolean.TRUE.equals(slotCheck.get("available"))) {
                    conn.rollback();
                    result.put("error", slotCheck.get("error"));
                    return result;
                }

                long effectiveBacSiId = ((Number) slotCheck.get("effectiveBacSiId")).longValue();
                int sucChua = ((Number) slotCheck.get("sucChua")).intValue();
                int booked = ((Number) slotCheck.get("booked")).intValue();

                String maLichHen = generateUniqueCode(
                        conn, "lich_hen", "ma_lich_hen", AppConfig.getAppointmentCodePrefix(), 8);

                long lichHenId;
                try (PreparedStatement ps = conn.prepareStatement(insertLichHenSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, maLichHen);
                    ps.setLong(2, benhNhanId);
                    ps.setLong(3, effectiveBacSiId);
                    ps.setLong(4, khungGioId);
                    if (lyDoKham != null) {
                        ps.setString(5, lyDoKham.trim());
                    } else {
                        ps.setNull(5, Types.VARCHAR);
                    }
                    if (trieuChung != null) {
                        ps.setString(6, trieuChung.trim());
                    } else {
                        ps.setNull(6, Types.VARCHAR);
                    }
                    if (nguoiThucHienId != null) {
                        ps.setLong(7, nguoiThucHienId);
                    } else {
                        ps.setNull(7, Types.BIGINT);
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không thể tạo bản ghi lịch hẹn.");
                        }
                        lichHenId = keys.getLong(1);
                    }
                }

                BigDecimal tongTien = BigDecimal.ZERO;
                List<Object[]> invoiceItems = new ArrayList<>();

                for (Long dvId : uniqueDichVuIds) {
                    String tenDv;
                    Long bangGiaId = null;
                    BigDecimal donGia;
                    try (PreparedStatement ps = conn.prepareStatement(findServicePriceSql)) {
                        ps.setLong(1, dvId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                conn.rollback();
                                result.put("error", "Dịch vụ ID " + dvId + " không tồn tại hoặc đã ngừng hoạt động.");
                                return result;
                            }
                            tenDv = rs.getString("ten_dich_vu");
                            long bgId = rs.getLong("bang_gia_id");
                            if (!rs.wasNull()) {
                                bangGiaId = bgId;
                            }
                            donGia = rs.getBigDecimal("don_gia");
                            if (donGia == null) {
                                donGia = AppConfig.getDefaultAppointmentFee();
                            }
                        }
                    }

                    try (PreparedStatement ps = conn.prepareStatement(insertDetailSql)) {
                        ps.setLong(1, lichHenId);
                        ps.setLong(2, dvId);
                        if (bangGiaId != null) {
                            ps.setLong(3, bangGiaId);
                        } else {
                            ps.setNull(3, Types.BIGINT);
                        }
                        ps.setString(4, tenDv);
                        ps.setBigDecimal(5, donGia);
                        ps.setBigDecimal(6, donGia);
                        ps.executeUpdate();
                    }

                    tongTien = tongTien.add(donGia);
                    invoiceItems.add(new Object[]{dvId, tenDv, donGia});
                }

                try (PreparedStatement ps = conn.prepareStatement(insertHistorySql)) {
                    ps.setLong(1, lichHenId);
                    if (lyDoKham != null) {
                        ps.setString(2, lyDoKham.trim());
                    } else {
                        ps.setNull(2, Types.VARCHAR);
                    }
                    if (nguoiThucHienId != null) {
                        ps.setLong(3, nguoiThucHienId);
                    } else {
                        ps.setNull(3, Types.BIGINT);
                    }
                    ps.executeUpdate();
                }

                if (booked + 1 >= sucChua) {
                    try (PreparedStatement ps = conn.prepareStatement(markSlotFullSql)) {
                        ps.setLong(1, khungGioId);
                        ps.executeUpdate();
                    }
                }

                String maHoaDon = generateUniqueCode(
                        conn, "hoa_don", "ma_hoa_don", AppConfig.getInvoicePrefix(), 8);
                long hoaDonId;
                try (PreparedStatement ps = conn.prepareStatement(insertHoaDonSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, maHoaDon);
                    ps.setLong(2, lichHenId);
                    ps.setLong(3, benhNhanId);
                    ps.setBigDecimal(4, tongTien);
                    ps.setBigDecimal(5, tongTien);
                    if (nguoiThucHienId != null) {
                        ps.setLong(6, nguoiThucHienId);
                    } else {
                        ps.setNull(6, Types.BIGINT);
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không thể khởi tạo hóa đơn.");
                        }
                        hoaDonId = keys.getLong(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertCthdSql)) {
                    for (Object[] item : invoiceItems) {
                        ps.setLong(1, hoaDonId);
                        ps.setLong(2, (Long) item[0]);
                        ps.setString(3, (String) item[1]);
                        ps.setBigDecimal(4, (BigDecimal) item[2]);
                        ps.setBigDecimal(5, (BigDecimal) item[2]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                result.put("success", true);
                result.put("lichHenId", lichHenId);
                result.put("maLichHen", maLichHen);
                result.put("hoaDonId", hoaDonId);
                result.put("maHoaDon", maHoaDon);
                result.put("tongTien", tongTien);
                return result;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                e.printStackTrace();
                result.put("error", "Lỗi hệ thống khi đặt lịch: " + e.getMessage());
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

    public boolean cancelAppointment(Long lichHenId, String reason, Long currentUserId) {
        if (lichHenId == null) {
            return false;
        }
        return updateAppointmentStatus(lichHenId, "DA_HUY", reason, currentUserId);
    }

    public Map<String, Object> rescheduleAppointment(Long lichHenId, Long newKhungGioId,
                                                     String reason, Long currentUserId) {
        return schedulingDAO.rescheduleAppointment(lichHenId, newKhungGioId, reason, currentUserId);
    }

    public boolean updateAppointmentStatus(Long lichHenId, String newStatus, String note, Long currentUserId) {
        if (lichHenId == null || newStatus == null) {
            return false;
        }
        String normalized = newStatus.trim().toUpperCase();
        boolean ok = schedulingDAO.updateAppointmentStatus(lichHenId, normalized, note, currentUserId);
        if (ok) {
            if ("DA_XAC_NHAN".equals(normalized) || "DA_TIEP_NHAN".equals(normalized)) {
                String source = "DA_TIEP_NHAN".equals(normalized) ? "Admin tiếp nhận" : "Admin duyệt lịch";
                enqueueAndNotifyDoctor(lichHenId, source);
            } else if ("TU_CHOI".equals(normalized) || "DA_HUY".equals(normalized) || "HOAN_THANH".equals(normalized)) {
                syncQueueAndNotifyOnStatusChange(lichHenId, normalized, note);
            }
        }
        return ok;
    }

    /**
     * Tự động đưa lịch hẹn đã xác nhận / thanh toán vào hàng đợi khám (hang_doi)
     * và gửi thông báo tức thời cho Bác sĩ lẫn Bệnh nhân.
     */
    public static void enqueueAndNotifyDoctor(Long lichHenId, String sourceLabel) {
        if (lichHenId == null) {
            return;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                enqueueAndNotifyDoctor(conn, lichHenId, sourceLabel);
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                e.printStackTrace();
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Thực thi trong cùng Connection transaction hiện hành để đảm bảo nguyên tử.
     */
    public static void enqueueAndNotifyDoctor(Connection conn, long lichHenId, String sourceLabel) throws SQLException {
        String infoSql = "SELECT lh.ma_lich_hen, lh.ly_do_kham, DATE(kg.thoi_gian_bat_dau) AS ngay_kham, "
                + "bn.ho_ten AS ten_bn, bn.tai_khoan_id AS bn_tk_id, "
                + "bs.ho_ten AS ten_bs, bs.tai_khoan_id AS bs_tk_id "
                + "FROM lich_hen lh "
                + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                + "JOIN bac_si bs ON lh.bac_si_id = bs.bac_si_id "
                + "LEFT JOIN khung_gio_kham kg ON lh.khung_gio_id = kg.khung_gio_id "
                + "WHERE lh.lich_hen_id = ?";

        String maLichHen;
        LocalDate ngayKham = LocalDate.now();
        String tenBn;
        Long bnTkId = null;
        String tenBs;
        Long bsTkId = null;

        try (PreparedStatement ps = conn.prepareStatement(infoSql)) {
            ps.setLong(1, lichHenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                maLichHen = rs.getString("ma_lich_hen");
                java.sql.Date sqlDate = rs.getDate("ngay_kham");
                if (sqlDate != null) {
                    ngayKham = sqlDate.toLocalDate();
                }
                tenBn = rs.getString("ten_bn");
                long bnId = rs.getLong("bn_tk_id");
                if (!rs.wasNull()) bnTkId = bnId;
                tenBs = rs.getString("ten_bs");
                long bsId = rs.getLong("bs_tk_id");
                if (!rs.wasNull()) bsTkId = bsId;
            }
        }

        // 1. Kiểm tra đã có trong hang_doi chưa; nếu chưa thì tự động xếp số thứ tự
        Long hangDoiId = null;
        Integer soThuTu = null;
        String currentQueueStatus = null;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT hang_doi_id, so_thu_tu, trang_thai FROM hang_doi WHERE lich_hen_id = ? LIMIT 1")) {
            ps.setLong(1, lichHenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    hangDoiId = rs.getLong("hang_doi_id");
                    soThuTu = rs.getInt("so_thu_tu");
                    currentQueueStatus = rs.getString("trang_thai");
                }
            }
        }

        if (hangDoiId == null) {
            int nextStt = 1;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(MAX(so_thu_tu), 0) + 1 FROM hang_doi WHERE ngay_kham = ? FOR UPDATE")) {
                ps.setDate(1, java.sql.Date.valueOf(ngayKham));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        nextStt = rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO hang_doi (lich_hen_id, so_thu_tu, ngay_kham, trang_thai, thoi_gian_checkin) "
                    + "VALUES (?, ?, ?, 'DANG_CHO', NOW())")) {
                ps.setLong(1, lichHenId);
                ps.setInt(2, nextStt);
                ps.setDate(3, java.sql.Date.valueOf(ngayKham));
                ps.executeUpdate();
            }
            soThuTu = nextStt;
        } else if ("HUY".equals(currentQueueStatus) || "BO_QUA".equals(currentQueueStatus)
                || "DA_KHAM".equals(currentQueueStatus)) {
            // Đồng bộ lại hàng đợi về DANG_CHO khi Admin duyệt/tiếp nhận lại lịch hẹn
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE hang_doi SET trang_thai = 'DANG_CHO', thoi_gian_checkin = COALESCE(thoi_gian_checkin, NOW()) WHERE hang_doi_id = ?")) {
                ps.setLong(1, hangDoiId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE luot_kham SET trang_thai = 'DANG_KHAM' WHERE lich_hen_id = ? AND trang_thai IN ('HOAN_THANH', 'TAM_DUNG')")) {
                ps.setLong(1, lichHenId);
                ps.executeUpdate();
            }
        }

        String label = (sourceLabel != null && !sourceLabel.isBlank()) ? sourceLabel : "Hệ thống";
        String notifSql = "INSERT INTO thong_bao (tai_khoan_id, tieu_de, noi_dung, loai_thong_bao, kenh, lien_ket, da_doc) "
                + "VALUES (?, ?, ?, 'LICH_HEN', 'TRONG_UNG_DUNG', ?, FALSE)";

        // 2. Gửi thông báo cho Bác sĩ
        if (bsTkId != null) {
            try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                ps.setLong(1, bsTkId);
                ps.setString(2, "Lịch khám #" + soThuTu + " - " + tenBn + " (" + label + ")");
                ps.setString(3, "Bệnh nhân " + tenBn + " (Mã lịch " + maLichHen + ") đã được cập nhật qua "
                        + label + ". Hàng đợi ngày " + ngayKham + " (STT #" + soThuTu + ") đã được đồng bộ.");
                ps.setString(4, "/doctor/queue");
                ps.executeUpdate();
            }
        }

        // 3. Gửi thông báo cho Bệnh nhân
        if (bnTkId != null) {
            try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                ps.setLong(1, bnTkId);
                ps.setString(2, "Xác nhận lịch khám thành công (#" + soThuTu + ")");
                ps.setString(3, "Lịch hẹn " + maLichHen + " với " + tenBs + " ngày " + ngayKham
                        + " đã được xác nhận (" + label + "). Số thứ tự khám của bạn là #" + soThuTu + ".");
                ps.setString(4, "/patient/appointments");
                ps.executeUpdate();
            }
        }
    }

    /**
     * Đồng bộ bảng hang_doi, luot_kham và gửi thông báo cho Bác sĩ & Bệnh nhân
     * khi Admin/Điều phối chuyển trạng thái sang TU_CHOI, DA_HUY hoặc HOAN_THANH.
     */
    private void syncQueueAndNotifyOnStatusChange(Long lichHenId, String newStatus, String note) {
        if (lichHenId == null || newStatus == null) {
            return;
        }
        String infoSql = "SELECT lh.ma_lich_hen, DATE(kg.thoi_gian_bat_dau) AS ngay_kham, "
                + "bn.ho_ten AS ten_bn, bn.tai_khoan_id AS bn_tk_id, "
                + "bs.ho_ten AS ten_bs, bs.tai_khoan_id AS bs_tk_id "
                + "FROM lich_hen lh "
                + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                + "JOIN bac_si bs ON lh.bac_si_id = bs.bac_si_id "
                + "LEFT JOIN khung_gio_kham kg ON lh.khung_gio_id = kg.khung_gio_id "
                + "WHERE lh.lich_hen_id = ?";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if ("TU_CHOI".equals(newStatus) || "DA_HUY".equals(newStatus)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE hang_doi SET trang_thai = 'HUY' WHERE lich_hen_id = ?")) {
                        ps.setLong(1, lichHenId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE luot_kham SET trang_thai = 'TAM_DUNG' WHERE lich_hen_id = ? AND trang_thai IN ('CHO_KHAM', 'DANG_KHAM')")) {
                        ps.setLong(1, lichHenId);
                        ps.executeUpdate();
                    }
                } else if ("HOAN_THANH".equals(newStatus)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE hang_doi SET trang_thai = 'DA_KHAM' WHERE lich_hen_id = ?")) {
                        ps.setLong(1, lichHenId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE luot_kham SET trang_thai = 'HOAN_THANH', thoi_gian_ket_thuc = COALESCE(thoi_gian_ket_thuc, NOW()) "
                            + "WHERE lich_hen_id = ? AND trang_thai <> 'HOAN_THANH'")) {
                        ps.setLong(1, lichHenId);
                        ps.executeUpdate();
                    }
                }

                String maLichHen = null;
                String tenBn = null;
                Long bnTkId = null;
                Long bsTkId = null;
                try (PreparedStatement ps = conn.prepareStatement(infoSql)) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            maLichHen = rs.getString("ma_lich_hen");
                            tenBn = rs.getString("ten_bn");
                            long bnId = rs.getLong("bn_tk_id");
                            if (!rs.wasNull()) bnTkId = bnId;
                            long bsId = rs.getLong("bs_tk_id");
                            if (!rs.wasNull()) bsTkId = bsId;
                        }
                    }
                }

                String statusText = "TU_CHOI".equals(newStatus) ? "Từ chối"
                        : "DA_HUY".equals(newStatus) ? "Đã hủy" : "Hoàn thành";
                String reasonPart = (note != null && !note.isBlank()) ? (" (Ghi chú: " + note.trim() + ")") : "";
                String notifSql = "INSERT INTO thong_bao (tai_khoan_id, tieu_de, noi_dung, loai_thong_bao, kenh, lien_ket, da_doc) "
                        + "VALUES (?, ?, ?, 'LICH_HEN', 'TRONG_UNG_DUNG', ?, FALSE)";

                if (bsTkId != null && maLichHen != null) {
                    try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                        ps.setLong(1, bsTkId);
                        ps.setString(2, "Cập nhật lịch hẹn " + maLichHen + ": " + statusText);
                        ps.setString(3, "Admin/Điều phối đã chuyển lịch hẹn " + maLichHen + " của bệnh nhân " + tenBn
                                + " sang trạng thái " + statusText + reasonPart + ". Trạng thái hàng đợi đã được đồng bộ.");
                        ps.setString(4, "/doctor/queue");
                        ps.executeUpdate();
                    }
                }
                if (bnTkId != null && maLichHen != null && ("TU_CHOI".equals(newStatus) || "DA_HUY".equals(newStatus))) {
                    try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                        ps.setLong(1, bnTkId);
                        ps.setString(2, "Lịch hẹn " + maLichHen + " đã " + statusText.toLowerCase());
                        ps.setString(3, "Lịch hẹn " + maLichHen + " của bạn đã được cập nhật sang trạng thái " + statusText + reasonPart + ".");
                        ps.setString(4, "/patient/appointments");
                        ps.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                e.printStackTrace();
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean approveScheduleAndGenerateSlots(Long lichLamViecId) {
        if (lichLamViecId == null) {
            return false;
        }
        return schedulingDAO.approveScheduleAndGenerateSlots(lichLamViecId);
    }

    public List<ChuyenKhoa> findAllChuyenKhoa() {
        return schedulingDAO.findAllChuyenKhoa();
    }

    public List<Map<String, Object>> findDichVuByChuyenKhoa(Long chuyenKhoaId) {
        return schedulingDAO.findDichVuByChuyenKhoa(chuyenKhoaId);
    }

    public List<Map<String, Object>> findAllDichVuWithPrice() {
        return schedulingDAO.findAllDichVuWithPrice();
    }

    public List<Map<String, Object>> findDoctorsByFilter(Long chuyenKhoaId, String keyword) {
        return schedulingDAO.findDoctorsByFilter(chuyenKhoaId, keyword);
    }

    public List<Map<String, Object>> findAvailableSlots(Long bacSiId, LocalDate ngayKham) {
        return schedulingDAO.findAvailableSlots(bacSiId, ngayKham);
    }

    public List<Map<String, Object>> findAppointmentsByPatient(Long benhNhanId) {
        return schedulingDAO.findAppointmentsByPatient(benhNhanId);
    }

    public List<Map<String, Object>> findAllAppointmentsForAdmin() {
        return schedulingDAO.findAllAppointmentsForAdmin();
    }

    public List<Map<String, Object>> findAllSchedulesWithDoctor() {
        return schedulingDAO.findAllSchedulesWithDoctor();
    }

    public List<Map<String, Object>> findAppointmentHistory(Long lichHenId) {
        return schedulingDAO.findAppointmentHistory(lichHenId);
    }

    private String generateUniqueCode(Connection conn, String table, String column, String prefix, int digits)
            throws SQLException {
        String checkSql = "SELECT 1 FROM " + table + " WHERE " + column + " = ? LIMIT 1";
        int bound = (int) Math.pow(10, digits);
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            for (int i = 0; i < 20; i++) {
                int num = ThreadLocalRandom.current().nextInt(bound);
                String code = prefix + String.format("%0" + digits + "d", num);
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        throw new SQLException("Không thể sinh mã duy nhất cho " + table + "." + column);
    }
}
