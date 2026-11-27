package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.model.Role;
import com.apolloclinic.model.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO thao tác với bảng {@code tai_khoan} và {@code vai_tro}.
 */
public class TaiKhoanDAO {

    /**
     * Tìm tài khoản theo tên đăng nhập, email hoặc số điện thoại.
     */
    public TaiKhoan findByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String trimmed = identifier.trim();
        String sql = "SELECT tai_khoan_id, vai_tro_id, ten_dang_nhap, email, so_dien_thoai, "
                + "mat_khau_hash, trang_thai, email_da_xac_thuc, so_dien_thoai_da_xac_thuc, "
                + "so_lan_dang_nhap_sai, khoa_den, ngay_tao, ngay_cap_nhat, ngay_dang_nhap_gan_nhat "
                + "FROM tai_khoan "
                + "WHERE ten_dang_nhap = ? OR email = ? OR so_dien_thoai = ? "
                + "LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmed);
            ps.setString(2, trimmed);
            ps.setString(3, trimmed);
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
     * Tìm tài khoản theo khóa chính {@code tai_khoan_id}.
     */
    public TaiKhoan findById(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return null;
        }
        String sql = "SELECT tai_khoan_id, vai_tro_id, ten_dang_nhap, email, so_dien_thoai, "
                + "mat_khau_hash, trang_thai, email_da_xac_thuc, so_dien_thoai_da_xac_thuc, "
                + "so_lan_dang_nhap_sai, khoa_den, ngay_tao, ngay_cap_nhat, ngay_dang_nhap_gan_nhat "
                + "FROM tai_khoan "
                + "WHERE tai_khoan_id = ?";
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
     * Tra cứu {@link Role} từ {@code vai_tro_id}.
     */
    public Role findRoleByVaiTroId(Long vaiTroId) {
        if (vaiTroId == null) {
            return null;
        }
        String sql = "SELECT ma_vai_tro FROM vai_tro WHERE vai_tro_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vaiTroId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Role role = Role.fromString(rs.getString("ma_vai_tro"));
                    if (role != null) {
                        return role;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (vaiTroId == 1L) {
            return Role.ADMIN;
        } else if (vaiTroId == 2L) {
            return Role.DOCTOR;
        } else if (vaiTroId == 3L) {
            return Role.PATIENT;
        }
        return null;
    }

    /**
     * Tra cứu {@code vai_tro_id} từ {@link Role}.
     */
    public Long findVaiTroIdByRole(Role role) {
        if (role == null) {
            return null;
        }
        String sql = "SELECT vai_tro_id FROM vai_tro WHERE ma_vai_tro = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("vai_tro_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        switch (role) {
            case ADMIN:
                return 1L;
            case DOCTOR:
                return 2L;
            case PATIENT:
                return 3L;
            default:
                return 3L;
        }
    }

    /**
     * Kiểm tra tên đăng nhập đã tồn tại hay chưa.
     */
    public boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Kiểm tra email đã tồn tại hay chưa.
     */
    public boolean existsByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM tai_khoan WHERE email = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Kiểm tra số điện thoại đã tồn tại hay chưa.
     */
    public boolean existsByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM tai_khoan WHERE so_dien_thoai = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Thêm mới tài khoản sử dụng {@link Connection} có sẵn (hỗ trợ transaction).
     */
    public Long insert(Connection conn, TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO tai_khoan (vai_tro_id, ten_dang_nhap, email, so_dien_thoai, "
                + "mat_khau_hash, trang_thai, email_da_xac_thuc, so_dien_thoai_da_xac_thuc, so_lan_dang_nhap_sai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tk.getVaiTroId() != null ? tk.getVaiTroId() : 3L);
            ps.setString(2, tk.getTenDangNhap() != null ? tk.getTenDangNhap().trim() : null);

            if (tk.getEmail() != null && !tk.getEmail().trim().isEmpty()) {
                ps.setString(3, tk.getEmail().trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }

            if (tk.getSoDienThoai() != null && !tk.getSoDienThoai().trim().isEmpty()) {
                ps.setString(4, tk.getSoDienThoai().trim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.setString(5, tk.getMatKhauHash());
            ps.setString(6, (tk.getTrangThai() != null && !tk.getTrangThai().trim().isEmpty())
                    ? tk.getTrangThai().trim() : "HOAT_DONG");
            ps.setBoolean(7, tk.getEmailDaXacThuc() != null ? tk.getEmailDaXacThuc() : false);
            ps.setBoolean(8, tk.getSoDienThoaiDaXacThuc() != null ? tk.getSoDienThoaiDaXacThuc() : false);
            ps.setInt(9, tk.getSoLanDangNhapSai() != null ? tk.getSoLanDangNhapSai() : 0);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    tk.setTaiKhoanId(id);
                    return id;
                }
            }
        }
        return null;
    }

    /**
     * Thêm mới tài khoản (tự mở kết nối từ DataSource).
     */
    public Long insert(TaiKhoan tk) {
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            return insert(conn, tk);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cập nhật thời điểm đăng nhập gần nhất và đặt lại số lần đăng nhập sai về 0.
     */
    public void updateLastLogin(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return;
        }
        String sql = "UPDATE tai_khoan "
                + "SET ngay_dang_nhap_gan_nhat = CURRENT_TIMESTAMP, so_lan_dang_nhap_sai = 0 "
                + "WHERE tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Lấy danh sách tất cả tài khoản, sắp xếp theo {@code tai_khoan_id ASC}.
     */
    public List<TaiKhoan> findAll() {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT tai_khoan_id, vai_tro_id, ten_dang_nhap, email, so_dien_thoai, "
                + "mat_khau_hash, trang_thai, email_da_xac_thuc, so_dien_thoai_da_xac_thuc, "
                + "so_lan_dang_nhap_sai, khoa_den, ngay_tao, ngay_cap_nhat, ngay_dang_nhap_gan_nhat "
                + "FROM tai_khoan ORDER BY tai_khoan_id ASC";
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
     * Cập nhật trạng thái tài khoản.
     */
    public boolean updateStatus(Long taiKhoanId, String trangThai) {
        if (taiKhoanId == null || trangThai == null || trangThai.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE tai_khoan SET trang_thai = ? WHERE tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai.trim());
            ps.setLong(2, taiKhoanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật mật khẩu (hash) của tài khoản.
     */
    public boolean updatePassword(Long taiKhoanId, String newPassword) {
        if (taiKhoanId == null || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        String sql = "UPDATE tai_khoan SET mat_khau_hash = ? WHERE tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setLong(2, taiKhoanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật vai trò của tài khoản.
     */
    public boolean updateRole(Long taiKhoanId, Long vaiTroId) {
        if (taiKhoanId == null || vaiTroId == null) {
            return false;
        }
        String sql = "UPDATE tai_khoan SET vai_tro_id = ? WHERE tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vaiTroId);
            ps.setLong(2, taiKhoanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy bản đồ ánh xạ {@code vai_tro_id -> ten_vai_tro}.
     */
    public Map<Long, String> findAllRoleNamesMap() {
        Map<Long, String> map = new LinkedHashMap<>();
        String sql = "SELECT vai_tro_id, ten_vai_tro FROM vai_tro ORDER BY vai_tro_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getLong("vai_tro_id"), rs.getString("ten_vai_tro"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    private TaiKhoan mapRow(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setTaiKhoanId(rs.getLong("tai_khoan_id"));
        tk.setVaiTroId(rs.getLong("vai_tro_id"));
        tk.setTenDangNhap(rs.getString("ten_dang_nhap"));
        tk.setEmail(rs.getString("email"));
        tk.setSoDienThoai(rs.getString("so_dien_thoai"));
        tk.setMatKhauHash(rs.getString("mat_khau_hash"));
        tk.setTrangThai(rs.getString("trang_thai"));
        tk.setEmailDaXacThuc(rs.getBoolean("email_da_xac_thuc"));
        tk.setSoDienThoaiDaXacThuc(rs.getBoolean("so_dien_thoai_da_xac_thuc"));
        tk.setSoLanDangNhapSai(rs.getInt("so_lan_dang_nhap_sai"));

        Timestamp khoaDen = rs.getTimestamp("khoa_den");
        if (khoaDen != null) {
            tk.setKhoaDen(khoaDen.toLocalDateTime());
        }
        Timestamp ngayTao = rs.getTimestamp("ngay_tao");
        if (ngayTao != null) {
            tk.setNgayTao(ngayTao.toLocalDateTime());
        }
        Timestamp ngayCapNhat = rs.getTimestamp("ngay_cap_nhat");
        if (ngayCapNhat != null) {
            tk.setNgayCapNhat(ngayCapNhat.toLocalDateTime());
        }
        Timestamp ngayDangNhapGanNhat = rs.getTimestamp("ngay_dang_nhap_gan_nhat");
        if (ngayDangNhapGanNhat != null) {
            tk.setNgayDangNhapGanNhat(ngayDangNhapGanNhat.toLocalDateTime());
        }
        return tk;
    }
}
