package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.model.BenhNhan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng {@code benh_nhan}.
 */
public class BenhNhanDAO {

    /**
     * Tìm hồ sơ bệnh nhân theo {@code tai_khoan_id}.
     */
    public BenhNhan findByTaiKhoanId(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return null;
        }
        String sql = "SELECT * FROM benh_nhan WHERE tai_khoan_id = ?";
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
     * Tìm hồ sơ bệnh nhân theo khóa chính {@code benh_nhan_id}.
     */
    public BenhNhan findById(Long benhNhanId) {
        if (benhNhanId == null) {
            return null;
        }
        String sql = "SELECT * FROM benh_nhan WHERE benh_nhan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhNhanId);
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
     * Sinh mã bệnh nhân duy nhất theo định dạng {@code BN-2026-XXXX}.
     */
    public String generateNextMaBenhNhan(Connection conn) throws SQLException {
        long nextSeq = 1L;
        String countSql = "SELECT COALESCE(MAX(benh_nhan_id), 0) + 1 FROM benh_nhan";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                nextSeq = rs.getLong(1);
            }
        }

        String checkSql = "SELECT 1 FROM benh_nhan WHERE ma_benh_nhan = ? LIMIT 1";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            while (true) {
                String candidate = String.format("BN-2026-%04d", nextSeq);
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
     * Thêm mới hồ sơ bệnh nhân sử dụng {@link Connection} có sẵn (hỗ trợ transaction).
     */
    public Long insert(Connection conn, BenhNhan bn) throws SQLException {
        String maBenhNhan = bn.getMaBenhNhan();
        if (maBenhNhan == null || maBenhNhan.trim().isEmpty()) {
            maBenhNhan = generateNextMaBenhNhan(conn);
            bn.setMaBenhNhan(maBenhNhan);
        } else {
            maBenhNhan = maBenhNhan.trim();
        }

        String trangThai = (bn.getTrangThai() != null && !bn.getTrangThai().trim().isEmpty())
                ? bn.getTrangThai().trim() : "HOAT_DONG";
        bn.setTrangThai(trangThai);

        String gioiTinh = (bn.getGioiTinh() != null && !bn.getGioiTinh().trim().isEmpty())
                ? bn.getGioiTinh().trim() : "KHONG_TIET_LO";
        LocalDate ngaySinh = bn.getNgaySinh() != null ? bn.getNgaySinh() : LocalDate.of(2000, 1, 1);

        String sql = "INSERT INTO benh_nhan (tai_khoan_id, ma_benh_nhan, ho_ten, ngay_sinh, gioi_tinh, "
                + "dan_toc_id, nghe_nghiep, tinh_thanh_id, xa_phuong_id, dia_chi_chi_tiet, "
                + "nguoi_lien_he_khan_cap, sdt_nguoi_lien_he, moi_quan_he_nguoi_lien_he, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, bn.getTaiKhoanId());
            ps.setString(2, maBenhNhan);
            ps.setString(3, bn.getHoTen() != null ? bn.getHoTen().trim() : "");
            ps.setDate(4, Date.valueOf(ngaySinh));
            ps.setString(5, gioiTinh);

            if (bn.getDanTocId() != null) {
                ps.setInt(6, bn.getDanTocId());
            } else {
                ps.setNull(6, Types.SMALLINT);
            }

            ps.setString(7, bn.getNgheNghiep());

            if (bn.getTinhThanhId() != null) {
                ps.setLong(8, bn.getTinhThanhId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }

            if (bn.getXaPhuongId() != null) {
                ps.setLong(9, bn.getXaPhuongId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            ps.setString(10, bn.getDiaChiChiTiet());
            ps.setString(11, bn.getNguoiLienHeKhanCap());
            ps.setString(12, bn.getSdtNguoiLienHe());
            ps.setString(13, bn.getMoiQuanHeNguoiLienHe());
            ps.setString(14, trangThai);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    bn.setBenhNhanId(id);
                    return id;
                }
            }
        }
        return null;
    }

    /**
     * Thêm mới hồ sơ bệnh nhân (tự mở kết nối từ DataSource).
     */
    public Long insert(BenhNhan bn) {
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            return insert(conn, bn);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Lấy danh sách tất cả hồ sơ bệnh nhân, sắp xếp theo {@code benh_nhan_id ASC}.
     */
    public List<BenhNhan> findAll() {
        List<BenhNhan> list = new ArrayList<>();
        String sql = "SELECT * FROM benh_nhan ORDER BY benh_nhan_id ASC";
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
     * Cập nhật thông tin hồ sơ bệnh nhân theo {@code benh_nhan_id}.
     */
    public boolean updateProfile(BenhNhan bn) {
        if (bn == null || bn.getBenhNhanId() == null) {
            return false;
        }
        String gioiTinh = (bn.getGioiTinh() != null && !bn.getGioiTinh().trim().isEmpty())
                ? bn.getGioiTinh().trim() : "KHONG_TIET_LO";
        LocalDate ngaySinh = bn.getNgaySinh() != null ? bn.getNgaySinh() : LocalDate.of(2000, 1, 1);

        String sql = "UPDATE benh_nhan SET ho_ten = ?, ngay_sinh = ?, gioi_tinh = ?, dan_toc_id = ?, "
                + "nghe_nghiep = ?, tinh_thanh_id = ?, xa_phuong_id = ?, dia_chi_chi_tiet = ?, "
                + "nguoi_lien_he_khan_cap = ?, sdt_nguoi_lien_he = ?, moi_quan_he_nguoi_lien_he = ? "
                + "WHERE benh_nhan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bn.getHoTen() != null ? bn.getHoTen().trim() : "");
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, gioiTinh);

            if (bn.getDanTocId() != null) {
                ps.setInt(4, bn.getDanTocId());
            } else {
                ps.setNull(4, Types.SMALLINT);
            }

            ps.setString(5, bn.getNgheNghiep());

            if (bn.getTinhThanhId() != null) {
                ps.setLong(6, bn.getTinhThanhId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            if (bn.getXaPhuongId() != null) {
                ps.setLong(7, bn.getXaPhuongId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.setString(8, bn.getDiaChiChiTiet());
            ps.setString(9, bn.getNguoiLienHeKhanCap());
            ps.setString(10, bn.getSdtNguoiLienHe());
            ps.setString(11, bn.getMoiQuanHeNguoiLienHe());
            ps.setLong(12, bn.getBenhNhanId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private BenhNhan mapRow(ResultSet rs) throws SQLException {
        BenhNhan bn = new BenhNhan();
        bn.setBenhNhanId(rs.getLong("benh_nhan_id"));
        bn.setTaiKhoanId(rs.getLong("tai_khoan_id"));
        bn.setMaBenhNhan(rs.getString("ma_benh_nhan"));
        bn.setHoTen(rs.getString("ho_ten"));

        Date ngaySinh = rs.getDate("ngay_sinh");
        if (ngaySinh != null) {
            bn.setNgaySinh(ngaySinh.toLocalDate());
        }

        bn.setGioiTinh(rs.getString("gioi_tinh"));

        int danTocId = rs.getInt("dan_toc_id");
        if (!rs.wasNull()) {
            bn.setDanTocId(danTocId);
        }

        bn.setNgheNghiep(rs.getString("nghe_nghiep"));
        bn.setSoCccdMaHoa(rs.getBytes("so_cccd_ma_hoa"));
        bn.setSoCccdHash(rs.getString("so_cccd_hash"));

        long tinhThanhId = rs.getLong("tinh_thanh_id");
        if (!rs.wasNull()) {
            bn.setTinhThanhId(tinhThanhId);
        }

        long xaPhuongId = rs.getLong("xa_phuong_id");
        if (!rs.wasNull()) {
            bn.setXaPhuongId(xaPhuongId);
        }

        bn.setDiaChiChiTiet(rs.getString("dia_chi_chi_tiet"));
        bn.setNguoiLienHeKhanCap(rs.getString("nguoi_lien_he_khan_cap"));
        bn.setSdtNguoiLienHe(rs.getString("sdt_nguoi_lien_he"));
        bn.setMoiQuanHeNguoiLienHe(rs.getString("moi_quan_he_nguoi_lien_he"));
        bn.setTrangThai(rs.getString("trang_thai"));

        Timestamp ngayTao = rs.getTimestamp("ngay_tao");
        if (ngayTao != null) {
            bn.setNgayTao(ngayTao.toLocalDateTime());
        }
        Timestamp ngayCapNhat = rs.getTimestamp("ngay_cap_nhat");
        if (ngayCapNhat != null) {
            bn.setNgayCapNhat(ngayCapNhat.toLocalDateTime());
        }
        return bn;
    }
}
