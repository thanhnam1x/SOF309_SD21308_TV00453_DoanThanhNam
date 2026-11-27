package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.model.BacSi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng {@code bac_si}.
 */
public class BacSiDAO {

    /**
     * Tìm hồ sơ bác sĩ theo {@code tai_khoan_id}.
     */
    public BacSi findByTaiKhoanId(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return null;
        }
        String sql = "SELECT * FROM bac_si WHERE tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tìm hồ sơ bác sĩ theo khóa chính {@code bac_si_id}.
     */
    public BacSi findById(Long bacSiId) {
        if (bacSiId == null) {
            return null;
        }
        String sql = "SELECT * FROM bac_si WHERE bac_si_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Lấy danh sách tất cả hồ sơ bác sĩ, sắp xếp theo {@code bac_si_id ASC}.
     */
    public List<BacSi> findAll() {
        List<BacSi> list = new ArrayList<>();
        String sql = "SELECT * FROM bac_si ORDER BY bac_si_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Sinh mã bác sĩ duy nhất theo định dạng {@code BS001}, {@code BS002}, ...
     */
    public String generateNextMaBacSi(Connection conn) throws SQLException {
        long nextSeq = 1L;
        String countSql = "SELECT COALESCE(MAX(bac_si_id), 0) + 1 FROM bac_si";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                nextSeq = rs.getLong(1);
            }
        }

        String checkSql = "SELECT 1 FROM bac_si WHERE ma_bac_si = ? LIMIT 1";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            while (true) {
                String candidate = String.format("BS%03d", nextSeq);
                checkPs.setString(1, candidate);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
                nextSeq++;
            }
        }
    }

    /**
     * Thêm mới hồ sơ bác sĩ sử dụng {@link Connection} có sẵn (hỗ trợ transaction).
     */
    public Long insert(Connection conn, BacSi bs) throws SQLException {
        String maBacSi = bs.getMaBacSi();
        if (maBacSi == null || maBacSi.trim().isEmpty()) {
            maBacSi = generateNextMaBacSi(conn);
            bs.setMaBacSi(maBacSi);
        } else {
            maBacSi = maBacSi.trim();
        }

        String trangThai = (bs.getTrangThai() != null && !bs.getTrangThai().trim().isEmpty())
                ? bs.getTrangThai().trim() : "HOAT_DONG";
        bs.setTrangThai(trangThai);

        BigDecimal kinhNghiemNam = bs.getKinhNghiemNam() != null ? bs.getKinhNghiemNam() : BigDecimal.ZERO;
        BigDecimal giaKhamMacDinh = bs.getGiaKhamMacDinh() != null ? bs.getGiaKhamMacDinh() : BigDecimal.ZERO;

        String sql = "INSERT INTO bac_si (tai_khoan_id, ma_bac_si, ho_ten, ngay_sinh, gioi_tinh, "
                + "email_cong_viec, so_dien_thoai, so_chung_chi_hanh_nghe, hoc_vi, "
                + "kinh_nghiem_nam, gioi_thieu, gia_kham_mac_dinh, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, bs.getTaiKhoanId());
            ps.setString(2, maBacSi);
            ps.setString(3, bs.getHoTen() != null ? bs.getHoTen().trim() : "");

            if (bs.getNgaySinh() != null) {
                ps.setDate(4, Date.valueOf(bs.getNgaySinh()));
            } else {
                ps.setNull(4, Types.DATE);
            }

            if (bs.getGioiTinh() != null && !bs.getGioiTinh().trim().isEmpty()) {
                ps.setString(5, bs.getGioiTinh().trim());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }

            ps.setString(6, bs.getEmailCongViec());
            ps.setString(7, bs.getSoDienThoai());
            ps.setString(8, bs.getSoChungChiHanhNghe());
            ps.setString(9, bs.getHocVi());
            ps.setBigDecimal(10, kinhNghiemNam);
            ps.setString(11, bs.getGioiThieu());
            ps.setBigDecimal(12, giaKhamMacDinh);
            ps.setString(13, trangThai);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    bs.setBacSiId(id);
                    return id;
                }
            }
        }
        return null;
    }

    /**
     * Cập nhật thông tin hồ sơ bác sĩ theo {@code bac_si_id}.
     */
    public boolean updateProfile(BacSi bs) {
        if (bs == null || bs.getBacSiId() == null) {
            return false;
        }
        BigDecimal kinhNghiemNam = bs.getKinhNghiemNam() != null ? bs.getKinhNghiemNam() : BigDecimal.ZERO;
        BigDecimal giaKhamMacDinh = bs.getGiaKhamMacDinh() != null ? bs.getGiaKhamMacDinh() : BigDecimal.ZERO;

        String sql = "UPDATE bac_si SET ho_ten = ?, ngay_sinh = ?, gioi_tinh = ?, email_cong_viec = ?, "
                + "so_dien_thoai = ?, so_chung_chi_hanh_nghe = ?, hoc_vi = ?, kinh_nghiem_nam = ?, "
                + "gioi_thieu = ?, gia_kham_mac_dinh = ? WHERE bac_si_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bs.getHoTen() != null ? bs.getHoTen().trim() : "");

            if (bs.getNgaySinh() != null) {
                ps.setDate(2, Date.valueOf(bs.getNgaySinh()));
            } else {
                ps.setNull(2, Types.DATE);
            }

            if (bs.getGioiTinh() != null && !bs.getGioiTinh().trim().isEmpty()) {
                ps.setString(3, bs.getGioiTinh().trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }

            ps.setString(4, bs.getEmailCongViec());
            ps.setString(5, bs.getSoDienThoai());
            ps.setString(6, bs.getSoChungChiHanhNghe());
            ps.setString(7, bs.getHocVi());
            ps.setBigDecimal(8, kinhNghiemNam);
            ps.setString(9, bs.getGioiThieu());
            ps.setBigDecimal(10, giaKhamMacDinh);
            ps.setLong(11, bs.getBacSiId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private BacSi mapRow(ResultSet rs) throws SQLException {
        BacSi bs = new BacSi();
        bs.setBacSiId(rs.getLong("bac_si_id"));
        bs.setTaiKhoanId(rs.getLong("tai_khoan_id"));
        bs.setMaBacSi(rs.getString("ma_bac_si"));
        bs.setHoTen(rs.getString("ho_ten"));

        Date ngaySinh = rs.getDate("ngay_sinh");
        if (ngaySinh != null) {
            bs.setNgaySinh(ngaySinh.toLocalDate());
        }

        bs.setGioiTinh(rs.getString("gioi_tinh"));
        bs.setEmailCongViec(rs.getString("email_cong_viec"));
        bs.setSoDienThoai(rs.getString("so_dien_thoai"));
        bs.setSoChungChiHanhNghe(rs.getString("so_chung_chi_hanh_nghe"));
        bs.setHocVi(rs.getString("hoc_vi"));
        bs.setKinhNghiemNam(rs.getBigDecimal("kinh_nghiem_nam"));
        bs.setGioiThieu(rs.getString("gioi_thieu"));
        bs.setGiaKhamMacDinh(rs.getBigDecimal("gia_kham_mac_dinh"));
        bs.setTrangThai(rs.getString("trang_thai"));

        Timestamp ngayTao = rs.getTimestamp("ngay_tao");
        if (ngayTao != null) {
            bs.setNgayTao(ngayTao.toLocalDateTime());
        }
        Timestamp ngayCapNhat = rs.getTimestamp("ngay_cap_nhat");
        if (ngayCapNhat != null) {
            bs.setNgayCapNhat(ngayCapNhat.toLocalDateTime());
        }
        return bs;
    }
}
