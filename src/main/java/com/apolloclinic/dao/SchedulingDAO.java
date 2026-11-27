package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.model.ChuyenKhoa;
import com.apolloclinic.model.LichLamViec;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * DAO cho Module 4: Chuyên khoa, Dịch vụ & Bảng giá, Bác sĩ - Chuyên khoa,
 * Lịch làm việc & Khung giờ khám, Đặt lịch hẹn, Lịch sử & Tích hợp SePay.
 */
public class SchedulingDAO {

    // =========================================================================
    // 1. Specialties & Services & Pricing
    // =========================================================================

    public List<ChuyenKhoa> findAllChuyenKhoa() {
        List<ChuyenKhoa> list = new ArrayList<>();
        String sql = "SELECT chuyen_khoa_id, ma_chuyen_khoa, ten_chuyen_khoa, mo_ta, trang_thai, ngay_tao "
                   + "FROM chuyen_khoa ORDER BY chuyen_khoa_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ChuyenKhoa ck = new ChuyenKhoa();
                ck.setChuyenKhoaId(rs.getLong("chuyen_khoa_id"));
                ck.setMaChuyenKhoa(rs.getString("ma_chuyen_khoa"));
                ck.setTenChuyenKhoa(rs.getString("ten_chuyen_khoa"));
                ck.setMoTa(rs.getString("mo_ta"));
                ck.setTrangThai(rs.getString("trang_thai"));
                Timestamp ts = rs.getTimestamp("ngay_tao");
                if (ts != null) {
                    ck.setNgayTao(ts.toLocalDateTime());
                }
                list.add(ck);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertChuyenKhoa(String ma, String ten, String moTa) {
        if (ma == null || ma.isBlank() || ten == null || ten.isBlank()) {
            return false;
        }
        String sql = "INSERT INTO chuyen_khoa (ma_chuyen_khoa, ten_chuyen_khoa, mo_ta, trang_thai) "
                   + "VALUES (?, ?, ?, 'HOAT_DONG')";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ma.trim());
            ps.setString(2, ten.trim());
            if (moTa != null) {
                ps.setString(3, moTa.trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Map<String, Object>> findAllDichVuWithPrice() {
        String sql = buildDichVuWithPriceQuery(false);
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDichVuRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> findDichVuByChuyenKhoa(Long chuyenKhoaId) {
        if (chuyenKhoaId == null) {
            return new ArrayList<>();
        }
        String sql = buildDichVuWithPriceQuery(true);
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, chuyenKhoaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDichVuRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertDichVuWithPrice(String ma, String ten, String moTa, int thoiLuongPhut,
                                         BigDecimal donGia, Long chuyenKhoaId) {
        if (ma == null || ma.isBlank() || ten == null || ten.isBlank()
                || thoiLuongPhut <= 0 || donGia == null || donGia.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String insertDvSql = "INSERT INTO dich_vu (ma_dich_vu, ten_dich_vu, mo_ta, thoi_luong_phut, trang_thai) "
                           + "VALUES (?, ?, ?, ?, 'HOAT_DONG')";
        String insertCkDvSql = "INSERT INTO chuyen_khoa_dich_vu (chuyen_khoa_id, dich_vu_id) VALUES (?, ?)";
        String insertPriceSql = "INSERT INTO bang_gia_dich_vu (dich_vu_id, don_gia, hieu_luc_tu, hieu_luc_den) "
                              + "VALUES (?, ?, NOW(), NULL)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                long dichVuId;
                try (PreparedStatement ps = conn.prepareStatement(insertDvSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, ma.trim());
                    ps.setString(2, ten.trim());
                    if (moTa != null) {
                        ps.setString(3, moTa.trim());
                    } else {
                        ps.setNull(3, Types.VARCHAR);
                    }
                    ps.setInt(4, thoiLuongPhut);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            return false;
                        }
                        dichVuId = keys.getLong(1);
                    }
                }

                if (chuyenKhoaId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(insertCkDvSql)) {
                        ps.setLong(1, chuyenKhoaId);
                        ps.setLong(2, dichVuId);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertPriceSql)) {
                    ps.setLong(1, dichVuId);
                    ps.setBigDecimal(2, donGia);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateDichVuPrice(Long dichVuId, BigDecimal newPrice) {
        if (dichVuId == null || newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        String closeOldSql = "UPDATE bang_gia_dich_vu SET hieu_luc_den = NOW() "
                           + "WHERE dich_vu_id = ? AND (hieu_luc_den IS NULL OR hieu_luc_den > NOW())";
        String insertNewSql = "INSERT INTO bang_gia_dich_vu (dich_vu_id, don_gia, hieu_luc_tu, hieu_luc_den) "
                            + "VALUES (?, ?, NOW(), NULL)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(closeOldSql)) {
                    ps.setLong(1, dichVuId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(insertNewSql)) {
                    ps.setLong(1, dichVuId);
                    ps.setBigDecimal(2, newPrice);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // 2. Doctors & Multi-Specialty
    // =========================================================================

    public List<Map<String, Object>> findDoctorsByFilter(Long chuyenKhoaId, String keyword) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT bs.bac_si_id, bs.ma_bac_si, bs.ho_ten, bs.hoc_vi, ")
           .append("bs.kinh_nghiem_nam, bs.gia_kham_mac_dinh, ")
           .append("GROUP_CONCAT(DISTINCT ck.ten_chuyen_khoa ")
           .append("  ORDER BY bsk.la_chuyen_khoa_chinh DESC, ck.ten_chuyen_khoa ASC SEPARATOR ', ') AS danh_sach_chuyen_khoa ")
           .append("FROM bac_si bs ")
           .append("LEFT JOIN bac_si_chuyen_khoa bsk ON bs.bac_si_id = bsk.bac_si_id ")
           .append("LEFT JOIN chuyen_khoa ck ON bsk.chuyen_khoa_id = ck.chuyen_khoa_id ")
           .append("WHERE bs.trang_thai = 'HOAT_DONG' ");

        List<Object> params = new ArrayList<>();
        if (chuyenKhoaId != null) {
            sql.append("AND EXISTS (SELECT 1 FROM bac_si_chuyen_khoa f ")
               .append("WHERE f.bac_si_id = bs.bac_si_id AND f.chuyen_khoa_id = ?) ");
            params.add(chuyenKhoaId);
        }
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            sql.append("AND (bs.ho_ten LIKE ? OR bs.ma_bac_si LIKE ? OR bs.hoc_vi LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("GROUP BY bs.bac_si_id, bs.ma_bac_si, bs.ho_ten, bs.hoc_vi, bs.kinh_nghiem_nam, bs.gia_kham_mac_dinh ")
           .append("ORDER BY bs.ho_ten ASC");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("bacSiId", rs.getLong("bac_si_id"));
                    row.put("maBacSi", rs.getString("ma_bac_si"));
                    row.put("hoTen", rs.getString("ho_ten"));
                    row.put("hocVi", rs.getString("hoc_vi"));
                    row.put("kinhNghiemNam", rs.getBigDecimal("kinh_nghiem_nam"));
                    row.put("giaKhamMacDinh", rs.getBigDecimal("gia_kham_mac_dinh"));
                    row.put("danhSachChuyenKhoa", rs.getString("danh_sach_chuyen_khoa"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean assignDoctorSpecialty(Long bacSiId, Long chuyenKhoaId, boolean laChuyenKhoaChinh) {
        if (bacSiId == null || chuyenKhoaId == null) {
            return false;
        }
        String resetPrimarySql = "UPDATE bac_si_chuyen_khoa SET la_chuyen_khoa_chinh = FALSE WHERE bac_si_id = ?";
        String upsertSql = "INSERT INTO bac_si_chuyen_khoa (bac_si_id, chuyen_khoa_id, la_chuyen_khoa_chinh, ngay_bat_dau) "
                         + "VALUES (?, ?, ?, CURDATE()) "
                         + "ON DUPLICATE KEY UPDATE la_chuyen_khoa_chinh = VALUES(la_chuyen_khoa_chinh)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (laChuyenKhoaChinh) {
                    try (PreparedStatement ps = conn.prepareStatement(resetPrimarySql)) {
                        ps.setLong(1, bacSiId);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                    ps.setLong(1, bacSiId);
                    ps.setLong(2, chuyenKhoaId);
                    ps.setBoolean(3, laChuyenKhoaChinh);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Map<String, Object>> findAllDoctorSpecialtyMappings() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT bsk.bac_si_id, bs.ma_bac_si, bs.ho_ten, "
                   + "bsk.chuyen_khoa_id, ck.ma_chuyen_khoa, ck.ten_chuyen_khoa, "
                   + "bsk.la_chuyen_khoa_chinh, bsk.ngay_bat_dau "
                   + "FROM bac_si_chuyen_khoa bsk "
                   + "JOIN bac_si bs ON bsk.bac_si_id = bs.bac_si_id "
                   + "JOIN chuyen_khoa ck ON bsk.chuyen_khoa_id = ck.chuyen_khoa_id "
                   + "ORDER BY bs.ho_ten ASC, bsk.la_chuyen_khoa_chinh DESC, ck.ten_chuyen_khoa ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("bacSiId", rs.getLong("bac_si_id"));
                row.put("maBacSi", rs.getString("ma_bac_si"));
                row.put("hoTen", rs.getString("ho_ten"));
                row.put("tenBacSi", rs.getString("ho_ten"));
                row.put("chuyenKhoaId", rs.getLong("chuyen_khoa_id"));
                row.put("maChuyenKhoa", rs.getString("ma_chuyen_khoa"));
                row.put("tenChuyenKhoa", rs.getString("ten_chuyen_khoa"));
                row.put("laChuyenKhoaChinh", rs.getBoolean("la_chuyen_khoa_chinh"));
                Date d = rs.getDate("ngay_bat_dau");
                row.put("ngayBatDau", d != null ? d.toLocalDate() : null);
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 3. Schedules & Time Slots
    // =========================================================================

    public List<LichLamViec> findSchedulesByDoctor(Long bacSiId) {
        List<LichLamViec> list = new ArrayList<>();
        if (bacSiId == null) {
            return list;
        }
        String sql = "SELECT lich_lam_viec_id, bac_si_id, ngay_lam, gio_bat_dau, gio_ket_thuc, "
                   + "trang_thai, ghi_chu, nguoi_tao_id, ngay_tao "
                   + "FROM lich_lam_viec WHERE bac_si_id = ? ORDER BY ngay_lam DESC, gio_bat_dau ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LichLamViec llv = new LichLamViec();
                    llv.setLichLamViecId(rs.getLong("lich_lam_viec_id"));
                    llv.setBacSiId(rs.getLong("bac_si_id"));
                    Date ngayLam = rs.getDate("ngay_lam");
                    if (ngayLam != null) {
                        llv.setNgayLam(ngayLam.toLocalDate());
                    }
                    Time gioBatDau = rs.getTime("gio_bat_dau");
                    if (gioBatDau != null) {
                        llv.setGioBatDau(gioBatDau.toLocalTime());
                    }
                    Time gioKetThuc = rs.getTime("gio_ket_thuc");
                    if (gioKetThuc != null) {
                        llv.setGioKetThuc(gioKetThuc.toLocalTime());
                    }
                    llv.setTrangThai(rs.getString("trang_thai"));
                    llv.setGhiChu(rs.getString("ghi_chu"));
                    long nguoiTaoId = rs.getLong("nguoi_tao_id");
                    if (!rs.wasNull()) {
                        llv.setNguoiTaoId(nguoiTaoId);
                    }
                    Timestamp ngayTao = rs.getTimestamp("ngay_tao");
                    if (ngayTao != null) {
                        llv.setNgayTao(ngayTao.toLocalDateTime());
                    }
                    list.add(llv);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> findAllSchedulesWithDoctor() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT llv.lich_lam_viec_id, llv.bac_si_id, bs.ma_bac_si, bs.ho_ten AS ten_bac_si, "
                   + "llv.ngay_lam, llv.gio_bat_dau, llv.gio_ket_thuc, llv.trang_thai, llv.ghi_chu, "
                   + "llv.nguoi_tao_id, llv.ngay_tao, "
                   + "(SELECT COUNT(*) FROM khung_gio_kham k WHERE k.lich_lam_viec_id = llv.lich_lam_viec_id) AS so_khung_gio "
                   + "FROM lich_lam_viec llv "
                   + "JOIN bac_si bs ON llv.bac_si_id = bs.bac_si_id "
                   + "ORDER BY llv.ngay_lam DESC, llv.gio_bat_dau ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("lichLamViecId", rs.getLong("lich_lam_viec_id"));
                row.put("bacSiId", rs.getLong("bac_si_id"));
                row.put("maBacSi", rs.getString("ma_bac_si"));
                row.put("tenBacSi", rs.getString("ten_bac_si"));
                Date ngayLam = rs.getDate("ngay_lam");
                row.put("ngayLam", ngayLam != null ? ngayLam.toLocalDate() : null);
                Time gioBatDau = rs.getTime("gio_bat_dau");
                row.put("gioBatDau", gioBatDau != null ? gioBatDau.toLocalTime() : null);
                Time gioKetThuc = rs.getTime("gio_ket_thuc");
                row.put("gioKetThuc", gioKetThuc != null ? gioKetThuc.toLocalTime() : null);
                row.put("trangThai", rs.getString("trang_thai"));
                row.put("ghiChu", rs.getString("ghi_chu"));
                long nguoiTaoId = rs.getLong("nguoi_tao_id");
                row.put("nguoiTaoId", rs.wasNull() ? null : nguoiTaoId);
                Timestamp ngayTao = rs.getTimestamp("ngay_tao");
                row.put("ngayTao", ngayTao != null ? ngayTao.toLocalDateTime() : null);
                row.put("soKhungGio", rs.getInt("so_khung_gio"));
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertSchedule(Long bacSiId, LocalDate ngayLam, LocalTime gioBatDau, LocalTime gioKetThuc,
                                  String ghiChu, Long nguoiTaoId, boolean autoApprove) {
        if (bacSiId == null || ngayLam == null || gioBatDau == null || gioKetThuc == null
                || !gioKetThuc.isAfter(gioBatDau)) {
            return false;
        }
        String trangThai = autoApprove ? "DA_DUYET" : "CHO_DUYET";
        String insertSql = "INSERT INTO lich_lam_viec (bac_si_id, ngay_lam, gio_bat_dau, gio_ket_thuc, "
                         + "trang_thai, ghi_chu, nguoi_tao_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                long lichLamViecId;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, bacSiId);
                    ps.setDate(2, Date.valueOf(ngayLam));
                    ps.setTime(3, Time.valueOf(gioBatDau));
                    ps.setTime(4, Time.valueOf(gioKetThuc));
                    ps.setString(5, trangThai);
                    if (ghiChu != null) {
                        ps.setString(6, ghiChu.trim());
                    } else {
                        ps.setNull(6, Types.VARCHAR);
                    }
                    if (nguoiTaoId != null) {
                        ps.setLong(7, nguoiTaoId);
                    } else {
                        ps.setNull(7, Types.BIGINT);
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            return false;
                        }
                        lichLamViecId = keys.getLong(1);
                    }
                }

                if (autoApprove) {
                    generateThirtyMinSlots(conn, lichLamViecId, bacSiId, ngayLam, gioBatDau, gioKetThuc);
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean approveScheduleAndGenerateSlots(Long lichLamViecId) {
        if (lichLamViecId == null) {
            return false;
        }
        String selectSql = "SELECT bac_si_id, ngay_lam, gio_bat_dau, gio_ket_thuc "
                         + "FROM lich_lam_viec WHERE lich_lam_viec_id = ? FOR UPDATE";
        String updateSql = "UPDATE lich_lam_viec SET trang_thai = 'DA_DUYET' WHERE lich_lam_viec_id = ?";
        String countSlotsSql = "SELECT COUNT(*) FROM khung_gio_kham WHERE lich_lam_viec_id = ?";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                long bacSiId;
                LocalDate ngayLam;
                LocalTime gioBatDau;
                LocalTime gioKetThuc;

                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setLong(1, lichLamViecId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        bacSiId = rs.getLong("bac_si_id");
                        ngayLam = rs.getDate("ngay_lam").toLocalDate();
                        gioBatDau = rs.getTime("gio_bat_dau").toLocalTime();
                        gioKetThuc = rs.getTime("gio_ket_thuc").toLocalTime();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setLong(1, lichLamViecId);
                    ps.executeUpdate();
                }

                int existingSlots = 0;
                try (PreparedStatement ps = conn.prepareStatement(countSlotsSql)) {
                    ps.setLong(1, lichLamViecId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingSlots = rs.getInt(1);
                        }
                    }
                }

                if (existingSlots == 0) {
                    generateThirtyMinSlots(conn, lichLamViecId, bacSiId, ngayLam, gioBatDau, gioKetThuc);
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void ensureSlotsExist(Long bacSiId, LocalDate ngayKham) {
        if (bacSiId == null || ngayKham == null) {
            return;
        }
        String countSql = "SELECT COUNT(*) FROM khung_gio_kham WHERE bac_si_id = ? AND DATE(thoi_gian_bat_dau) = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(countSql)) {
            ps.setLong(1, bacSiId);
            ps.setDate(2, Date.valueOf(ngayKham));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // slots already exist
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        String findScheduleSql = "SELECT lich_lam_viec_id FROM lich_lam_viec WHERE bac_si_id = ? AND ngay_lam = ? LIMIT 1";
        Long scheduleId = null;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(findScheduleSql)) {
            ps.setLong(1, bacSiId);
            ps.setDate(2, Date.valueOf(ngayKham));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    scheduleId = rs.getLong("lich_lam_viec_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (scheduleId == null) {
            String insertScheduleSql = "INSERT INTO lich_lam_viec (bac_si_id, ngay_lam, gio_bat_dau, gio_ket_thuc, trang_thai, ghi_chu) "
                    + "VALUES (?, ?, '08:00:00', '17:00:00', 'DA_DUYET', 'Lịch khám tiêu chuẩn')";
            try (Connection conn = DatabaseConfig.getDataSource().getConnection();
                 PreparedStatement ps = conn.prepareStatement(insertScheduleSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, bacSiId);
                ps.setDate(2, Date.valueOf(ngayKham));
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        scheduleId = rs.getLong(1);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (scheduleId != null) {
            approveScheduleAndGenerateSlots(scheduleId);
        }
    }

    public List<Map<String, Object>> findAvailableSlots(Long bacSiId, LocalDate ngayKham) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (bacSiId == null || ngayKham == null) {
            return list;
        }
        ensureSlotsExist(bacSiId, ngayKham);
        String sql = "SELECT k.khung_gio_id, k.bac_si_id, bs.ho_ten AS ten_bac_si, "
                   + "k.thoi_gian_bat_dau, k.thoi_gian_ket_thuc, k.suc_chua, k.trang_thai, "
                   + "(SELECT COUNT(*) FROM lich_hen lh WHERE lh.khung_gio_id = k.khung_gio_id "
                   + " AND lh.trang_thai NOT IN ('DA_HUY', 'TU_CHOI')) AS da_dat "
                   + "FROM khung_gio_kham k "
                   + "JOIN bac_si bs ON k.bac_si_id = bs.bac_si_id "
                   + "WHERE k.bac_si_id = ? AND DATE(k.thoi_gian_bat_dau) = ? AND k.trang_thai = 'MO' "
                   + "ORDER BY k.thoi_gian_bat_dau ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            ps.setDate(2, Date.valueOf(ngayKham));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int sucChua = rs.getInt("suc_chua");
                    int daDat = rs.getInt("da_dat");
                    int conTrong = Math.max(0, sucChua - daDat);

                    Map<String, Object> row = new HashMap<>();
                    row.put("khungGioId", rs.getLong("khung_gio_id"));
                    row.put("bacSiId", rs.getLong("bac_si_id"));
                    row.put("tenBacSi", rs.getString("ten_bac_si"));
                    Timestamp start = rs.getTimestamp("thoi_gian_bat_dau");
                    Timestamp end = rs.getTimestamp("thoi_gian_ket_thuc");
                    row.put("thoiGianBatDau", start != null ? start.toLocalDateTime() : null);
                    row.put("thoiGianKetThuc", end != null ? end.toLocalDateTime() : null);
                    row.put("sucChua", sucChua);
                    row.put("daDat", daDat);
                    row.put("conTrong", conTrong);
                    row.put("trangThai", rs.getString("trang_thai"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 4. Booking, Multi-Service, Reschedule, Cancel, History & Overbooking
    // =========================================================================

    public Map<String, Object> bookAppointment(Long benhNhanId, Long bacSiId, Long khungGioId,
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

        String lockSlotSql = "SELECT suc_chua, trang_thai, bac_si_id FROM khung_gio_kham WHERE khung_gio_id = ? FOR UPDATE";
        String countBookedSql = "SELECT COUNT(*) FROM lich_hen WHERE khung_gio_id = ? AND trang_thai NOT IN ('DA_HUY', 'TU_CHOI')";
        String checkDupSql = "SELECT COUNT(*) FROM lich_hen WHERE khung_gio_id = ? AND benh_nhan_id = ? "
                           + "AND trang_thai NOT IN ('DA_HUY', 'TU_CHOI')";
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
            conn.setAutoCommit(false);
            try {
                int sucChua;
                String slotTrangThai;
                long slotBacSiId;
                try (PreparedStatement ps = conn.prepareStatement(lockSlotSql)) {
                    ps.setLong(1, khungGioId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("error", "Khung giờ khám không tồn tại.");
                            return result;
                        }
                        sucChua = rs.getInt("suc_chua");
                        slotTrangThai = rs.getString("trang_thai");
                        slotBacSiId = rs.getLong("bac_si_id");
                    }
                }

                if ("DA_DAY".equals(slotTrangThai) || "DONG".equals(slotTrangThai)
                        || "KHOA".equals(slotTrangThai) || "HUY".equals(slotTrangThai)) {
                    conn.rollback();
                    result.put("error", "Khung giờ khám đã đầy hoặc đã đóng.");
                    return result;
                }

                long effectiveBacSiId = (bacSiId != null) ? bacSiId : slotBacSiId;
                if (effectiveBacSiId != slotBacSiId) {
                    conn.rollback();
                    result.put("error", "Khung giờ khám không thuộc bác sĩ đã chọn.");
                    return result;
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
                    conn.rollback();
                    result.put("error", "Khung giờ khám đã hết chỗ.");
                    return result;
                }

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
                    conn.rollback();
                    result.put("error", "Bệnh nhân đã có lịch hẹn trong khung giờ này.");
                    return result;
                }

                String maLichHen = generateUniqueCode(conn, "lich_hen", "ma_lich_hen", "APL", 8);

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
                            conn.rollback();
                            result.put("error", "Không thể tạo lịch hẹn.");
                            return result;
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
                                conn.rollback();
                                result.put("error", "Dịch vụ '" + tenDv + "' chưa có bảng giá hiệu lực.");
                                return result;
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

                String maHoaDon = generateUniqueCode(conn, "hoa_don", "ma_hoa_don", "HD", 8);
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
                            conn.rollback();
                            result.put("error", "Không thể khởi tạo hóa đơn.");
                            return result;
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
                result.put("tongTien", tongTien);
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("error", "Lỗi hệ thống khi đặt lịch: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("error", "Không thể kết nối cơ sở dữ liệu.");
            return result;
        }
    }

    public List<Map<String, Object>> findAppointmentsByPatient(Long benhNhanId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (benhNhanId == null) {
            return list;
        }
        String sql = "SELECT lh.lich_hen_id, lh.ma_lich_hen, lh.benh_nhan_id, lh.bac_si_id, "
                   + "bs.ma_bac_si, bs.ho_ten AS ten_bac_si, lh.khung_gio_id, "
                   + "k.thoi_gian_bat_dau, k.thoi_gian_ket_thuc, lh.ngay_dat, "
                   + "lh.ly_do_kham, lh.trieu_chung_ban_dau, lh.trang_thai, lh.kenh_dat, lh.ghi_chu, "
                   + "hd.hoa_don_id, hd.ma_hoa_don, hd.phai_thanh_toan AS tong_tien, hd.trang_thai AS trang_thai_hoa_don, "
                   + "(SELECT GROUP_CONCAT(ctlh.ten_dich_vu_snapshot SEPARATOR ', ') "
                   + " FROM chi_tiet_lich_hen ctlh WHERE ctlh.lich_hen_id = lh.lich_hen_id) AS danh_sach_dich_vu "
                   + "FROM lich_hen lh "
                   + "JOIN bac_si bs ON lh.bac_si_id = bs.bac_si_id "
                   + "JOIN khung_gio_kham k ON lh.khung_gio_id = k.khung_gio_id "
                   + "LEFT JOIN hoa_don hd ON lh.lich_hen_id = hd.lich_hen_id "
                   + "WHERE lh.benh_nhan_id = ? "
                   + "ORDER BY k.thoi_gian_bat_dau DESC, lh.lich_hen_id DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhNhanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAppointmentRow(rs, false));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> findAllAppointmentsForAdmin() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT lh.lich_hen_id, lh.ma_lich_hen, lh.benh_nhan_id, "
                   + "bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan, "
                   + "lh.bac_si_id, bs.ma_bac_si, bs.ho_ten AS ten_bac_si, lh.khung_gio_id, "
                   + "k.thoi_gian_bat_dau, k.thoi_gian_ket_thuc, lh.ngay_dat, "
                   + "lh.ly_do_kham, lh.trieu_chung_ban_dau, lh.trang_thai, lh.kenh_dat, lh.ghi_chu, "
                   + "hd.hoa_don_id, hd.ma_hoa_don, hd.phai_thanh_toan AS tong_tien, hd.trang_thai AS trang_thai_hoa_don, "
                   + "(SELECT GROUP_CONCAT(ctlh.ten_dich_vu_snapshot SEPARATOR ', ') "
                   + " FROM chi_tiet_lich_hen ctlh WHERE ctlh.lich_hen_id = lh.lich_hen_id) AS danh_sach_dich_vu "
                   + "FROM lich_hen lh "
                   + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                   + "JOIN bac_si bs ON lh.bac_si_id = bs.bac_si_id "
                   + "JOIN khung_gio_kham k ON lh.khung_gio_id = k.khung_gio_id "
                   + "LEFT JOIN hoa_don hd ON lh.lich_hen_id = hd.lich_hen_id "
                   + "ORDER BY lh.ngay_dat DESC, lh.lich_hen_id DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapAppointmentRow(rs, true));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateAppointmentStatus(Long lichHenId, String newStatus, String ghiChu, Long nguoiThucHienId) {
        if (lichHenId == null || newStatus == null || newStatus.isBlank()) {
            return false;
        }
        String lockSql = "SELECT trang_thai, khung_gio_id FROM lich_hen WHERE lich_hen_id = ? FOR UPDATE";
        String updateSql = "UPDATE lich_hen SET trang_thai = ?, ghi_chu = ?, nguoi_xu_ly_id = ? WHERE lich_hen_id = ?";
        String historySql = "INSERT INTO lich_su_lich_hen "
                          + "(lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                          + "VALUES (?, ?, ?, 'CAP_NHAT_TRANG_THAI', ?, ?)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                String oldStatus;
                long khungGioId;
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        oldStatus = rs.getString("trang_thai");
                        khungGioId = rs.getLong("khung_gio_id");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus.trim());
                    if (ghiChu != null) {
                        ps.setString(2, ghiChu.trim());
                    } else {
                        ps.setNull(2, Types.VARCHAR);
                    }
                    if (nguoiThucHienId != null) {
                        ps.setLong(3, nguoiThucHienId);
                    } else {
                        ps.setNull(3, Types.BIGINT);
                    }
                    ps.setLong(4, lichHenId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setLong(1, lichHenId);
                    ps.setString(2, oldStatus);
                    ps.setString(3, newStatus.trim());
                    if (ghiChu != null) {
                        ps.setString(4, ghiChu.trim());
                    } else {
                        ps.setNull(4, Types.VARCHAR);
                    }
                    if (nguoiThucHienId != null) {
                        ps.setLong(5, nguoiThucHienId);
                    } else {
                        ps.setNull(5, Types.BIGINT);
                    }
                    ps.executeUpdate();
                }

                if ("DA_HUY".equals(newStatus) || "TU_CHOI".equals(newStatus)) {
                    reopenSlotIfAvailable(conn, khungGioId);
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Object> rescheduleAppointment(Long lichHenId, Long newKhungGioId, String lyDo,
                                                     Long nguoiThucHienId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (lichHenId == null || newKhungGioId == null) {
            result.put("error", "Thiếu thông tin lịch hẹn hoặc khung giờ mới.");
            return result;
        }

        String lockApptSql = "SELECT trang_thai, khung_gio_id FROM lich_hen WHERE lich_hen_id = ? FOR UPDATE";
        String lockNewSlotSql = "SELECT suc_chua, trang_thai, bac_si_id FROM khung_gio_kham WHERE khung_gio_id = ? FOR UPDATE";
        String countBookedSql = "SELECT COUNT(*) FROM lich_hen WHERE khung_gio_id = ? AND trang_thai NOT IN ('DA_HUY', 'TU_CHOI')";
        String updateApptSql = "UPDATE lich_hen SET khung_gio_id = ?, bac_si_id = ?, nguoi_xu_ly_id = ? WHERE lich_hen_id = ?";
        String markFullSql = "UPDATE khung_gio_kham SET trang_thai = 'DA_DAY' WHERE khung_gio_id = ?";
        String historySql = "INSERT INTO lich_su_lich_hen "
                          + "(lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                          + "VALUES (?, ?, ?, 'DOI_LICH', ?, ?)";

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus;
                long oldKhungGioId;
                try (PreparedStatement ps = conn.prepareStatement(lockApptSql)) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("error", "Không tìm thấy lịch hẹn.");
                            return result;
                        }
                        currentStatus = rs.getString("trang_thai");
                        oldKhungGioId = rs.getLong("khung_gio_id");
                    }
                }

                if ("DA_HUY".equals(currentStatus) || "TU_CHOI".equals(currentStatus)
                        || "HOAN_THANH".equals(currentStatus)) {
                    conn.rollback();
                    result.put("error", "Không thể đổi lịch cho lịch hẹn ở trạng thái " + currentStatus + ".");
                    return result;
                }
                if (oldKhungGioId == newKhungGioId) {
                    conn.rollback();
                    result.put("error", "Khung giờ mới trùng với khung giờ hiện tại.");
                    return result;
                }

                int newSucChua;
                String newSlotStatus;
                long newBacSiId;
                try (PreparedStatement ps = conn.prepareStatement(lockNewSlotSql)) {
                    ps.setLong(1, newKhungGioId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            result.put("error", "Khung giờ mới không tồn tại.");
                            return result;
                        }
                        newSucChua = rs.getInt("suc_chua");
                        newSlotStatus = rs.getString("trang_thai");
                        newBacSiId = rs.getLong("bac_si_id");
                    }
                }

                if (!"MO".equals(newSlotStatus)) {
                    conn.rollback();
                    result.put("error", "Khung giờ mới không còn mở.");
                    return result;
                }

                int booked = 0;
                try (PreparedStatement ps = conn.prepareStatement(countBookedSql)) {
                    ps.setLong(1, newKhungGioId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            booked = rs.getInt(1);
                        }
                    }
                }
                if (booked >= newSucChua) {
                    conn.rollback();
                    result.put("error", "Khung giờ mới đã đủ số lượng bệnh nhân.");
                    return result;
                }

                try (PreparedStatement ps = conn.prepareStatement(updateApptSql)) {
                    ps.setLong(1, newKhungGioId);
                    ps.setLong(2, newBacSiId);
                    if (nguoiThucHienId != null) {
                        ps.setLong(3, nguoiThucHienId);
                    } else {
                        ps.setNull(3, Types.BIGINT);
                    }
                    ps.setLong(4, lichHenId);
                    ps.executeUpdate();
                }

                if (booked + 1 >= newSucChua) {
                    try (PreparedStatement ps = conn.prepareStatement(markFullSql)) {
                        ps.setLong(1, newKhungGioId);
                        ps.executeUpdate();
                    }
                }

                reopenSlotIfAvailable(conn, oldKhungGioId);

                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setLong(1, lichHenId);
                    ps.setString(2, currentStatus);
                    ps.setString(3, currentStatus);
                    if (lyDo != null) {
                        ps.setString(4, lyDo.trim());
                    } else {
                        ps.setNull(4, Types.VARCHAR);
                    }
                    if (nguoiThucHienId != null) {
                        ps.setLong(5, nguoiThucHienId);
                    } else {
                        ps.setNull(5, Types.BIGINT);
                    }
                    ps.executeUpdate();
                }

                conn.commit();
                result.put("success", true);
                result.put("lichHenId", lichHenId);
                result.put("newKhungGioId", newKhungGioId);
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("error", "Lỗi hệ thống khi đổi lịch: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("error", "Không thể kết nối cơ sở dữ liệu.");
            return result;
        }
    }

    public List<Map<String, Object>> findAppointmentHistory(Long lichHenId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (lichHenId == null) {
            return list;
        }
        String sql = "SELECT lslh.lich_su_id, lslh.lich_hen_id, lslh.trang_thai_cu, lslh.trang_thai_moi, "
                   + "lslh.hanh_dong, lslh.ly_do, lslh.nguoi_thuc_hien_id, tk.ten_dang_nhap, lslh.thoi_gian "
                   + "FROM lich_su_lich_hen lslh "
                   + "LEFT JOIN tai_khoan tk ON lslh.nguoi_thuc_hien_id = tk.tai_khoan_id "
                   + "WHERE lslh.lich_hen_id = ? "
                   + "ORDER BY lslh.thoi_gian DESC, lslh.lich_su_id DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, lichHenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("lichSuId", rs.getLong("lich_su_id"));
                    row.put("lichHenId", rs.getLong("lich_hen_id"));
                    row.put("trangThaiCu", rs.getString("trang_thai_cu"));
                    row.put("trangThaiMoi", rs.getString("trang_thai_moi"));
                    row.put("hanhDong", rs.getString("hanh_dong"));
                    row.put("lyDo", rs.getString("ly_do"));
                    long nguoiId = rs.getLong("nguoi_thuc_hien_id");
                    row.put("nguoiThucHienId", rs.wasNull() ? null : nguoiId);
                    row.put("tenDangNhap", rs.getString("ten_dang_nhap"));
                    Timestamp ts = rs.getTimestamp("thoi_gian");
                    row.put("thoiGian", ts != null ? ts.toLocalDateTime() : null);
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 5. SePay Integration & Webhook
    // =========================================================================

    public Map<String, Object> findPaymentInfoByMaLichHen(String maLichHen) {
        if (maLichHen == null || maLichHen.isBlank()) {
            return null;
        }
        String sql = "SELECT lh.lich_hen_id, lh.ma_lich_hen, lh.trang_thai AS trang_thai_lich_hen, "
                   + "hd.hoa_don_id, hd.ma_hoa_don, hd.phai_thanh_toan, hd.trang_thai AS trang_thai_hoa_don, "
                   + "bn.ho_ten AS ten_benh_nhan, bs.ho_ten AS ten_bac_si, k.thoi_gian_bat_dau "
                   + "FROM lich_hen lh "
                   + "JOIN hoa_don hd ON lh.lich_hen_id = hd.lich_hen_id "
                   + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                   + "JOIN bac_si bs ON lh.bac_si_id = bs.bac_si_id "
                   + "JOIN khung_gio_kham k ON lh.khung_gio_id = k.khung_gio_id "
                   + "WHERE lh.ma_lich_hen = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLichHen.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("lichHenId", rs.getLong("lich_hen_id"));
                    row.put("maLichHen", rs.getString("ma_lich_hen"));
                    row.put("hoaDonId", rs.getLong("hoa_don_id"));
                    row.put("maHoaDon", rs.getString("ma_hoa_don"));
                    row.put("phaiThanhToan", rs.getBigDecimal("phai_thanh_toan"));
                    row.put("trangThaiHoaDon", rs.getString("trang_thai_hoa_don"));
                    row.put("trangThaiLichHen", rs.getString("trang_thai_lich_hen"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("tenBacSi", rs.getString("ten_bac_si"));
                    Timestamp ts = rs.getTimestamp("thoi_gian_bat_dau");
                    row.put("thoiGianBatDau", ts != null ? ts.toLocalDateTime() : null);
                    return row;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<String, Object> processSePayWebhook(String maThanhToan, BigDecimal soTien, String maGiaoDichNgoai) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (maThanhToan == null || maThanhToan.isBlank()) {
            result.put("error", "Thiếu mã thanh toán.");
            return result;
        }
        String trimmedCode = maThanhToan.trim();
        String trimmedExtId = (maGiaoDichNgoai != null && !maGiaoDichNgoai.isBlank()) ? maGiaoDichNgoai.trim() : null;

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
                        ps.setString(2, "Thanh toán SePay thành công (" + trimmedCode + ")");
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                result.put("success", true);
                result.put("idempotent", false);
                result.put("hoaDonId", hoaDonId);
                result.put("lichHenId", lichHenId);
                result.put("maLichHen", maLichHen);
                result.put("maHoaDon", maHoaDon);
                return result;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                result.put("error", "Lỗi xử lý webhook SePay: " + e.getMessage());
                return result;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("error", "Không thể kết nối cơ sở dữ liệu.");
            return result;
        }
    }

    // =========================================================================
    // Private Helpers
    // =========================================================================

    private String buildDichVuWithPriceQuery(boolean filterByChuyenKhoa) {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT dv.dich_vu_id, dv.ma_dich_vu, dv.ten_dich_vu, dv.mo_ta, dv.thoi_luong_phut, ")
          .append("bg.don_gia, ck.chuyen_khoa_id, ck.ten_chuyen_khoa ")
          .append("FROM dich_vu dv ")
          .append("LEFT JOIN chuyen_khoa_dich_vu ckdv ON dv.dich_vu_id = ckdv.dich_vu_id ")
          .append("LEFT JOIN chuyen_khoa ck ON ckdv.chuyen_khoa_id = ck.chuyen_khoa_id ")
          .append("LEFT JOIN bang_gia_dich_vu bg ON bg.bang_gia_id = (")
          .append("  SELECT bg2.bang_gia_id FROM bang_gia_dich_vu bg2 ")
          .append("  WHERE bg2.dich_vu_id = dv.dich_vu_id ")
          .append("    AND bg2.hieu_luc_tu <= NOW() ")
          .append("    AND (bg2.hieu_luc_den IS NULL OR bg2.hieu_luc_den > NOW()) ")
          .append("  ORDER BY bg2.hieu_luc_tu DESC, bg2.bang_gia_id DESC LIMIT 1")
          .append(") ");
        if (filterByChuyenKhoa) {
            sb.append("WHERE ckdv.chuyen_khoa_id = ? AND dv.trang_thai = 'HOAT_DONG' ");
        }
        sb.append("ORDER BY dv.dich_vu_id ASC");
        return sb.toString();
    }

    private Map<String, Object> mapDichVuRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        row.put("dichVuId", rs.getLong("dich_vu_id"));
        row.put("maDichVu", rs.getString("ma_dich_vu"));
        row.put("tenDichVu", rs.getString("ten_dich_vu"));
        row.put("moTa", rs.getString("mo_ta"));
        row.put("thoiLuongPhut", rs.getInt("thoi_luong_phut"));
        row.put("donGia", rs.getBigDecimal("don_gia"));
        long ckId = rs.getLong("chuyen_khoa_id");
        row.put("chuyenKhoaId", rs.wasNull() ? null : ckId);
        row.put("tenChuyenKhoa", rs.getString("ten_chuyen_khoa"));
        return row;
    }

    private Map<String, Object> mapAppointmentRow(ResultSet rs, boolean includePatient) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        row.put("lichHenId", rs.getLong("lich_hen_id"));
        row.put("maLichHen", rs.getString("ma_lich_hen"));
        row.put("benhNhanId", rs.getLong("benh_nhan_id"));
        if (includePatient) {
            row.put("maBenhNhan", rs.getString("ma_benh_nhan"));
            row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
        }
        row.put("bacSiId", rs.getLong("bac_si_id"));
        row.put("maBacSi", rs.getString("ma_bac_si"));
        row.put("tenBacSi", rs.getString("ten_bac_si"));
        row.put("khungGioId", rs.getLong("khung_gio_id"));
        Timestamp start = rs.getTimestamp("thoi_gian_bat_dau");
        Timestamp end = rs.getTimestamp("thoi_gian_ket_thuc");
        Timestamp ngayDat = rs.getTimestamp("ngay_dat");
        row.put("thoiGianBatDau", start != null ? start.toLocalDateTime() : null);
        row.put("thoiGianKetThuc", end != null ? end.toLocalDateTime() : null);
        row.put("ngayDat", ngayDat != null ? ngayDat.toLocalDateTime() : null);
        row.put("lyDoKham", rs.getString("ly_do_kham"));
        row.put("trieuChungBanDau", rs.getString("trieu_chung_ban_dau"));
        row.put("trangThai", rs.getString("trang_thai"));
        row.put("kenhDat", rs.getString("kenh_dat"));
        row.put("ghiChu", rs.getString("ghi_chu"));
        row.put("danhSachDichVu", rs.getString("danh_sach_dich_vu"));
        long hdId = rs.getLong("hoa_don_id");
        row.put("hoaDonId", rs.wasNull() ? null : hdId);
        row.put("maHoaDon", rs.getString("ma_hoa_don"));
        row.put("tongTien", rs.getBigDecimal("tong_tien"));
        row.put("trangThaiHoaDon", rs.getString("trang_thai_hoa_don"));
        return row;
    }

    private void generateThirtyMinSlots(Connection conn, long lichLamViecId, long bacSiId,
                                        LocalDate ngayLam, LocalTime gioBatDau, LocalTime gioKetThuc)
            throws SQLException {
        String sql = "INSERT INTO khung_gio_kham "
                   + "(lich_lam_viec_id, bac_si_id, thoi_gian_bat_dau, thoi_gian_ket_thuc, suc_chua, trang_thai) "
                   + "VALUES (?, ?, ?, ?, 1, 'MO')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalTime cursor = gioBatDau;
            while (!cursor.plusMinutes(30).isAfter(gioKetThuc)) {
                LocalTime next = cursor.plusMinutes(30);
                ps.setLong(1, lichLamViecId);
                ps.setLong(2, bacSiId);
                ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.of(ngayLam, cursor)));
                ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.of(ngayLam, next)));
                ps.addBatch();
                cursor = next;
            }
            ps.executeBatch();
        }
    }

    private void reopenSlotIfAvailable(Connection conn, long khungGioId) throws SQLException {
        String sql = "UPDATE khung_gio_kham k SET k.trang_thai = 'MO' "
                   + "WHERE k.khung_gio_id = ? AND k.trang_thai = 'DA_DAY' "
                   + "AND (SELECT COUNT(*) FROM lich_hen lh WHERE lh.khung_gio_id = k.khung_gio_id "
                   + "     AND lh.trang_thai NOT IN ('DA_HUY', 'TU_CHOI')) < k.suc_chua";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, khungGioId);
            ps.executeUpdate();
        }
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
        throw new SQLException("Could not generate unique code for " + table + "." + column);
    }

    // =========================================================================
    // 6. Doctor Manual Slot Lock/Unlock & Leave Request
    // =========================================================================

    public List<Map<String, Object>> findAllSlotsByDoctorAndDate(Long bacSiId, LocalDate ngayKham) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (bacSiId == null || ngayKham == null) {
            return list;
        }
        String sql = "SELECT k.khung_gio_id, k.thoi_gian_bat_dau, k.thoi_gian_ket_thuc, k.suc_chua, k.trang_thai, "
                   + "(SELECT COUNT(*) FROM lich_hen lh WHERE lh.khung_gio_id = k.khung_gio_id "
                   + " AND lh.trang_thai NOT IN ('DA_HUY', 'TU_CHOI')) AS da_dat "
                   + "FROM khung_gio_kham k "
                   + "WHERE k.bac_si_id = ? AND DATE(k.thoi_gian_bat_dau) = ? "
                   + "ORDER BY k.thoi_gian_bat_dau ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            ps.setDate(2, Date.valueOf(ngayKham));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("khungGioId", rs.getLong("khung_gio_id"));
                    Timestamp start = rs.getTimestamp("thoi_gian_bat_dau");
                    Timestamp end = rs.getTimestamp("thoi_gian_ket_thuc");
                    row.put("thoiGianBatDau", start != null ? start.toLocalDateTime().toLocalTime().toString() : "");
                    row.put("thoiGianKetThuc", end != null ? end.toLocalDateTime().toLocalTime().toString() : "");
                    row.put("sucChua", rs.getInt("suc_chua"));
                    row.put("daDat", rs.getInt("da_dat"));
                    row.put("trangThai", rs.getString("trang_thai"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean toggleSlotStatus(Long khungGioId, Long bacSiId, String newStatus) {
        if (khungGioId == null || bacSiId == null) {
            return false;
        }
        String status = "KHOA".equals(newStatus) ? "KHOA" : "MO";
        String sql = "UPDATE khung_gio_kham SET trang_thai = ? WHERE khung_gio_id = ? AND bac_si_id = ? AND trang_thai <> 'DA_DAY'";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, khungGioId);
            ps.setLong(3, bacSiId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean requestLeaveForSchedule(Long lichLamViecId, Long bacSiId, String lyDo) {
        if (lichLamViecId == null || bacSiId == null) {
            return false;
        }
        String note = (lyDo != null && !lyDo.isBlank()) ? ("Xin nghỉ: " + lyDo.trim()) : "Bác sĩ đăng ký nghỉ phép";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE lich_lam_viec SET trang_thai = 'HUY', ghi_chu = ? WHERE lich_lam_viec_id = ? AND bac_si_id = ?")) {
                    ps.setString(1, note);
                    ps.setLong(2, lichLamViecId);
                    ps.setLong(3, bacSiId);
                    updated = ps.executeUpdate();
                }
                if (updated > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE khung_gio_kham SET trang_thai = 'KHOA' WHERE lich_lam_viec_id = ? AND trang_thai = 'MO'")) {
                        ps.setLong(1, lichLamViecId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return updated > 0;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
