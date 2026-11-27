package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * DAO cho Module 2: Quản lý Thanh toán & Hóa đơn & Doanh thu.
 * Bảng liên quan: hoa_don, chi_tiet_hoa_don, giao_dich, hoan_tien, lich_hen, benh_nhan, tai_khoan.
 */
public class PaymentDAO {

    // =========================================================================
    // 1. INVOICES (hoa_don, chi_tiet_hoa_don)
    // =========================================================================

    /**
     * Tìm kiếm danh sách hóa đơn theo từ khóa (mã HĐ, mã lịch hẹn, tên bệnh nhân, SĐT) và trạng thái.
     *
     * @param keyword từ khóa tìm kiếm (có thể null hoặc rỗng)
     * @param status  trạng thái hóa đơn (có thể null hoặc rỗng)
     * @return danh sách Map chứa thông tin hóa đơn
     */
    public List<Map<String, Object>> findAllInvoices(String keyword, String status) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    hd.hoa_don_id, ")
           .append("    hd.ma_hoa_don, ")
           .append("    hd.lich_hen_id, ")
           .append("    lh.ma_lich_hen, ")
           .append("    hd.benh_nhan_id, ")
           .append("    bn.ho_ten AS ten_benh_nhan, ")
           .append("    COALESCE(tk_bn.so_dien_thoai, bn.sdt_nguoi_lien_he) AS so_dien_thoai, ")
           .append("    hd.tong_tien, ")
           .append("    hd.giam_gia, ")
           .append("    hd.thue, ")
           .append("    hd.phai_thanh_toan, ")
           .append("    hd.trang_thai, ")
           .append("    hd.ngay_phat_hanh, ")
           .append("    hd.nguoi_tao_id, ")
           .append("    COALESCE(bs_tao.ho_ten, bn_tao.ho_ten, tk_tao.ten_dang_nhap, 'Hệ thống') AS nguoi_tao_ten, ")
           .append("    COALESCE((SELECT SUM(gd.so_tien) FROM giao_dich gd WHERE gd.hoa_don_id = hd.hoa_don_id AND gd.trang_thai = 'THANH_CONG'), 0) AS da_thanh_toan ")
           .append("FROM hoa_don hd ")
           .append("JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id ")
           .append("JOIN tai_khoan tk_bn ON bn.tai_khoan_id = tk_bn.tai_khoan_id ")
           .append("LEFT JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id ")
           .append("LEFT JOIN tai_khoan tk_tao ON hd.nguoi_tao_id = tk_tao.tai_khoan_id ")
           .append("LEFT JOIN bac_si bs_tao ON tk_tao.tai_khoan_id = bs_tao.tai_khoan_id ")
           .append("LEFT JOIN benh_nhan bn_tao ON tk_tao.tai_khoan_id = bn_tao.tai_khoan_id ")
           .append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append("AND (hd.ma_hoa_don LIKE ? OR lh.ma_lich_hen LIKE ? OR bn.ho_ten LIKE ? OR tk_bn.so_dien_thoai LIKE ? OR bn.sdt_nguoi_lien_he LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND hd.trang_thai = ? ");
            params.add(status.trim());
        }

        sql.append("ORDER BY hd.hoa_don_id DESC");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapInvoiceRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Tìm danh sách hóa đơn theo bệnh nhân.
     *
     * @param benhNhanId ID bệnh nhân
     * @return danh sách hóa đơn
     */
    public List<Map<String, Object>> findInvoicesByPatient(Long benhNhanId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (benhNhanId == null) {
            return list;
        }

        String sql = "SELECT "
                   + "    hd.hoa_don_id, "
                   + "    hd.ma_hoa_don, "
                   + "    hd.lich_hen_id, "
                   + "    lh.ma_lich_hen, "
                   + "    hd.benh_nhan_id, "
                   + "    bn.ho_ten AS ten_benh_nhan, "
                   + "    COALESCE(tk_bn.so_dien_thoai, bn.sdt_nguoi_lien_he) AS so_dien_thoai, "
                   + "    hd.tong_tien, "
                   + "    hd.giam_gia, "
                   + "    hd.thue, "
                   + "    hd.phai_thanh_toan, "
                   + "    hd.trang_thai, "
                   + "    hd.ngay_phat_hanh, "
                   + "    hd.nguoi_tao_id, "
                   + "    COALESCE(bs_tao.ho_ten, bn_tao.ho_ten, tk_tao.ten_dang_nhap, 'Hệ thống') AS nguoi_tao_ten, "
                   + "    COALESCE((SELECT SUM(gd.so_tien) FROM giao_dich gd WHERE gd.hoa_don_id = hd.hoa_don_id AND gd.trang_thai = 'THANH_CONG'), 0) AS da_thanh_toan "
                   + "FROM hoa_don hd "
                   + "JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id "
                   + "JOIN tai_khoan tk_bn ON bn.tai_khoan_id = tk_bn.tai_khoan_id "
                   + "LEFT JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id "
                   + "LEFT JOIN tai_khoan tk_tao ON hd.nguoi_tao_id = tk_tao.tai_khoan_id "
                   + "LEFT JOIN bac_si bs_tao ON tk_tao.tai_khoan_id = bs_tao.tai_khoan_id "
                   + "LEFT JOIN benh_nhan bn_tao ON tk_tao.tai_khoan_id = bn_tao.tai_khoan_id "
                   + "WHERE hd.benh_nhan_id = ? "
                   + "ORDER BY hd.hoa_don_id DESC";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, benhNhanId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapInvoiceRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Lấy thông tin chi tiết một hóa đơn, bao gồm danh sách items (chi_tiet_hoa_don)
     * và danh sách giao dịch (giao_dich) cùng lịch sử hoàn tiền (hoan_tien).
     *
     * @param hoaDonId ID hóa đơn
     * @return Map chứa thông tin chi tiết hoặc null nếu không tìm thấy
     */
    public Map<String, Object> findInvoiceDetailById(Long hoaDonId) {
        if (hoaDonId == null) {
            return null;
        }

        String sqlHeader = "SELECT "
                         + "    hd.hoa_don_id, "
                         + "    hd.ma_hoa_don, "
                         + "    hd.lich_hen_id, "
                         + "    lh.ma_lich_hen, "
                         + "    lh.ngay_dat AS ngay_kham, "
                         + "    hd.benh_nhan_id, "
                         + "    bn.ma_benh_nhan, "
                         + "    bn.ho_ten AS ten_benh_nhan, "
                         + "    bn.ngay_sinh, "
                         + "    bn.gioi_tinh, "
                         + "    COALESCE(tk_bn.so_dien_thoai, bn.sdt_nguoi_lien_he) AS so_dien_thoai, "
                         + "    tk_bn.email, "
                         + "    bn.dia_chi_chi_tiet AS dia_chi, "
                         + "    hd.tong_tien, "
                         + "    hd.giam_gia, "
                         + "    hd.thue, "
                         + "    hd.phai_thanh_toan, "
                         + "    hd.trang_thai, "
                         + "    hd.ngay_phat_hanh, "
                         + "    hd.nguoi_tao_id, "
                         + "    COALESCE(bs_tao.ho_ten, bn_tao.ho_ten, tk_tao.ten_dang_nhap, 'Hệ thống') AS nguoi_tao_ten "
                         + "FROM hoa_don hd "
                         + "JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id "
                         + "JOIN tai_khoan tk_bn ON bn.tai_khoan_id = tk_bn.tai_khoan_id "
                         + "LEFT JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id "
                         + "LEFT JOIN tai_khoan tk_tao ON hd.nguoi_tao_id = tk_tao.tai_khoan_id "
                         + "LEFT JOIN bac_si bs_tao ON tk_tao.tai_khoan_id = bs_tao.tai_khoan_id "
                         + "LEFT JOIN benh_nhan bn_tao ON tk_tao.tai_khoan_id = bn_tao.tai_khoan_id "
                         + "WHERE hd.hoa_don_id = ?";

        String sqlItems = "SELECT chi_tiet_hoa_don_id, hoa_don_id, dich_Vu_id, ten_hang_muc, so_luong, don_gia, thanh_tien "
                        + "FROM chi_tiet_hoa_don WHERE hoa_don_id = ? ORDER BY chi_tiet_hoa_don_id ASC";

        String sqlTransactions = "SELECT giao_dich_id, hoa_don_id, ma_giao_dich_ngoai, phuong_thuc, nha_cung_cap, "
                               + "       ma_thanh_toan, ma_tham_chieu_ngan_hang, ngan_hang, noi_dung_chuyen_khoan, "
                               + "       loai_giao_dich, so_tien, trang_thai, thoi_gian_giao_dich, thoi_gian_tao "
                               + "FROM giao_dich WHERE hoa_don_id = ? ORDER BY giao_dich_id DESC";

        String sqlRefunds = "SELECT ht.hoan_tien_id, ht.giao_dich_id, ht.ma_hoan_tien_ngoai, ht.so_tien, ht.ly_do, ht.trang_thai, "
                          + "       ht.thoi_gian_tao, COALESCE(bs.ho_ten, bn.ho_ten, tk.ten_dang_nhap, 'Quản trị viên') AS nguoi_duyet_ten "
                          + "FROM hoan_tien ht "
                          + "JOIN giao_dich gd ON ht.giao_dich_id = gd.giao_dich_id "
                          + "LEFT JOIN tai_khoan tk ON ht.nguoi_duyet_id = tk.tai_khoan_id "
                          + "LEFT JOIN bac_si bs ON tk.tai_khoan_id = bs.tai_khoan_id "
                          + "LEFT JOIN benh_nhan bn ON tk.tai_khoan_id = bn.tai_khoan_id "
                          + "WHERE gd.hoa_don_id = ? ORDER BY ht.hoan_tien_id DESC";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            Map<String, Object> detail = null;

            // 1. Fetch header
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setLong(1, hoaDonId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        detail = new HashMap<>();
                        detail.put("hoaDonId", rs.getLong("hoa_don_id"));
                        detail.put("maHoaDon", rs.getString("ma_hoa_don"));
                        detail.put("lichHenId", rs.getLong("lich_hen_id"));
                        detail.put("maLichHen", rs.getString("ma_lich_hen"));

                        Timestamp ngayKham = rs.getTimestamp("ngay_kham");
                        detail.put("ngayKham", ngayKham != null ? ngayKham.toLocalDateTime() : null);

                        detail.put("benhNhanId", rs.getLong("benh_nhan_id"));
                        detail.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                        detail.put("tenBenhNhan", rs.getString("ten_benh_nhan"));

                        Date ngaySinh = rs.getDate("ngay_sinh");
                        detail.put("ngaySinh", ngaySinh != null ? ngaySinh.toLocalDate() : null);
                        detail.put("gioiTinh", rs.getString("gioi_tinh"));
                        detail.put("soDienThoai", rs.getString("so_dien_thoai"));
                        detail.put("email", rs.getString("email"));
                        detail.put("diaChi", rs.getString("dia_chi"));

                        BigDecimal tongTien = rs.getBigDecimal("tong_tien");
                        BigDecimal giamGia = rs.getBigDecimal("giam_gia");
                        BigDecimal thue = rs.getBigDecimal("thue");
                        BigDecimal phaiThanhToan = rs.getBigDecimal("phai_thanh_toan");

                        detail.put("tongTien", tongTien != null ? tongTien : BigDecimal.ZERO);
                        detail.put("giamGia", giamGia != null ? giamGia : BigDecimal.ZERO);
                        detail.put("thue", thue != null ? thue : BigDecimal.ZERO);
                        detail.put("phaiThanhToan", phaiThanhToan != null ? phaiThanhToan : BigDecimal.ZERO);

                        detail.put("trangThai", rs.getString("trang_thai"));

                        Timestamp ngayPhatHanh = rs.getTimestamp("ngay_phat_hanh");
                        detail.put("ngayPhatHanh", ngayPhatHanh != null ? ngayPhatHanh.toLocalDateTime() : null);
                        detail.put("ngayPhatHanhDate", ngayPhatHanh);

                        detail.put("nguoiTaoId", rs.getLong("nguoi_tao_id"));
                        detail.put("nguoiTaoTen", rs.getString("nguoi_tao_ten"));
                    }
                }
            }

            if (detail == null) {
                return null;
            }

            // 2. Fetch items
            List<Map<String, Object>> items = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlItems)) {
                ps.setLong(1, hoaDonId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("chiTietHoaDonId", rs.getLong("chi_tiet_hoa_don_id"));
                        item.put("hoaDonId", rs.getLong("hoa_don_id"));
                        long dvId = rs.getLong("dich_vu_id");
                        item.put("dichVuId", rs.wasNull() ? null : dvId);
                        item.put("tenHangMuc", rs.getString("ten_hang_muc"));
                        item.put("soLuong", rs.getBigDecimal("so_luong"));
                        item.put("donGia", rs.getBigDecimal("don_gia"));
                        item.put("thanhTien", rs.getBigDecimal("thanh_tien"));
                        items.add(item);
                    }
                }
            }
            detail.put("items", items);

            // 3. Fetch transactions
            List<Map<String, Object>> transactions = new ArrayList<>();
            BigDecimal totalPaid = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement(sqlTransactions)) {
                ps.setLong(1, hoaDonId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> tx = new HashMap<>();
                        tx.put("giaoDichId", rs.getLong("giao_dich_id"));
                        tx.put("hoaDonId", rs.getLong("hoa_don_id"));
                        tx.put("maGiaoDichNgoai", rs.getString("ma_giao_dich_ngoai"));
                        tx.put("phuongThuc", rs.getString("phuong_thuc"));
                        tx.put("nhaCungCap", rs.getString("nha_cung_cap"));
                        tx.put("maThanhToan", rs.getString("ma_thanh_toan"));
                        tx.put("maThamChieuNganHang", rs.getString("ma_tham_chieu_ngan_hang"));
                        tx.put("nganHang", rs.getString("ngan_hang"));
                        tx.put("noiDungChuyenKhoan", rs.getString("noi_dung_chuyen_khoan"));
                        tx.put("loaiGiaoDich", rs.getString("loai_giao_dich"));

                        BigDecimal soTien = rs.getBigDecimal("so_tien");
                        tx.put("soTien", soTien != null ? soTien : BigDecimal.ZERO);
                        String txStatus = rs.getString("trang_thai");
                        tx.put("trangThai", txStatus);

                        if ("THANH_CONG".equals(txStatus) && soTien != null) {
                            totalPaid = totalPaid.add(soTien);
                        }

                        Timestamp tgGd = rs.getTimestamp("thoi_gian_giao_dich");
                        tx.put("thoiGianGiaoDich", tgGd != null ? tgGd.toLocalDateTime() : null);
                        tx.put("thoiGianGiaoDichDate", tgGd);

                        Timestamp tgTao = rs.getTimestamp("thoi_gian_tao");
                        tx.put("thoiGianTao", tgTao != null ? tgTao.toLocalDateTime() : null);

                        transactions.add(tx);
                    }
                }
            }
            detail.put("transactions", transactions);
            detail.put("daThanhToan", totalPaid);

            // 4. Fetch refunds
            List<Map<String, Object>> refunds = new ArrayList<>();
            BigDecimal totalRefunded = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement(sqlRefunds)) {
                ps.setLong(1, hoaDonId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> rf = new HashMap<>();
                        rf.put("hoanTienId", rs.getLong("hoan_tien_id"));
                        rf.put("giaoDichId", rs.getLong("giao_dich_id"));
                        rf.put("maHoanTienNgoai", rs.getString("ma_hoan_tien_ngoai"));

                        BigDecimal soTien = rs.getBigDecimal("so_tien");
                        rf.put("soTien", soTien != null ? soTien : BigDecimal.ZERO);
                        rf.put("lyDo", rs.getString("ly_do"));
                        String rfStatus = rs.getString("trang_thai");
                        rf.put("trangThai", rfStatus);

                        if ("THANH_CONG".equals(rfStatus) && soTien != null) {
                            totalRefunded = totalRefunded.add(soTien);
                        }

                        rf.put("nguoiDuyetTen", rs.getString("nguoi_duyet_ten"));
                        Timestamp tgTao = rs.getTimestamp("thoi_gian_tao");
                        rf.put("thoiGianTao", tgTao != null ? tgTao.toLocalDateTime() : null);

                        refunds.add(rf);
                    }
                }
            }
            detail.put("refunds", refunds);
            detail.put("daHoanTien", totalRefunded);

            BigDecimal phaiThanhToan = (BigDecimal) detail.get("phaiThanhToan");
            BigDecimal conLai = phaiThanhToan.subtract(totalPaid);
            if (conLai.compareTo(BigDecimal.ZERO) < 0) {
                conLai = BigDecimal.ZERO;
            }
            detail.put("conLai", conLai);

            return detail;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Tạo mới hóa đơn kèm chi tiết hóa đơn trong một transaction duy nhất.
     * Tự động sinh mã hóa đơn định dạng HD-yyyy-XXXX.
     *
     * @param lichHenId   ID lịch hẹn
     * @param benhNhanId  ID bệnh nhân
     * @param giamGia     tiền giảm giá (nếu có)
     * @param thue        thuế VAT (nếu có)
     * @param items       danh sách hạng mục/dịch vụ (dichVuId, tenHangMuc, soLuong, donGia, thanhTien)
     * @param nguoiTaoId  ID người lập hóa đơn
     * @return Map chứa kết quả tạo hóa đơn
     */
    public Map<String, Object> createInvoice(Long lichHenId, Long benhNhanId, BigDecimal giamGia,
                                             BigDecimal thue, List<Map<String, Object>> items,
                                             Long nguoiTaoId) {
        Map<String, Object> result = new HashMap<>();

        if (lichHenId == null || benhNhanId == null || items == null || items.isEmpty()) {
            result.put("success", false);
            result.put("error", "Dữ liệu lịch hẹn, bệnh nhân hoặc danh sách hạng mục không hợp lệ.");
            return result;
        }

        BigDecimal discount = giamGia != null ? giamGia : BigDecimal.ZERO;
        BigDecimal tax = thue != null ? thue : BigDecimal.ZERO;

        BigDecimal tongTien = BigDecimal.ZERO;
        for (Map<String, Object> it : items) {
            BigDecimal thanhTien = parseBigDecimal(it.get("thanhTien"));
            if (thanhTien == null) {
                BigDecimal qty = parseBigDecimal(it.get("soLuong"));
                if (qty == null) qty = BigDecimal.ONE;
                BigDecimal price = parseBigDecimal(it.get("donGia"));
                if (price == null) price = BigDecimal.ZERO;
                thanhTien = qty.multiply(price);
                it.put("thanhTien", thanhTien);
            }
            tongTien = tongTien.add(thanhTien);
        }

        BigDecimal phaiThanhToan = tongTien.subtract(discount).add(tax);
        if (phaiThanhToan.compareTo(BigDecimal.ZERO) < 0) {
            phaiThanhToan = BigDecimal.ZERO;
        }

        String insertHdSql = "INSERT INTO hoa_don (ma_hoa_don, lich_hen_id, benh_nhan_id, tong_tien, "
                           + "giam_gia, thue, phai_thanh_toan, trang_thai, ngay_phat_hanh, nguoi_tao_id) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, 'CHUA_THANH_TOAN', NOW(), ?)";

        String insertCthdSql = "INSERT INTO chi_tiet_hoa_don (hoa_don_id, dich_vu_id, ten_hang_muc, so_luong, don_gia, thanh_tien) "
                             + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                int year = LocalDate.now().getYear();
                String maHoaDon = generateMaHoaDon(conn, year);

                long hoaDonId;
                try (PreparedStatement ps = conn.prepareStatement(insertHdSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, maHoaDon);
                    ps.setLong(2, lichHenId);
                    ps.setLong(3, benhNhanId);
                    ps.setBigDecimal(4, tongTien);
                    ps.setBigDecimal(5, discount);
                    ps.setBigDecimal(6, tax);
                    ps.setBigDecimal(7, phaiThanhToan);
                    if (nguoiTaoId != null) {
                        ps.setLong(8, nguoiTaoId);
                    } else {
                        ps.setNull(8, Types.BIGINT);
                    }
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            hoaDonId = rs.getLong(1);
                        } else {
                            conn.rollback();
                            result.put("success", false);
                            result.put("error", "Không thể lấy ID hóa đơn vừa tạo.");
                            return result;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertCthdSql)) {
                    for (Map<String, Object> it : items) {
                        ps.setLong(1, hoaDonId);
                        Object dvIdObj = it.get("dichVuId");
                        if (dvIdObj != null) {
                            ps.setLong(2, Long.parseLong(dvIdObj.toString()));
                        } else {
                            ps.setNull(2, Types.BIGINT);
                        }
                        ps.setString(3, String.valueOf(it.get("tenHangMuc")));

                        BigDecimal qty = parseBigDecimal(it.get("soLuong"));
                        ps.setBigDecimal(4, qty != null ? qty : BigDecimal.ONE);

                        BigDecimal price = parseBigDecimal(it.get("donGia"));
                        ps.setBigDecimal(5, price != null ? price : BigDecimal.ZERO);

                        BigDecimal sub = parseBigDecimal(it.get("thanhTien"));
                        ps.setBigDecimal(6, sub != null ? sub : BigDecimal.ZERO);

                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();

                result.put("success", true);
                result.put("hoaDonId", hoaDonId);
                result.put("maHoaDon", maHoaDon);
                result.put("tongTien", tongTien);
                result.put("giamGia", discount);
                result.put("thue", tax);
                result.put("phaiThanhToan", phaiThanhToan);
                result.put("trangThai", "CHUA_THANH_TOAN");
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("success", false);
                result.put("error", "Lỗi cơ sở dữ liệu khi tạo hóa đơn: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("error", "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            return result;
        }
    }

    /**
     * Cập nhật trạng thái của hóa đơn.
     *
     * @param hoaDonId  ID hóa đơn
     * @param newStatus trạng thái mới
     * @return true nếu cập nhật thành công
     */
    public boolean updateInvoiceStatus(Long hoaDonId, String newStatus) {
        if (hoaDonId == null || newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }

        String sql = "UPDATE hoa_don SET trang_thai = ? WHERE hoa_don_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================================
    // 2. TRANSACTIONS & CASH PAYMENT (giao_dich)
    // =========================================================================

    /**
     * Thu tiền mặt tại quầy cho hóa đơn:
     * - Thêm giao dịch TIEN_MAT, NOI_BO, THANH_CONG.
     * - Tính tổng tiền đã trả, cập nhật hóa đơn DA_THANH_TOAN hoặc THANH_TOAN_MOT_PHAN.
     * - Cập nhật trạng thái lịch hẹn thành DA_XAC_NHAN nếu đang ở CHO_XAC_NHAN.
     *
     * @param hoaDonId  ID hóa đơn
     * @param soTien    số tiền thu tại quầy
     * @param ghiChu    ghi chú thu ngân
     * @param thuNganId ID tài khoản thu ngân
     * @return Map chứa kết quả thanh toán
     */
    public Map<String, Object> payWithCash(Long hoaDonId, BigDecimal soTien, String ghiChu, Long thuNganId) {
        Map<String, Object> result = new HashMap<>();

        if (hoaDonId == null || soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            result.put("success", false);
            result.put("error", "Hóa đơn hoặc số tiền thanh toán không hợp lệ.");
            return result;
        }

        String lockHdSql = "SELECT hoa_don_id, ma_hoa_don, lich_hen_id, phai_thanh_toan, trang_thai "
                         + "FROM hoa_don WHERE hoa_don_id = ? FOR UPDATE";

        String insertGdSql = "INSERT INTO giao_dich (hoa_don_id, ma_giao_dich_ngoai, phuong_thuc, nha_cung_cap, "
                           + "ma_thanh_toan, noi_dung_chuyen_khoan, loai_giao_dich, so_tien, trang_thai, "
                           + "thoi_gian_giao_dich, thoi_gian_tao) "
                           + "VALUES (?, ?, 'TIEN_MAT', 'NOI_BO', ?, ?, 'TIEN_VAO', ?, 'THANH_CONG', NOW(), NOW())";

        String sumPaidSql = "SELECT COALESCE(SUM(so_tien), 0) FROM giao_dich WHERE hoa_don_id = ? AND trang_thai = 'THANH_CONG'";

        String updateHdSql = "UPDATE hoa_don SET trang_thai = ? WHERE hoa_don_id = ?";

        String updateLhSql = "UPDATE lich_hen SET trang_thai = 'DA_XAC_NHAN' WHERE lich_hen_id = ? AND trang_thai = 'CHO_XAC_NHAN'";

        String insertLhHistorySql = "INSERT INTO lich_su_lich_hen (lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                                  + "VALUES (?, 'CHO_XAC_NHAN', 'DA_XAC_NHAN', 'THANH_TOAN_TIEN_MAT', ?, ?)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                String maHoaDon;
                Long lichHenId;
                BigDecimal phaiThanhToan;
                String currentStatus;

                try (PreparedStatement ps = conn.prepareStatement(lockHdSql)) {
                    ps.setLong(1, hoaDonId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("success", false);
                            result.put("error", "Không tìm thấy hóa đơn cần thanh toán.");
                            return result;
                        }
                        maHoaDon = rs.getString("ma_hoa_don");
                        lichHenId = rs.getLong("lich_hen_id");
                        phaiThanhToan = rs.getBigDecimal("phai_thanh_toan");
                        currentStatus = rs.getString("trang_thai");
                    }
                }

                if ("DA_HUY".equals(currentStatus)) {
                    conn.rollback();
                    result.put("success", false);
                    result.put("error", "Hóa đơn đã bị hủy, không thể thu tiền.");
                    return result;
                }

                long gdId;
                String maGdNgoai = "CASH-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 9999);
                String note = (ghiChu != null && !ghiChu.trim().isEmpty())
                        ? ghiChu.trim()
                        : "Thu tiền mặt tại quầy hóa đơn " + maHoaDon;

                try (PreparedStatement ps = conn.prepareStatement(insertGdSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, hoaDonId);
                    ps.setString(2, maGdNgoai);
                    ps.setString(3, maHoaDon);
                    ps.setString(4, note);
                    ps.setBigDecimal(5, soTien);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            gdId = rs.getLong(1);
                        } else {
                            conn.rollback();
                            result.put("success", false);
                            result.put("error", "Không thể ghi nhận giao dịch.");
                            return result;
                        }
                    }
                }

                BigDecimal totalPaid;
                try (PreparedStatement ps = conn.prepareStatement(sumPaidSql)) {
                    ps.setLong(1, hoaDonId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        totalPaid = rs.getBigDecimal(1);
                    }
                }

                String newInvoiceStatus;
                if (totalPaid != null && totalPaid.compareTo(phaiThanhToan) >= 0) {
                    newInvoiceStatus = "DA_THANH_TOAN";
                } else {
                    newInvoiceStatus = "THANH_TOAN_MOT_PHAN";
                }

                try (PreparedStatement ps = conn.prepareStatement(updateHdSql)) {
                    ps.setString(1, newInvoiceStatus);
                    ps.setLong(2, hoaDonId);
                    ps.executeUpdate();
                }

                if (lichHenId != null && lichHenId > 0) {
                    int rowsUpdated;
                    try (PreparedStatement ps = conn.prepareStatement(updateLhSql)) {
                        ps.setLong(1, lichHenId);
                        rowsUpdated = ps.executeUpdate();
                    }

                    if (rowsUpdated > 0) {
                        try (PreparedStatement ps = conn.prepareStatement(insertLhHistorySql)) {
                            ps.setLong(1, lichHenId);
                            ps.setString(2, "Đã thanh toán tiền mặt tại quầy " + soTien + " VNĐ");
                            if (thuNganId != null) {
                                ps.setLong(3, thuNganId);
                            } else {
                                ps.setNull(3, Types.BIGINT);
                            }
                            ps.executeUpdate();
                        }
                    }
                }

                conn.commit();

                result.put("success", true);
                result.put("giaoDichId", gdId);
                result.put("maGiaoDichNgoai", maGdNgoai);
                result.put("hoaDonId", hoaDonId);
                result.put("maHoaDon", maHoaDon);
                result.put("soTienThu", soTien);
                result.put("tongDaThanhToan", totalPaid);
                result.put("phaiThanhToan", phaiThanhToan);
                result.put("trangThaiHoaDon", newInvoiceStatus);
                result.put("message", "Thu tiền mặt thành công. Trạng thái hóa đơn: " + newInvoiceStatus);
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("success", false);
                result.put("error", "Lỗi cơ sở dữ liệu khi thanh toán: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("error", "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            return result;
        }
    }

    /**
     * Tìm kiếm danh sách tất cả các giao dịch thanh toán.
     *
     * @param keyword    từ khóa tìm kiếm
     * @param phuongThuc phương thức (TIEN_MAT, CHUYEN_KHOAN, ...)
     * @param trangThai  trạng thái giao dịch
     * @return danh sách giao dịch
     */
    public List<Map<String, Object>> findAllTransactions(String keyword, String phuongThuc, String trangThai) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    gd.giao_dich_id, ")
           .append("    gd.ma_giao_dich_ngoai, ")
           .append("    gd.hoa_don_id, ")
           .append("    hd.ma_hoa_don, ")
           .append("    bn.ho_ten AS ten_benh_nhan, ")
           .append("    gd.phuong_thuc, ")
           .append("    gd.nha_cung_cap, ")
           .append("    gd.ma_thanh_toan, ")
           .append("    gd.so_tien, ")
           .append("    gd.trang_thai, ")
           .append("    gd.thoi_gian_giao_dich, ")
           .append("    gd.noi_dung_chuyen_khoan, ")
           .append("    gd.thoi_gian_tao ")
           .append("FROM giao_dich gd ")
           .append("JOIN hoa_don hd ON gd.hoa_don_id = hd.hoa_don_id ")
           .append("JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id ")
           .append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append("AND (gd.ma_giao_dich_ngoai LIKE ? OR gd.ma_thanh_toan LIKE ? OR hd.ma_hoa_don LIKE ? OR bn.ho_ten LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (phuongThuc != null && !phuongThuc.trim().isEmpty() && !"ALL".equalsIgnoreCase(phuongThuc.trim())) {
            sql.append("AND gd.phuong_thuc = ? ");
            params.add(phuongThuc.trim());
        }

        if (trangThai != null && !trangThai.trim().isEmpty() && !"ALL".equalsIgnoreCase(trangThai.trim())) {
            sql.append("AND gd.trang_thai = ? ");
            params.add(trangThai.trim());
        }

        sql.append("ORDER BY gd.giao_dich_id DESC");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("giaoDichId", rs.getLong("giao_dich_id"));
                    row.put("maGiaoDichNgoai", rs.getString("ma_giao_dich_ngoai"));
                    row.put("hoaDonId", rs.getLong("hoa_don_id"));
                    row.put("maHoaDon", rs.getString("ma_hoa_don"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("phuongThuc", rs.getString("phuong_thuc"));
                    row.put("nhaCungCap", rs.getString("nha_cung_cap"));
                    row.put("maThanhToan", rs.getString("ma_thanh_toan"));
                    row.put("soTien", rs.getBigDecimal("so_tien"));
                    row.put("trangThai", rs.getString("trang_thai"));

                    Timestamp tgGd = rs.getTimestamp("thoi_gian_giao_dich");
                    row.put("thoiGianGiaoDich", tgGd != null ? tgGd.toLocalDateTime() : null);
                    row.put("thoiGianGiaoDichDate", tgGd);

                    row.put("noiDungChuyenKhoan", rs.getString("noi_dung_chuyen_khoan"));

                    Timestamp tgTao = rs.getTimestamp("thoi_gian_tao");
                    row.put("thoiGianTao", tgTao != null ? tgTao.toLocalDateTime() : null);
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Tìm danh sách giao dịch thuộc một hóa đơn.
     *
     * @param hoaDonId ID hóa đơn
     * @return danh sách giao dịch
     */
    public List<Map<String, Object>> findTransactionsByInvoice(Long hoaDonId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (hoaDonId == null) {
            return list;
        }

        String sql = "SELECT "
                   + "    gd.giao_dich_id, "
                   + "    gd.ma_giao_dich_ngoai, "
                   + "    gd.hoa_don_id, "
                   + "    hd.ma_hoa_don, "
                   + "    bn.ho_ten AS ten_benh_nhan, "
                   + "    gd.phuong_thuc, "
                   + "    gd.nha_cung_cap, "
                   + "    gd.ma_thanh_toan, "
                   + "    gd.so_tien, "
                   + "    gd.trang_thai, "
                   + "    gd.thoi_gian_giao_dich, "
                   + "    gd.noi_dung_chuyen_khoan, "
                   + "    gd.thoi_gian_tao "
                   + "FROM giao_dich gd "
                   + "JOIN hoa_don hd ON gd.hoa_don_id = hd.hoa_don_id "
                   + "JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id "
                   + "WHERE gd.hoa_don_id = ? "
                   + "ORDER BY gd.giao_dich_id DESC";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, hoaDonId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("giaoDichId", rs.getLong("giao_dich_id"));
                    row.put("maGiaoDichNgoai", rs.getString("ma_giao_dich_ngoai"));
                    row.put("hoaDonId", rs.getLong("hoa_don_id"));
                    row.put("maHoaDon", rs.getString("ma_hoa_don"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("phuongThuc", rs.getString("phuong_thuc"));
                    row.put("nhaCungCap", rs.getString("nha_cung_cap"));
                    row.put("maThanhToan", rs.getString("ma_thanh_toan"));
                    row.put("soTien", rs.getBigDecimal("so_tien"));
                    row.put("trangThai", rs.getString("trang_thai"));

                    Timestamp tgGd = rs.getTimestamp("thoi_gian_giao_dich");
                    row.put("thoiGianGiaoDich", tgGd != null ? tgGd.toLocalDateTime() : null);
                    row.put("thoiGianGiaoDichDate", tgGd);

                    row.put("noiDungChuyenKhoan", rs.getString("noi_dung_chuyen_khoan"));

                    Timestamp tgTao = rs.getTimestamp("thoi_gian_tao");
                    row.put("thoiGianTao", tgTao != null ? tgTao.toLocalDateTime() : null);
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =========================================================================
    // 3. REFUNDS (hoan_tien)
    // =========================================================================

    /**
     * Yêu cầu và xử lý hoàn tiền cho một giao dịch:
     * - Kiểm tra giao dịch THANH_CONG.
     * - Đảm bảo số tiền hoàn không vượt quá số tiền còn lại của giao dịch.
     * - Tự động tạo mã hoàn tiền ngoại RF-<timestamp>.
     * - Ghi nhận bảng hoan_tien và cập nhật trạng thái hóa đơn (DA_HOAN_TIEN hoặc HOAN_TIEN_MOT_PHAN).
     *
     * @param giaoDichId   ID giao dịch
     * @param soTien       số tiền muốn hoàn
     * @param lyDo         lý do hoàn tiền
     * @param nguoiDuyetId ID người duyệt hoàn tiền
     * @return Map kết quả
     */
    public Map<String, Object> requestRefund(Long giaoDichId, BigDecimal soTien, String lyDo, Long nguoiDuyetId) {
        Map<String, Object> result = new HashMap<>();

        if (giaoDichId == null || soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            result.put("success", false);
            result.put("error", "Giao dịch hoặc số tiền hoàn không hợp lệ.");
            return result;
        }

        String lockGdSql = "SELECT gd.giao_dich_id, gd.hoa_don_id, gd.so_tien, gd.trang_thai, "
                         + "       hd.phai_thanh_toan, hd.trang_thai AS hd_trang_thai "
                         + "FROM giao_dich gd "
                         + "JOIN hoa_don hd ON gd.hoa_don_id = hd.hoa_don_id "
                         + "WHERE gd.giao_dich_id = ? FOR UPDATE";

        String sumRefundedOnTxSql = "SELECT COALESCE(SUM(so_tien), 0) FROM hoan_tien "
                                  + "WHERE giao_dich_id = ? AND trang_thai = 'THANH_CONG'";

        String insertHtSql = "INSERT INTO hoan_tien (giao_dich_id, ma_hoan_tien_ngoai, so_tien, ly_do, "
                           + "trang_thai, nguoi_duyet_id, thoi_gian_tao) "
                           + "VALUES (?, ?, ?, ?, 'THANH_CONG', ?, NOW())";

        String sumAllRefundedSql = "SELECT COALESCE(SUM(ht.so_tien), 0) "
                                 + "FROM hoan_tien ht "
                                 + "JOIN giao_dich g ON ht.giao_dich_id = g.giao_dich_id "
                                 + "WHERE g.hoa_don_id = ? AND ht.trang_thai = 'THANH_CONG'";

        String sumAllPaidSql = "SELECT COALESCE(SUM(so_tien), 0) FROM giao_dich "
                             + "WHERE hoa_don_id = ? AND trang_thai = 'THANH_CONG'";

        String updateHdSql = "UPDATE hoa_don SET trang_thai = ? WHERE hoa_don_id = ?";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                long hoaDonId;
                BigDecimal gdAmount;
                String gdStatus;

                try (PreparedStatement ps = conn.prepareStatement(lockGdSql)) {
                    ps.setLong(1, giaoDichId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("success", false);
                            result.put("error", "Không tìm thấy giao dịch để hoàn tiền.");
                            return result;
                        }
                        hoaDonId = rs.getLong("hoa_don_id");
                        gdAmount = rs.getBigDecimal("so_tien");
                        gdStatus = rs.getString("trang_thai");
                    }
                }

                if (!"THANH_CONG".equals(gdStatus)) {
                    conn.rollback();
                    result.put("success", false);
                    result.put("error", "Chỉ có thể hoàn tiền cho giao dịch đã thành công (trạng thái hiện tại: " + gdStatus + ").");
                    return result;
                }

                BigDecimal alreadyRefundedOnTx;
                try (PreparedStatement ps = conn.prepareStatement(sumRefundedOnTxSql)) {
                    ps.setLong(1, giaoDichId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        alreadyRefundedOnTx = rs.getBigDecimal(1);
                    }
                }

                BigDecimal maxRefundable = gdAmount.subtract(alreadyRefundedOnTx);
                if (soTien.compareTo(maxRefundable) > 0) {
                    conn.rollback();
                    result.put("success", false);
                    result.put("error", "Số tiền yêu cầu hoàn (" + soTien + " VNĐ) vượt quá số tiền còn lại có thể hoàn của giao dịch này (" + maxRefundable + " VNĐ).");
                    return result;
                }

                String maHtNgoai = "RF-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(100, 999);
                long htId;
                try (PreparedStatement ps = conn.prepareStatement(insertHtSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, giaoDichId);
                    ps.setString(2, maHtNgoai);
                    ps.setBigDecimal(3, soTien);
                    ps.setString(4, lyDo != null ? lyDo.trim() : "Hoàn tiền theo yêu cầu");
                    if (nguoiDuyetId != null) {
                        ps.setLong(5, nguoiDuyetId);
                    } else {
                        ps.setNull(5, Types.BIGINT);
                    }
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            htId = rs.getLong(1);
                        } else {
                            conn.rollback();
                            result.put("success", false);
                            result.put("error", "Không thể tạo bản ghi hoàn tiền.");
                            return result;
                        }
                    }
                }

                BigDecimal totalRefundedOnInvoice;
                try (PreparedStatement ps = conn.prepareStatement(sumAllRefundedSql)) {
                    ps.setLong(1, hoaDonId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        totalRefundedOnInvoice = rs.getBigDecimal(1);
                    }
                }

                BigDecimal totalPaidOnInvoice;
                try (PreparedStatement ps = conn.prepareStatement(sumAllPaidSql)) {
                    ps.setLong(1, hoaDonId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        totalPaidOnInvoice = rs.getBigDecimal(1);
                    }
                }

                String newHdStatus;
                if (totalPaidOnInvoice != null && totalRefundedOnInvoice != null
                        && totalRefundedOnInvoice.compareTo(totalPaidOnInvoice) >= 0) {
                    newHdStatus = "DA_HOAN_TIEN";
                } else {
                    newHdStatus = "HOAN_TIEN_MOT_PHAN";
                }

                try (PreparedStatement ps = conn.prepareStatement(updateHdSql)) {
                    ps.setString(1, newHdStatus);
                    ps.setLong(2, hoaDonId);
                    ps.executeUpdate();
                }

                conn.commit();

                result.put("success", true);
                result.put("hoanTienId", htId);
                result.put("maHoanTienNgoai", maHtNgoai);
                result.put("giaoDichId", giaoDichId);
                result.put("hoaDonId", hoaDonId);
                result.put("soTien", soTien);
                result.put("hoaDonTrangThai", newHdStatus);
                result.put("message", "Hoàn tiền thành công: " + soTien + " VNĐ.");
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("success", false);
                result.put("error", "Lỗi cơ sở dữ liệu khi hoàn tiền: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("error", "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            return result;
        }
    }

    /**
     * Danh sách tất cả các khoản hoàn tiền.
     *
     * @return danh sách hoàn tiền
     */
    public List<Map<String, Object>> findAllRefunds() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT "
                   + "    ht.hoan_tien_id, "
                   + "    ht.giao_dich_id, "
                   + "    ht.ma_hoan_tien_ngoai, "
                   + "    hd.ma_hoa_don, "
                   + "    bn.ho_ten AS ten_benh_nhan, "
                   + "    ht.so_tien, "
                   + "    ht.ly_do, "
                   + "    ht.trang_thai, "
                   + "    COALESCE(bs.ho_ten, bn_duyet.ho_ten, tk.ten_dang_nhap, 'Quản trị viên') AS nguoi_duyet_ten, "
                   + "    ht.thoi_gian_tao "
                   + "FROM hoan_tien ht "
                   + "JOIN giao_dich gd ON ht.giao_dich_id = gd.giao_dich_id "
                   + "JOIN hoa_don hd ON gd.hoa_don_id = hd.hoa_don_id "
                   + "JOIN benh_nhan bn ON hd.benh_nhan_id = bn.benh_nhan_id "
                   + "LEFT JOIN tai_khoan tk ON ht.nguoi_duyet_id = tk.tai_khoan_id "
                   + "LEFT JOIN bac_si bs ON tk.tai_khoan_id = bs.tai_khoan_id "
                   + "LEFT JOIN benh_nhan bn_duyet ON tk.tai_khoan_id = bn_duyet.tai_khoan_id "
                   + "ORDER BY ht.hoan_tien_id DESC";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("hoanTienId", rs.getLong("hoan_tien_id"));
                row.put("giaoDichId", rs.getLong("giao_dich_id"));
                row.put("maHoanTienNgoai", rs.getString("ma_hoan_tien_ngoai"));
                row.put("maHoaDon", rs.getString("ma_hoa_don"));
                row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                row.put("soTien", rs.getBigDecimal("so_tien"));
                row.put("lyDo", rs.getString("ly_do"));
                row.put("trangThai", rs.getString("trang_thai"));
                row.put("nguoiDuyetTen", rs.getString("nguoi_duyet_ten"));

                Timestamp tgTao = rs.getTimestamp("thoi_gian_tao");
                row.put("thoiGianTao", tgTao != null ? tgTao.toLocalDateTime() : null);
                row.put("thoiGianTaoDate", tgTao);

                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =========================================================================
    // 4. REVENUE REPORTS (hoa_don, giao_dich)
    // =========================================================================

    /**
     * Báo cáo tổng hợp doanh thu trong một khoảng thời gian:
     * - tongDoanhThu: Tổng tiền giao dịch thành công.
     * - tongTienMat: Tổng tiền thu bằng tiền mặt.
     * - tongChuyenKhoan: Tổng tiền qua chuyển khoản / SePay / cổng / thẻ.
     * - tongHoanTien: Tổng tiền đã hoàn lại cho bệnh nhân.
     * - soHoaDonDaThanhToan: Số hóa đơn đã thanh toán xong.
     * - soHoaDonChuaThanhToan: Số hóa đơn chưa thanh toán hoặc mới thanh toán 1 phần.
     * - dailyRevenue: Doanh thu theo từng ngày (ngay, doanhThu, soGiaoDich).
     * - topServices: Top dịch vụ có doanh thu cao nhất (tenHangMuc, soLuong, thanhTien).
     *
     * @param fromDate ngày bắt đầu (nếu null -> đầu tháng hiện tại)
     * @param toDate   ngày kết thúc (nếu null -> ngày hiện tại)
     * @return Map tổng hợp các chỉ số và bảng chi tiết
     */
    public Map<String, Object> getRevenueSummary(LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> summary = new HashMap<>();

        LocalDate start = fromDate != null ? fromDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = toDate != null ? toDate : LocalDate.now();

        if (start.isAfter(end)) {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }

        Timestamp fromTs = Timestamp.valueOf(start.atStartOfDay());
        Timestamp toTs = Timestamp.valueOf(end.atTime(LocalTime.MAX));

        summary.put("fromDate", start);
        summary.put("toDate", end);

        String sqlRevChannels = "SELECT "
                              + "    COALESCE(SUM(CASE WHEN trang_thai = 'THANH_CONG' THEN so_tien ELSE 0 END), 0) AS tong_doanh_thu, "
                              + "    COALESCE(SUM(CASE WHEN trang_thai = 'THANH_CONG' AND phuong_thuc = 'TIEN_MAT' THEN so_tien ELSE 0 END), 0) AS tong_tien_mat, "
                              + "    COALESCE(SUM(CASE WHEN trang_thai = 'THANH_CONG' AND phuong_thuc IN ('CHUYEN_KHOAN', 'CONG_THANH_TOAN', 'THE') THEN so_tien ELSE 0 END), 0) AS tong_chuyen_khoan "
                              + "FROM giao_dich "
                              + "WHERE (thoi_gian_giao_dich BETWEEN ? AND ? OR (thoi_gian_giao_dich IS NULL AND thoi_gian_tao BETWEEN ? AND ?))";

        String sqlRefund = "SELECT COALESCE(SUM(so_tien), 0) AS tong_hoan_tien "
                         + "FROM hoan_tien "
                         + "WHERE trang_thai = 'THANH_CONG' AND thoi_gian_tao BETWEEN ? AND ?";

        String sqlInvoiceCounts = "SELECT "
                                + "    COALESCE(SUM(CASE WHEN trang_thai = 'DA_THANH_TOAN' THEN 1 ELSE 0 END), 0) AS so_hd_da_tt, "
                                + "    COALESCE(SUM(CASE WHEN trang_thai IN ('CHUA_THANH_TOAN', 'THANH_TOAN_MOT_PHAN') THEN 1 ELSE 0 END), 0) AS so_hd_chua_tt "
                                + "FROM hoa_don "
                                + "WHERE ngay_phat_hanh BETWEEN ? AND ?";

        String sqlDaily = "SELECT "
                        + "    DATE(COALESCE(thoi_gian_giao_dich, thoi_gian_tao)) AS ngay, "
                        + "    COALESCE(SUM(so_tien), 0) AS doanh_thu, "
                        + "    COUNT(*) AS so_giao_dich "
                        + "FROM giao_dich "
                        + "WHERE trang_thai = 'THANH_CONG' "
                        + "  AND (thoi_gian_giao_dich BETWEEN ? AND ? OR (thoi_gian_giao_dich IS NULL AND thoi_gian_tao BETWEEN ? AND ?)) "
                        + "GROUP BY DATE(COALESCE(thoi_gian_giao_dich, thoi_gian_tao)) "
                        + "ORDER BY ngay ASC";

        String sqlTopServices = "SELECT "
                              + "    cthd.ten_hang_muc, "
                              + "    COALESCE(SUM(cthd.so_luong), 0) AS so_luong, "
                              + "    COALESCE(SUM(cthd.thanh_tien), 0) AS thanh_tien "
                              + "FROM chi_tiet_hoa_don cthd "
                              + "JOIN hoa_don hd ON cthd.hoa_don_id = hd.hoa_don_id "
                              + "WHERE hd.trang_thai IN ('DA_THANH_TOAN', 'THANH_TOAN_MOT_PHAN') "
                              + "  AND hd.ngay_phat_hanh BETWEEN ? AND ? "
                              + "GROUP BY cthd.ten_hang_muc "
                              + "ORDER BY thanh_tien DESC "
                              + "LIMIT 10";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {

            // 1. Channels
            try (PreparedStatement ps = conn.prepareStatement(sqlRevChannels)) {
                ps.setTimestamp(1, fromTs);
                ps.setTimestamp(2, toTs);
                ps.setTimestamp(3, fromTs);
                ps.setTimestamp(4, toTs);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.put("tongDoanhThu", rs.getBigDecimal("tong_doanh_thu"));
                        summary.put("tongTienMat", rs.getBigDecimal("tong_tien_mat"));
                        summary.put("tongChuyenKhoan", rs.getBigDecimal("tong_chuyen_khoan"));
                    }
                }
            }

            // 2. Refunds
            try (PreparedStatement ps = conn.prepareStatement(sqlRefund)) {
                ps.setTimestamp(1, fromTs);
                ps.setTimestamp(2, toTs);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.put("tongHoanTien", rs.getBigDecimal("tong_hoan_tien"));
                    }
                }
            }

            // 3. Invoice counts
            try (PreparedStatement ps = conn.prepareStatement(sqlInvoiceCounts)) {
                ps.setTimestamp(1, fromTs);
                ps.setTimestamp(2, toTs);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.put("soHoaDonDaThanhToan", rs.getLong("so_hd_da_tt"));
                        summary.put("soHoaDonChuaThanhToan", rs.getLong("so_hd_chua_tt"));
                    }
                }
            }

            // 4. Daily revenue
            List<Map<String, Object>> dailyRevenue = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlDaily)) {
                ps.setTimestamp(1, fromTs);
                ps.setTimestamp(2, toTs);
                ps.setTimestamp(3, fromTs);
                ps.setTimestamp(4, toTs);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> day = new HashMap<>();
                        Date d = rs.getDate("ngay");
                        day.put("ngay", d != null ? d.toLocalDate() : null);
                        day.put("ngayDate", d);
                        day.put("doanhThu", rs.getBigDecimal("doanh_thu"));
                        day.put("soGiaoDich", rs.getInt("so_giao_dich"));
                        dailyRevenue.add(day);
                    }
                }
            }
            summary.put("dailyRevenue", dailyRevenue);

            // 5. Top services
            List<Map<String, Object>> topServices = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlTopServices)) {
                ps.setTimestamp(1, fromTs);
                ps.setTimestamp(2, toTs);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> service = new HashMap<>();
                        service.put("tenHangMuc", rs.getString("ten_hang_muc"));
                        service.put("soLuong", rs.getBigDecimal("so_luong"));
                        service.put("thanhTien", rs.getBigDecimal("thanh_tien"));
                        topServices.add(service);
                    }
                }
            }
            summary.put("topServices", topServices);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Fill defaults if null
        summary.putIfAbsent("tongDoanhThu", BigDecimal.ZERO);
        summary.putIfAbsent("tongTienMat", BigDecimal.ZERO);
        summary.putIfAbsent("tongChuyenKhoan", BigDecimal.ZERO);
        summary.putIfAbsent("tongHoanTien", BigDecimal.ZERO);
        summary.putIfAbsent("soHoaDonDaThanhToan", 0L);
        summary.putIfAbsent("soHoaDonChuaThanhToan", 0L);
        summary.putIfAbsent("dailyRevenue", new ArrayList<>());
        summary.putIfAbsent("topServices", new ArrayList<>());

        return summary;
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Map<String, Object> mapInvoiceRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        row.put("hoaDonId", rs.getLong("hoa_don_id"));
        row.put("maHoaDon", rs.getString("ma_hoa_don"));
        long lhId = rs.getLong("lich_hen_id");
        row.put("lichHenId", rs.wasNull() ? null : lhId);
        row.put("maLichHen", rs.getString("ma_lich_hen"));
        row.put("benhNhanId", rs.getLong("benh_nhan_id"));
        row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
        row.put("soDienThoai", rs.getString("so_dien_thoai"));

        BigDecimal tongTien = rs.getBigDecimal("tong_tien");
        BigDecimal giamGia = rs.getBigDecimal("giam_gia");
        BigDecimal thue = rs.getBigDecimal("thue");
        BigDecimal phaiThanhToan = rs.getBigDecimal("phai_thanh_toan");
        BigDecimal daThanhToan = rs.getBigDecimal("da_thanh_toan");

        row.put("tongTien", tongTien != null ? tongTien : BigDecimal.ZERO);
        row.put("giamGia", giamGia != null ? giamGia : BigDecimal.ZERO);
        row.put("thue", thue != null ? thue : BigDecimal.ZERO);
        row.put("phaiThanhToan", phaiThanhToan != null ? phaiThanhToan : BigDecimal.ZERO);
        row.put("daThanhToan", daThanhToan != null ? daThanhToan : BigDecimal.ZERO);

        BigDecimal conLai = (phaiThanhToan != null ? phaiThanhToan : BigDecimal.ZERO)
                .subtract(daThanhToan != null ? daThanhToan : BigDecimal.ZERO);
        if (conLai.compareTo(BigDecimal.ZERO) < 0) {
            conLai = BigDecimal.ZERO;
        }
        row.put("conLai", conLai);

        row.put("trangThai", rs.getString("trang_thai"));

        Timestamp ngayPhatHanh = rs.getTimestamp("ngay_phat_hanh");
        row.put("ngayPhatHanh", ngayPhatHanh != null ? ngayPhatHanh.toLocalDateTime() : null);
        row.put("ngayPhatHanhDate", ngayPhatHanh);

        long nguoiTaoId = rs.getLong("nguoi_tao_id");
        row.put("nguoiTaoId", rs.wasNull() ? null : nguoiTaoId);
        row.put("nguoiTaoTen", rs.getString("nguoi_tao_ten"));

        return row;
    }

    private String generateMaHoaDon(Connection conn, int year) throws SQLException {
        String prefix = "HD-" + year + "-";
        String sql = "SELECT ma_hoa_don FROM hoa_don WHERE ma_hoa_don LIKE ? ORDER BY hoa_don_id DESC LIMIT 1";

        int nextSeq = 1;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastMa = rs.getString("ma_hoa_don");
                    if (lastMa != null && lastMa.startsWith(prefix)) {
                        String suffix = lastMa.substring(prefix.length());
                        try {
                            nextSeq = Integer.parseInt(suffix) + 1;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }

        return String.format("%s%04d", prefix, nextSeq);
    }

    private BigDecimal parseBigDecimal(Object val) {
        if (val == null) return null;
        if (val instanceof BigDecimal) return (BigDecimal) val;
        if (val instanceof Number) return BigDecimal.valueOf(((Number) val).doubleValue());
        try {
            return new BigDecimal(val.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }
}
