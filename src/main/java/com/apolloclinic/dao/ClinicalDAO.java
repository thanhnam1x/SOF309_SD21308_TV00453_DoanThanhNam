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
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * DAO tổng hợp cho Module 3: Khám chữa bệnh & Hồ sơ Bệnh án (11 bảng):
 * hang_doi, luot_kham, benh_an, chan_doan, chi_tiet_chan_doan, lich_su_benh_an,
 * thuoc, don_thuoc, chi_tiet_don_thuoc, chi_dinh_xet_nghiem, ket_qua_xet_nghiem.
 */
public class ClinicalDAO {

    // =========================================================================
    // 1. Doctor Dashboard Stats
    // =========================================================================

    public Map<String, Object> getDoctorDashboardStats(Long bacSiId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("waitingCount", 0);
        stats.put("examiningCount", 0);
        stats.put("completedTodayCount", 0);
        stats.put("totalRecordsCount", 0);
        stats.put("pendingLabsCount", 0);

        if (bacSiId == null) {
            return stats;
        }

        String queueSql = "SELECT hd.trang_thai, COUNT(*) AS cnt "
                + "FROM hang_doi hd "
                + "JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id "
                + "WHERE lh.bac_si_id = ? AND hd.ngay_kham >= CURDATE() "
                + "GROUP BY hd.trang_thai";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(queueSql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                int waiting = 0;
                int examining = 0;
                int completed = 0;
                while (rs.next()) {
                    String st = rs.getString("trang_thai");
                    int cnt = rs.getInt("cnt");
                    if ("DANG_CHO".equals(st) || "DANG_GOI".equals(st)) {
                        waiting += cnt;
                    } else if ("DANG_KHAM".equals(st)) {
                        examining += cnt;
                    } else if ("DA_KHAM".equals(st)) {
                        completed += cnt;
                    }
                }
                stats.put("waitingCount", waiting);
                stats.put("examiningCount", examining);
                stats.put("completedTodayCount", completed);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String totalSql = "SELECT COUNT(*) FROM luot_kham WHERE bac_si_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(totalSql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalRecordsCount", rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String labSql = "SELECT COUNT(*) FROM chi_dinh_xet_nghiem "
                + "WHERE bac_si_chi_dinh_id = ? AND trang_thai IN ('CHO_THUC_HIEN', 'DANG_THUC_HIEN')";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(labSql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("pendingLabsCount", rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    // =========================================================================
    // 2. Queue Management (hang_doi) & Check-in
    // =========================================================================

    public List<Map<String, Object>> findQueueByDoctorAndDate(Long bacSiId, LocalDate ngayKham) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (bacSiId == null) {
            return list;
        }
        StringBuilder sql = new StringBuilder(
                "SELECT hd.hang_doi_id, hd.lich_hen_id, hd.so_thu_tu, hd.ngay_kham, hd.trang_thai, "
                + "hd.thoi_gian_checkin, hd.thoi_gian_goi, "
                + "lh.ma_lich_hen, lh.ly_do_kham, lh.trieu_chung_ban_dau AS trieu_chung, lh.trang_thai AS trang_thai_lich_hen, "
                + "bn.benh_nhan_id, bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan, bn.gioi_tinh, bn.ngay_sinh, "
                + "tk.so_dien_thoai, "
                + "kg.thoi_gian_bat_dau, kg.thoi_gian_ket_thuc, "
                + "lk.luot_kham_id, lk.trang_thai AS trang_thai_luot_kham, "
                + "ba.benh_an_id, ba.ma_benh_an "
                + "FROM hang_doi hd "
                + "JOIN lich_hen lh ON hd.lich_hen_id = lh.lich_hen_id "
                + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                + "LEFT JOIN tai_khoan tk ON bn.tai_khoan_id = tk.tai_khoan_id "
                + "LEFT JOIN khung_gio_kham kg ON lh.khung_gio_id = kg.khung_gio_id "
                + "LEFT JOIN luot_kham lk ON lh.lich_hen_id = lk.lich_hen_id "
                + "LEFT JOIN benh_an ba ON lk.luot_kham_id = ba.luot_kham_id "
                + "WHERE lh.bac_si_id = ? ");
        if (ngayKham != null) {
            sql.append("AND hd.ngay_kham = ? ");
        }
        sql.append("ORDER BY hd.ngay_kham DESC, FIELD(hd.trang_thai, 'DANG_KHAM', 'DANG_GOI', 'DANG_CHO', 'BO_QUA', 'DA_KHAM', 'HUY'), hd.so_thu_tu ASC");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, bacSiId);
            if (ngayKham != null) {
                ps.setDate(2, Date.valueOf(ngayKham));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("hangDoiId", rs.getLong("hang_doi_id"));
                    row.put("lichHenId", rs.getLong("lich_hen_id"));
                    row.put("soThuTu", rs.getInt("so_thu_tu"));
                    Date nk = rs.getDate("ngay_kham");
                    row.put("ngayKham", nk != null ? nk.toLocalDate() : null);
                    row.put("trangThai", rs.getString("trang_thai"));
                    row.put("thoiGianCheckin", rs.getTimestamp("thoi_gian_checkin"));
                    row.put("thoiGianGoi", rs.getTimestamp("thoi_gian_goi"));
                    row.put("maLichHen", rs.getString("ma_lich_hen"));
                    row.put("lyDoKham", rs.getString("ly_do_kham"));
                    row.put("trieuChung", rs.getString("trieu_chung"));
                    row.put("trangThaiLichHen", rs.getString("trang_thai_lich_hen"));
                    row.put("benhNhanId", rs.getLong("benh_nhan_id"));
                    row.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("gioiTinh", rs.getString("gioi_tinh"));
                    row.put("ngaySinh", rs.getDate("ngay_sinh"));
                    row.put("soDienThoai", rs.getString("so_dien_thoai"));
                    row.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    row.put("thoiGianKetThuc", rs.getTimestamp("thoi_gian_ket_thuc"));
                    long lkId = rs.getLong("luot_kham_id");
                    row.put("luotKhamId", rs.wasNull() ? null : lkId);
                    row.put("trangThaiLuotKham", rs.getString("trang_thai_luot_kham"));
                    long baId = rs.getLong("benh_an_id");
                    row.put("benhAnId", rs.wasNull() ? null : baId);
                    row.put("maBenhAn", rs.getString("ma_benh_an"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> findAppointmentsEligibleForCheckIn(Long bacSiId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (bacSiId == null) {
            return list;
        }
        String sql = "SELECT lh.lich_hen_id, lh.ma_lich_hen, lh.ly_do_kham, lh.trang_thai, "
                + "bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan, "
                + "kg.thoi_gian_bat_dau, kg.thoi_gian_ket_thuc "
                + "FROM lich_hen lh "
                + "JOIN benh_nhan bn ON lh.benh_nhan_id = bn.benh_nhan_id "
                + "LEFT JOIN khung_gio_kham kg ON lh.khung_gio_id = kg.khung_gio_id "
                + "LEFT JOIN hang_doi hd ON lh.lich_hen_id = hd.lich_hen_id "
                + "WHERE lh.bac_si_id = ? "
                + "AND hd.hang_doi_id IS NULL "
                + "AND lh.trang_thai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DA_TIEP_NHAN') "
                + "ORDER BY kg.thoi_gian_bat_dau ASC, lh.lich_hen_id DESC LIMIT 20";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("lichHenId", rs.getLong("lich_hen_id"));
                    row.put("maLichHen", rs.getString("ma_lich_hen"));
                    row.put("lyDoKham", rs.getString("ly_do_kham"));
                    row.put("trangThai", rs.getString("trang_thai"));
                    row.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    row.put("thoiGianKetThuc", rs.getTimestamp("thoi_gian_ket_thuc"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean checkInAppointment(Long lichHenId, LocalDate ngayKham) {
        if (lichHenId == null) {
            return false;
        }
        LocalDate targetDate = (ngayKham != null) ? ngayKham : LocalDate.now();
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Check if already in queue
                String checkSql = "SELECT hang_doi_id FROM hang_doi WHERE lich_hen_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.commit();
                            return true;
                        }
                    }
                }

                // Get next sequence number for targetDate
                int nextStt = 1;
                String maxSql = "SELECT COALESCE(MAX(so_thu_tu), 0) + 1 FROM hang_doi WHERE ngay_kham = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(maxSql)) {
                    ps.setDate(1, Date.valueOf(targetDate));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            nextStt = rs.getInt(1);
                        }
                    }
                }

                String insertSql = "INSERT INTO hang_doi (lich_hen_id, so_thu_tu, ngay_kham, trang_thai, thoi_gian_checkin) "
                        + "VALUES (?, ?, ?, 'DANG_CHO', NOW())";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setLong(1, lichHenId);
                    ps.setInt(2, nextStt);
                    ps.setDate(3, Date.valueOf(targetDate));
                    ps.executeUpdate();
                }

                String updateLhSql = "UPDATE lich_hen SET trang_thai = 'DA_TIEP_NHAN' WHERE lich_hen_id = ? "
                        + "AND trang_thai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN')";
                try (PreparedStatement ps = conn.prepareStatement(updateLhSql)) {
                    ps.setLong(1, lichHenId);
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

    public boolean updateQueueStatus(Long hangDoiId, String newStatus) {
        if (hangDoiId == null || newStatus == null) {
            return false;
        }
        String sql = "DANG_GOI".equals(newStatus)
                ? "UPDATE hang_doi SET trang_thai = ?, thoi_gian_goi = NOW() WHERE hang_doi_id = ?"
                : "UPDATE hang_doi SET trang_thai = ? WHERE hang_doi_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, hangDoiId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // 3. Start / Resume Examination (luot_kham + benh_an + lich_su_benh_an)
    // =========================================================================

    public Long startOrResumeExamination(Long lichHenId, Long bacSiId, Long taiKhoanId, String clientIp) {
        if (lichHenId == null || bacSiId == null || taiKhoanId == null) {
            return null;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long benhNhanId = null;
                String trieuChung = null;
                String lhSql = "SELECT benh_nhan_id, trieu_chung_ban_dau FROM lich_hen WHERE lich_hen_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(lhSql)) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }
                        benhNhanId = rs.getLong("benh_nhan_id");
                        trieuChung = rs.getString("trieu_chung_ban_dau");
                    }
                }

                // Update hang_doi if present
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE hang_doi SET trang_thai = 'DANG_KHAM', thoi_gian_goi = COALESCE(thoi_gian_goi, NOW()) WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                // Update lich_hen status
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE lich_hen SET trang_thai = 'DANG_KHAM' WHERE lich_hen_id = ? AND trang_thai <> 'HOAN_THANH'")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                // Find or create luot_kham
                Long luotKhamId = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT luot_kham_id FROM luot_kham WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            luotKhamId = rs.getLong("luot_kham_id");
                        }
                    }
                }
                if (luotKhamId == null) {
                    String insLk = "INSERT INTO luot_kham (lich_hen_id, benh_nhan_id, bac_si_id, thoi_gian_bat_dau, trang_thai) "
                            + "VALUES (?, ?, ?, NOW(), 'DANG_KHAM')";
                    try (PreparedStatement ps = conn.prepareStatement(insLk, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, lichHenId);
                        ps.setLong(2, benhNhanId);
                        ps.setLong(3, bacSiId);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                luotKhamId = rs.getLong(1);
                            }
                        }
                    }
                }

                // Find or create benh_an
                Long benhAnId = null;
                boolean newlyCreated = false;
                try (PreparedStatement ps = conn.prepareStatement("SELECT benh_an_id FROM benh_an WHERE luot_kham_id = ?")) {
                    ps.setLong(1, luotKhamId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            benhAnId = rs.getLong("benh_an_id");
                        }
                    }
                }
                if (benhAnId == null) {
                    String maBenhAn = generateCode("BA");
                    String insBa = "INSERT INTO benh_an (luot_kham_id, ma_benh_an, trieu_chung, nguoi_tao_id) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insBa, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, luotKhamId);
                        ps.setString(2, maBenhAn);
                        ps.setString(3, trieuChung);
                        ps.setLong(4, taiKhoanId);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                benhAnId = rs.getLong(1);
                                newlyCreated = true;
                            }
                        }
                    }
                }

                if (newlyCreated && benhAnId != null) {
                    insertRecordAudit(conn, benhAnId, taiKhoanId, "TAO_MOI",
                            "{\"su_kien\":\"Khoi tao ho so benh an cho luot kham\"}", clientIp);
                }

                conn.commit();
                return benhAnId;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return null;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Map<String, Object>> findRecentEncountersByDoctor(Long bacSiId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (bacSiId == null) {
            return list;
        }
        String sql = "SELECT ba.benh_an_id, ba.ma_benh_an, ba.ngay_tao, "
                + "lk.luot_kham_id, lk.trang_thai AS trang_thai_luot_kham, lk.thoi_gian_bat_dau, lk.thoi_gian_ket_thuc, "
                + "lh.lich_hen_id, lh.ma_lich_hen, lh.ly_do_kham, "
                + "bn.benh_nhan_id, bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan "
                + "FROM luot_kham lk "
                + "JOIN benh_an ba ON lk.luot_kham_id = ba.luot_kham_id "
                + "JOIN lich_hen lh ON lk.lich_hen_id = lh.lich_hen_id "
                + "JOIN benh_nhan bn ON lk.benh_nhan_id = bn.benh_nhan_id "
                + "WHERE lk.bac_si_id = ? "
                + "ORDER BY FIELD(lk.trang_thai, 'DANG_KHAM', 'CHO_KHAM', 'TAM_DUNG', 'HOAN_THANH'), lk.thoi_gian_bat_dau DESC "
                + "LIMIT 20";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bacSiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("benhAnId", rs.getLong("benh_an_id"));
                    row.put("maBenhAn", rs.getString("ma_benh_an"));
                    row.put("ngayTao", rs.getTimestamp("ngay_tao"));
                    row.put("luotKhamId", rs.getLong("luot_kham_id"));
                    row.put("trangThaiLuotKham", rs.getString("trang_thai_luot_kham"));
                    row.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    row.put("thoiGianKetThuc", rs.getTimestamp("thoi_gian_ket_thuc"));
                    row.put("lichHenId", rs.getLong("lich_hen_id"));
                    row.put("maLichHen", rs.getString("ma_lich_hen"));
                    row.put("lyDoKham", rs.getString("ly_do_kham"));
                    row.put("benhNhanId", rs.getLong("benh_nhan_id"));
                    row.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 4. Full Medical Record Detail & Update
    // =========================================================================

    public Map<String, Object> findMedicalRecordDetail(Long benhAnId) {
        if (benhAnId == null) {
            return null;
        }
        String sql = "SELECT ba.*, "
                + "lk.luot_kham_id, lk.lich_hen_id, lk.benh_nhan_id, lk.bac_si_id, "
                + "lk.thoi_gian_bat_dau, lk.thoi_gian_ket_thuc, lk.trang_thai AS trang_thai_luot_kham, "
                + "lh.ma_lich_hen, lh.ly_do_kham, "
                + "bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan, bn.ngay_sinh, bn.gioi_tinh, bn.dia_chi_chi_tiet, "
                + "tkbn.so_dien_thoai AS sdt_benh_nhan, tkbn.email AS email_benh_nhan, "
                + "bs.ho_ten AS ten_bac_si, bs.hoc_vi "
                + "FROM benh_an ba "
                + "JOIN luot_kham lk ON ba.luot_kham_id = lk.luot_kham_id "
                + "JOIN lich_hen lh ON lk.lich_hen_id = lh.lich_hen_id "
                + "JOIN benh_nhan bn ON lk.benh_nhan_id = bn.benh_nhan_id "
                + "LEFT JOIN tai_khoan tkbn ON bn.tai_khoan_id = tkbn.tai_khoan_id "
                + "JOIN bac_si bs ON lk.bac_si_id = bs.bac_si_id "
                + "WHERE ba.benh_an_id = ?";

        Map<String, Object> detail = null;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    detail = new HashMap<>();
                    detail.put("benhAnId", rs.getLong("benh_an_id"));
                    detail.put("luotKhamId", rs.getLong("luot_kham_id"));
                    detail.put("lichHenId", rs.getLong("lich_hen_id"));
                    detail.put("benhNhanId", rs.getLong("benh_nhan_id"));
                    detail.put("bacSiId", rs.getLong("bac_si_id"));
                    detail.put("maBenhAn", rs.getString("ma_benh_an"));
                    detail.put("maLichHen", rs.getString("ma_lich_hen"));
                    detail.put("lyDoKham", rs.getString("ly_do_kham"));
                    detail.put("tienSuBenh", rs.getString("tien_su_benh"));
                    detail.put("tienSuDiUng", rs.getString("tien_su_di_ung"));
                    detail.put("mach", rs.getObject("mach"));
                    detail.put("nhietDo", rs.getBigDecimal("nhiet_do"));
                    detail.put("huyetAp", rs.getString("huyet_ap"));
                    detail.put("nhipTho", rs.getObject("nhip_tho"));
                    detail.put("canNang", rs.getBigDecimal("can_nang"));
                    detail.put("chieuCao", rs.getBigDecimal("chieu_cao"));
                    detail.put("trieuChung", rs.getString("trieu_chung"));
                    detail.put("ketQuaKham", rs.getString("ket_qua_kham"));
                    detail.put("huongDieuTri", rs.getString("huong_dieu_tri"));
                    detail.put("ghiChu", rs.getString("ghi_chu"));
                    detail.put("ngayTao", rs.getTimestamp("ngay_tao"));
                    detail.put("ngayCapNhat", rs.getTimestamp("ngay_cap_nhat"));
                    detail.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    detail.put("thoiGianKetThuc", rs.getTimestamp("thoi_gian_ket_thuc"));
                    detail.put("trangThaiLuotKham", rs.getString("trang_thai_luot_kham"));
                    detail.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                    detail.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    detail.put("ngaySinh", rs.getDate("ngay_sinh"));
                    detail.put("gioiTinh", rs.getString("gioi_tinh"));
                    detail.put("diaChi", rs.getString("dia_chi_chi_tiet"));
                    detail.put("sdtBenhNhan", rs.getString("sdt_benh_nhan"));
                    detail.put("emailBenhNhan", rs.getString("email_benh_nhan"));
                    detail.put("tenBacSi", rs.getString("ten_bac_si"));
                    detail.put("hocVi", rs.getString("hoc_vi"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        if (detail == null) {
            return null;
        }

        detail.put("diagnoses", findDiagnosesByRecord(benhAnId));
        detail.put("prescription", findPrescriptionByRecord(benhAnId));
        detail.put("labOrders", findLabOrdersByRecord(benhAnId));
        detail.put("auditLogs", findAuditLogsByRecord(benhAnId));
        return detail;
    }

    public boolean saveMedicalRecord(Long benhAnId, String tienSuBenh, String tienSuDiUng,
                                     Integer mach, BigDecimal nhietDo, String huyetAp,
                                     Integer nhipTho, BigDecimal canNang, BigDecimal chieuCao,
                                     String trieuChung, String ketQuaKham, String huongDieuTri,
                                     String ghiChu, Long taiKhoanId, String clientIp) {
        if (benhAnId == null) {
            return false;
        }
        String sql = "UPDATE benh_an SET tien_su_benh = ?, tien_su_di_ung = ?, "
                + "mach = ?, nhiet_do = ?, huyet_ap = ?, nhip_tho = ?, can_nang = ?, chieu_cao = ?, "
                + "trieu_chung = ?, ket_qua_kham = ?, huong_dieu_tri = ?, ghi_chu = ? "
                + "WHERE benh_an_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tienSuBenh);
                    ps.setString(2, tienSuDiUng);
                    if (mach != null) ps.setInt(3, mach); else ps.setNull(3, Types.SMALLINT);
                    if (nhietDo != null) ps.setBigDecimal(4, nhietDo); else ps.setNull(4, Types.DECIMAL);
                    ps.setString(5, huyetAp);
                    if (nhipTho != null) ps.setInt(6, nhipTho); else ps.setNull(6, Types.SMALLINT);
                    if (canNang != null) ps.setBigDecimal(7, canNang); else ps.setNull(7, Types.DECIMAL);
                    if (chieuCao != null) ps.setBigDecimal(8, chieuCao); else ps.setNull(8, Types.DECIMAL);
                    ps.setString(9, trieuChung);
                    ps.setString(10, ketQuaKham);
                    ps.setString(11, huongDieuTri);
                    ps.setString(12, ghiChu);
                    ps.setLong(13, benhAnId);
                    ps.executeUpdate();
                }

                if (taiKhoanId != null) {
                    insertRecordAudit(conn, benhAnId, taiKhoanId, "CAP_NHAT",
                            "{\"su_kien\":\"Cap nhat sinh hieu va thong tin lam sang\"}", clientIp);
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

    public boolean completeExamination(Long benhAnId, Long taiKhoanId, String clientIp) {
        if (benhAnId == null) {
            return false;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long luotKhamId = null;
                Long lichHenId = null;
                String findSql = "SELECT lk.luot_kham_id, lk.lich_hen_id FROM benh_an ba "
                        + "JOIN luot_kham lk ON ba.luot_kham_id = lk.luot_kham_id "
                        + "WHERE ba.benh_an_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                    ps.setLong(1, benhAnId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        luotKhamId = rs.getLong("luot_kham_id");
                        lichHenId = rs.getLong("lich_hen_id");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE luot_kham SET trang_thai = 'HOAN_THANH', thoi_gian_ket_thuc = NOW() WHERE luot_kham_id = ?")) {
                    ps.setLong(1, luotKhamId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE hang_doi SET trang_thai = 'DA_KHAM' WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE lich_hen SET trang_thai = 'HOAN_THANH' WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                // Auto-publish any draft prescription for this record
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE don_thuoc SET trang_thai = 'DA_PHAT_HANH' WHERE benh_an_id = ? AND trang_thai = 'NHAP'")) {
                    ps.setLong(1, benhAnId);
                    ps.executeUpdate();
                }

                if (taiKhoanId != null) {
                    insertRecordAudit(conn, benhAnId, taiKhoanId, "KHOA",
                            "{\"su_kien\":\"Hoan thanh luot kham va chot benh an\"}", clientIp);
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

    public void logRecordView(Long benhAnId, Long taiKhoanId, String clientIp) {
        if (benhAnId == null || taiKhoanId == null) {
            return;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            insertRecordAudit(conn, benhAnId, taiKhoanId, "XEM",
                    "{\"su_kien\":\"Truy cap xem ho so benh an\"}", clientIp);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertRecordAudit(Connection conn, Long benhAnId, Long taiKhoanId,
                                   String hanhDong, String noiDungJson, String diaChiIp) throws SQLException {
        String sql = "INSERT INTO lich_su_benh_an (benh_an_id, tai_khoan_id, hanh_dong, noi_dung_thay_doi, dia_chi_ip) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            ps.setLong(2, taiKhoanId);
            ps.setString(3, hanhDong);
            ps.setString(4, noiDungJson);
            ps.setString(5, diaChiIp);
            ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> findAuditLogsByRecord(Long benhAnId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT ls.lich_su_benh_an_id, ls.hanh_dong, ls.noi_dung_thay_doi, ls.dia_chi_ip, ls.thoi_gian, "
                + "tk.ten_dang_nhap, COALESCE(bs.ho_ten, bn.ho_ten, tk.ten_dang_nhap) AS nguoi_thuc_hien "
                + "FROM lich_su_benh_an ls "
                + "JOIN tai_khoan tk ON ls.tai_khoan_id = tk.tai_khoan_id "
                + "LEFT JOIN bac_si bs ON tk.tai_khoan_id = bs.tai_khoan_id "
                + "LEFT JOIN benh_nhan bn ON tk.tai_khoan_id = bn.tai_khoan_id "
                + "WHERE ls.benh_an_id = ? "
                + "ORDER BY ls.thoi_gian DESC LIMIT 30";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("lichSuId", rs.getLong("lich_su_benh_an_id"));
                    row.put("hanhDong", rs.getString("hanh_dong"));
                    row.put("noiDungThayDoi", rs.getString("noi_dung_thay_doi"));
                    row.put("diaChiIp", rs.getString("dia_chi_ip"));
                    row.put("thoiGian", rs.getTimestamp("thoi_gian"));
                    row.put("nguoiThucHien", rs.getString("nguoi_thuc_hien"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 5. Diagnoses (chan_doan & chi_tiet_chan_doan)
    // =========================================================================

    public List<Map<String, Object>> findAllDiagnoses() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT chan_doan_id, ma_chan_doan, ten_chan_doan, mo_ta FROM chan_doan ORDER BY ma_chan_doan ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("chanDoanId", rs.getLong("chan_doan_id"));
                row.put("maChanDoan", rs.getString("ma_chan_doan"));
                row.put("tenChanDoan", rs.getString("ten_chan_doan"));
                row.put("moTa", rs.getString("mo_ta"));
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean saveDiagnosisCatalog(Long chanDoanId, String maChanDoan, String tenChanDoan, String moTa) {
        if (tenChanDoan == null || tenChanDoan.isBlank()) {
            return false;
        }
        String sql = (chanDoanId == null)
                ? "INSERT INTO chan_doan (ma_chan_doan, ten_chan_doan, mo_ta) VALUES (?, ?, ?)"
                : "UPDATE chan_doan SET ma_chan_doan = ?, ten_chan_doan = ?, mo_ta = ? WHERE chan_doan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChanDoan != null && !maChanDoan.isBlank() ? maChanDoan.trim().toUpperCase() : null);
            ps.setString(2, tenChanDoan.trim());
            ps.setString(3, moTa);
            if (chanDoanId != null) {
                ps.setLong(4, chanDoanId);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Map<String, Object>> findDiagnosesByRecord(Long benhAnId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT ct.benh_an_id, ct.chan_doan_id, ct.loai_chan_doan, ct.ghi_chu, "
                + "cd.ma_chan_doan, cd.ten_chan_doan "
                + "FROM chi_tiet_chan_doan ct "
                + "JOIN chan_doan cd ON ct.chan_doan_id = cd.chan_doan_id "
                + "WHERE ct.benh_an_id = ? "
                + "ORDER BY FIELD(ct.loai_chan_doan, 'CHINH', 'PHU'), cd.ma_chan_doan ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("benhAnId", rs.getLong("benh_an_id"));
                    row.put("chanDoanId", rs.getLong("chan_doan_id"));
                    row.put("loaiChanDoan", rs.getString("loai_chan_doan"));
                    row.put("ghiChu", rs.getString("ghi_chu"));
                    row.put("maChanDoan", rs.getString("ma_chan_doan"));
                    row.put("tenChanDoan", rs.getString("ten_chan_doan"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addDiagnosisToRecord(Long benhAnId, Long chanDoanId, String loaiChanDoan, String ghiChu) {
        if (benhAnId == null || chanDoanId == null) {
            return false;
        }
        String loai = "PHU".equals(loaiChanDoan) ? "PHU" : "CHINH";
        String sql = "INSERT INTO chi_tiet_chan_doan (benh_an_id, chan_doan_id, loai_chan_doan, ghi_chu) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE loai_chan_doan = VALUES(loai_chan_doan), ghi_chu = VALUES(ghi_chu)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            ps.setLong(2, chanDoanId);
            ps.setString(3, loai);
            ps.setString(4, ghiChu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeDiagnosisFromRecord(Long benhAnId, Long chanDoanId) {
        if (benhAnId == null || chanDoanId == null) {
            return false;
        }
        String sql = "DELETE FROM chi_tiet_chan_doan WHERE benh_an_id = ? AND chan_doan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            ps.setLong(2, chanDoanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // 6. Medicines & Prescriptions (thuoc, don_thuoc, chi_tiet_don_thuoc)
    // =========================================================================

    public List<Map<String, Object>> findAllMedicines(String keyword, boolean activeOnly) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM thuoc WHERE 1=1 ");
        if (activeOnly) {
            sql.append("AND trang_thai = 'HOAT_DONG' ");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (ma_thuoc LIKE ? OR ten_thuoc LIKE ? OR hoat_chat LIKE ?) ");
        }
        sql.append("ORDER BY ten_thuoc ASC");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("thuocId", rs.getLong("thuoc_id"));
                    row.put("maThuoc", rs.getString("ma_thuoc"));
                    row.put("tenThuoc", rs.getString("ten_thuoc"));
                    row.put("hoatChat", rs.getString("hoat_chat"));
                    row.put("hamLuong", rs.getString("ham_luong"));
                    row.put("donViTinh", rs.getString("don_vi_tinh"));
                    row.put("dangBaoChe", rs.getString("dang_bao_che"));
                    row.put("huongDanBaoQuan", rs.getString("huong_dan_bao_quan"));
                    row.put("trangThai", rs.getString("trang_thai"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean saveMedicine(Long thuocId, String maThuoc, String tenThuoc, String hoatChat,
                                String hamLuong, String donViTinh, String dangBaoChe,
                                String huongDanBaoQuan, String trangThai) {
        if (maThuoc == null || maThuoc.isBlank() || tenThuoc == null || tenThuoc.isBlank()) {
            return false;
        }
        String status = "NGUNG".equals(trangThai) ? "NGUNG" : "HOAT_DONG";
        String sql = (thuocId == null)
                ? "INSERT INTO thuoc (ma_thuoc, ten_thuoc, hoat_chat, ham_luong, don_vi_tinh, dang_bao_che, huong_dan_bao_quan, trang_thai) "
                  + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE thuoc SET ma_thuoc = ?, ten_thuoc = ?, hoat_chat = ?, ham_luong = ?, "
                  + "don_vi_tinh = ?, dang_bao_che = ?, huong_dan_bao_quan = ?, trang_thai = ? WHERE thuoc_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maThuoc.trim().toUpperCase());
            ps.setString(2, tenThuoc.trim());
            ps.setString(3, hoatChat);
            ps.setString(4, hamLuong);
            ps.setString(5, donViTinh);
            ps.setString(6, dangBaoChe);
            ps.setString(7, huongDanBaoQuan);
            ps.setString(8, status);
            if (thuocId != null) {
                ps.setLong(9, thuocId);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean toggleMedicineStatus(Long thuocId, String newStatus) {
        if (thuocId == null) {
            return false;
        }
        String status = "NGUNG".equals(newStatus) ? "NGUNG" : "HOAT_DONG";
        String sql = "UPDATE thuoc SET trang_thai = ? WHERE thuoc_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, thuocId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Object> findPrescriptionByRecord(Long benhAnId) {
        String sql = "SELECT dt.*, bs.ho_ten AS ten_bac_si_ke_don "
                + "FROM don_thuoc dt "
                + "JOIN bac_si bs ON dt.bac_si_ke_don_id = bs.bac_si_id "
                + "WHERE dt.benh_an_id = ? "
                + "ORDER BY dt.lan_phat_hanh DESC LIMIT 1";
        Map<String, Object> rx = null;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    rx = new HashMap<>();
                    long donThuocId = rs.getLong("don_thuoc_id");
                    rx.put("donThuocId", donThuocId);
                    rx.put("benhAnId", rs.getLong("benh_an_id"));
                    rx.put("maDonThuoc", rs.getString("ma_don_thuoc"));
                    rx.put("lanPhatHanh", rs.getInt("lan_phat_hanh"));
                    rx.put("trangThai", rs.getString("trang_thai"));
                    rx.put("loiDan", rs.getString("loi_dan"));
                    rx.put("ngayKe", rs.getTimestamp("ngay_ke"));
                    rx.put("tenBacSiKeDon", rs.getString("ten_bac_si_ke_don"));
                    rx.put("items", findPrescriptionItems(donThuocId));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rx;
    }

    private List<Map<String, Object>> findPrescriptionItems(Long donThuocId) {
        List<Map<String, Object>> items = new ArrayList<>();
        String sql = "SELECT * FROM chi_tiet_don_thuoc WHERE don_thuoc_id = ? ORDER BY chi_tiet_don_thuoc_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, donThuocId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("chiTietDonThuocId", rs.getLong("chi_tiet_don_thuoc_id"));
                    item.put("donThuocId", rs.getLong("don_thuoc_id"));
                    item.put("thuocId", rs.getLong("thuoc_id"));
                    item.put("tenThuoc", rs.getString("ten_thuoc_snapshot"));
                    item.put("hamLuong", rs.getString("ham_luong_snapshot"));
                    item.put("soLuong", rs.getBigDecimal("so_luong"));
                    item.put("donViTinh", rs.getString("don_vi_tinh"));
                    item.put("lieuDung", rs.getString("lieu_dung"));
                    item.put("tanSuat", rs.getString("tan_suat"));
                    item.put("duongDung", rs.getString("duong_dung"));
                    item.put("soNgayDung", rs.getObject("so_ngay_dung"));
                    item.put("huongDan", rs.getString("huong_dan"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public boolean addPrescriptionItem(Long benhAnId, Long bacSiId, Long thuocId,
                                       BigDecimal soLuong, String lieuDung, String tanSuat,
                                       String duongDung, Integer soNgayDung, String huongDan) {
        if (benhAnId == null || bacSiId == null || thuocId == null || soLuong == null || lieuDung == null || lieuDung.isBlank()) {
            return false;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lookup medicine snapshot
                String tenThuoc = null;
                String hamLuong = null;
                String donViTinh = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT ten_thuoc, ham_luong, don_vi_tinh FROM thuoc WHERE thuoc_id = ?")) {
                    ps.setLong(1, thuocId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        tenThuoc = rs.getString("ten_thuoc");
                        hamLuong = rs.getString("ham_luong");
                        donViTinh = rs.getString("don_vi_tinh");
                    }
                }

                // Find or create don_thuoc
                Long donThuocId = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT don_thuoc_id FROM don_thuoc WHERE benh_an_id = ? ORDER BY lan_phat_hanh DESC LIMIT 1")) {
                    ps.setLong(1, benhAnId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            donThuocId = rs.getLong("don_thuoc_id");
                        }
                    }
                }

                if (donThuocId == null) {
                    String insDt = "INSERT INTO don_thuoc (benh_an_id, ma_don_thuoc, lan_phat_hanh, trang_thai, bac_si_ke_don_id) "
                            + "VALUES (?, ?, 1, 'NHAP', ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insDt, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, benhAnId);
                        ps.setString(2, generateCode("DT"));
                        ps.setLong(3, bacSiId);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                donThuocId = rs.getLong(1);
                            }
                        }
                    }
                }

                String insItem = "INSERT INTO chi_tiet_don_thuoc "
                        + "(don_thuoc_id, thuoc_id, ten_thuoc_snapshot, ham_luong_snapshot, so_luong, don_vi_tinh, lieu_dung, tan_suat, duong_dung, so_ngay_dung, huong_dan) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insItem)) {
                    ps.setLong(1, donThuocId);
                    ps.setLong(2, thuocId);
                    ps.setString(3, tenThuoc);
                    ps.setString(4, hamLuong);
                    ps.setBigDecimal(5, soLuong);
                    ps.setString(6, donViTinh);
                    ps.setString(7, lieuDung.trim());
                    ps.setString(8, tanSuat);
                    ps.setString(9, duongDung);
                    if (soNgayDung != null) ps.setInt(10, soNgayDung); else ps.setNull(10, Types.SMALLINT);
                    ps.setString(11, huongDan);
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

    public boolean removePrescriptionItem(Long chiTietDonThuocId) {
        if (chiTietDonThuocId == null) {
            return false;
        }
        String sql = "DELETE FROM chi_tiet_don_thuoc WHERE chi_tiet_don_thuoc_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, chiTietDonThuocId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAndPublishPrescription(Long donThuocId, String loiDan, boolean publish) {
        if (donThuocId == null) {
            return false;
        }
        String sql = publish
                ? "UPDATE don_thuoc SET loi_dan = ?, trang_thai = 'DA_PHAT_HANH' WHERE don_thuoc_id = ?"
                : "UPDATE don_thuoc SET loi_dan = ? WHERE don_thuoc_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loiDan);
            ps.setLong(2, donThuocId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // 7. Lab Orders & Results (chi_dinh_xet_nghiem, ket_qua_xet_nghiem)
    // =========================================================================

    public List<Map<String, Object>> findLabOrdersByRecord(Long benhAnId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT cd.*, bs.ho_ten AS ten_bac_si_chi_dinh, "
                + "kq.ket_qua_id, kq.gia_tri, kq.don_vi, kq.khoang_tham_chieu, kq.ket_luan, "
                + "kq.tep_dinh_kem_url, kq.thoi_gian_tra_ket_qua "
                + "FROM chi_dinh_xet_nghiem cd "
                + "JOIN bac_si bs ON cd.bac_si_chi_dinh_id = bs.bac_si_id "
                + "LEFT JOIN ket_qua_xet_nghiem kq ON cd.chi_dinh_id = kq.chi_dinh_id "
                + "WHERE cd.benh_an_id = ? "
                + "ORDER BY cd.thoi_gian_chi_dinh DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("chiDinhId", rs.getLong("chi_dinh_id"));
                    row.put("benhAnId", rs.getLong("benh_an_id"));
                    row.put("maChiDinh", rs.getString("ma_chi_dinh"));
                    row.put("tenXetNghiem", rs.getString("ten_xet_nghiem"));
                    row.put("moTa", rs.getString("mo_ta"));
                    row.put("trangThai", rs.getString("trang_thai"));
                    row.put("thoiGianChiDinh", rs.getTimestamp("thoi_gian_chi_dinh"));
                    row.put("tenBacSiChiDinh", rs.getString("ten_bac_si_chi_dinh"));
                    long kqId = rs.getLong("ket_qua_id");
                    row.put("ketQuaId", rs.wasNull() ? null : kqId);
                    row.put("giaTri", rs.getString("gia_tri"));
                    row.put("donVi", rs.getString("don_vi"));
                    row.put("khoangThamChieu", rs.getString("khoang_tham_chieu"));
                    row.put("ketLuan", rs.getString("ket_luan"));
                    row.put("tepDinhKemUrl", rs.getString("tep_dinh_kem_url"));
                    row.put("thoiGianTraKetQua", rs.getTimestamp("thoi_gian_tra_ket_qua"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createLabOrder(Long benhAnId, Long bacSiId, String tenXetNghiem, String moTa) {
        if (benhAnId == null || bacSiId == null || tenXetNghiem == null || tenXetNghiem.isBlank()) {
            return false;
        }
        String sql = "INSERT INTO chi_dinh_xet_nghiem (benh_an_id, ma_chi_dinh, ten_xet_nghiem, mo_ta, trang_thai, bac_si_chi_dinh_id) "
                + "VALUES (?, ?, ?, ?, 'CHO_THUC_HIEN', ?)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhAnId);
            ps.setString(2, generateCode("XN"));
            ps.setString(3, tenXetNghiem.trim());
            ps.setString(4, moTa);
            ps.setLong(5, bacSiId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cancelLabOrder(Long chiDinhId) {
        if (chiDinhId == null) {
            return false;
        }
        String sql = "UPDATE chi_dinh_xet_nghiem SET trang_thai = 'DA_HUY' WHERE chi_dinh_id = ? AND trang_thai <> 'CO_KET_QUA'";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, chiDinhId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveLabResult(Long chiDinhId, String giaTri, String donVi, String khoangThamChieu,
                                 String ketLuan, String tepDinhKemUrl, Long nguoiNhapId) {
        if (chiDinhId == null || giaTri == null || giaTri.isBlank() || nguoiNhapId == null) {
            return false;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            try {
                String insKq = "INSERT INTO ket_qua_xet_nghiem "
                        + "(chi_dinh_id, gia_tri, don_vi, khoang_tham_chieu, ket_luan, tep_dinh_kem_url, nguoi_nhap_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insKq)) {
                    ps.setLong(1, chiDinhId);
                    ps.setString(2, giaTri.trim());
                    ps.setString(3, donVi);
                    ps.setString(4, khoangThamChieu);
                    ps.setString(5, ketLuan);
                    ps.setString(6, tepDinhKemUrl);
                    ps.setLong(7, nguoiNhapId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE chi_dinh_xet_nghiem SET trang_thai = 'CO_KET_QUA' WHERE chi_dinh_id = ?")) {
                    ps.setLong(1, chiDinhId);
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
    // 8. Patient Medical Records & Doctor History Search
    // =========================================================================

    public List<Map<String, Object>> findMedicalRecordsByPatient(Long benhNhanId) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (benhNhanId == null) {
            return list;
        }
        String sql = "SELECT ba.benh_an_id, ba.ma_benh_an, ba.ngay_tao, ba.trieu_chung, ba.ket_qua_kham, ba.huong_dieu_tri, "
                + "lk.trang_thai AS trang_thai_luot_kham, lk.thoi_gian_bat_dau, lk.thoi_gian_ket_thuc, "
                + "lh.ma_lich_hen, lh.ly_do_kham, "
                + "bs.ho_ten AS ten_bac_si, bs.hoc_vi, "
                + "(SELECT GROUP_CONCAT(CONCAT(cd.ma_chan_doan, ' - ', cd.ten_chan_doan) SEPARATOR '; ') "
                + " FROM chi_tiet_chan_doan ct JOIN chan_doan cd ON ct.chan_doan_id = cd.chan_doan_id "
                + " WHERE ct.benh_an_id = ba.benh_an_id) AS danh_sach_chan_doan, "
                + "(SELECT COUNT(*) FROM chi_tiet_don_thuoc ctdt JOIN don_thuoc dt ON ctdt.don_thuoc_id = dt.don_thuoc_id "
                + " WHERE dt.benh_an_id = ba.benh_an_id) AS so_thuoc, "
                + "(SELECT COUNT(*) FROM chi_dinh_xet_nghiem cdxn WHERE cdxn.benh_an_id = ba.benh_an_id "
                + " AND cdxn.trang_thai <> 'DA_HUY') AS so_xet_nghiem "
                + "FROM benh_an ba "
                + "JOIN luot_kham lk ON ba.luot_kham_id = lk.luot_kham_id "
                + "JOIN lich_hen lh ON lk.lich_hen_id = lh.lich_hen_id "
                + "JOIN bac_si bs ON lk.bac_si_id = bs.bac_si_id "
                + "WHERE lk.benh_nhan_id = ? "
                + "ORDER BY ba.ngay_tao DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, benhNhanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("benhAnId", rs.getLong("benh_an_id"));
                    row.put("maBenhAn", rs.getString("ma_benh_an"));
                    row.put("ngayTao", rs.getTimestamp("ngay_tao"));
                    row.put("trieuChung", rs.getString("trieu_chung"));
                    row.put("ketQuaKham", rs.getString("ket_qua_kham"));
                    row.put("huongDieuTri", rs.getString("huong_dieu_tri"));
                    row.put("trangThaiLuotKham", rs.getString("trang_thai_luot_kham"));
                    row.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    row.put("thoiGianKetThuc", rs.getTimestamp("thoi_gian_ket_thuc"));
                    row.put("maLichHen", rs.getString("ma_lich_hen"));
                    row.put("lyDoKham", rs.getString("ly_do_kham"));
                    row.put("tenBacSi", rs.getString("ten_bac_si"));
                    row.put("hocVi", rs.getString("hoc_vi"));
                    row.put("danhSachChanDoan", rs.getString("danh_sach_chan_doan"));
                    row.put("soThuoc", rs.getInt("so_thuoc"));
                    row.put("soXetNghiem", rs.getInt("so_xet_nghiem"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> searchMedicalRecords(String keyword) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT ba.benh_an_id, ba.ma_benh_an, ba.ngay_tao, ba.trieu_chung, "
                + "lk.trang_thai AS trang_thai_luot_kham, lk.thoi_gian_bat_dau, "
                + "bn.benh_nhan_id, bn.ma_benh_nhan, bn.ho_ten AS ten_benh_nhan, "
                + "bs.ho_ten AS ten_bac_si, bs.hoc_vi, "
                + "(SELECT GROUP_CONCAT(CONCAT(cd.ma_chan_doan, ' - ', cd.ten_chan_doan) SEPARATOR '; ') "
                + " FROM chi_tiet_chan_doan ct JOIN chan_doan cd ON ct.chan_doan_id = cd.chan_doan_id "
                + " WHERE ct.benh_an_id = ba.benh_an_id) AS danh_sach_chan_doan "
                + "FROM benh_an ba "
                + "JOIN luot_kham lk ON ba.luot_kham_id = lk.luot_kham_id "
                + "JOIN benh_nhan bn ON lk.benh_nhan_id = bn.benh_nhan_id "
                + "JOIN bac_si bs ON lk.bac_si_id = bs.bac_si_id "
                + "WHERE 1=1 ");
        boolean hasKw = keyword != null && !keyword.isBlank();
        if (hasKw) {
            sql.append("AND (ba.ma_benh_an LIKE ? OR bn.ma_benh_nhan LIKE ? OR bn.ho_ten LIKE ? OR ba.trieu_chung LIKE ?) ");
        }
        sql.append("ORDER BY ba.ngay_tao DESC LIMIT 50");

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKw) {
                String p = "%" + keyword.trim() + "%";
                ps.setString(1, p);
                ps.setString(2, p);
                ps.setString(3, p);
                ps.setString(4, p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("benhAnId", rs.getLong("benh_an_id"));
                    row.put("maBenhAn", rs.getString("ma_benh_an"));
                    row.put("ngayTao", rs.getTimestamp("ngay_tao"));
                    row.put("trieuChung", rs.getString("trieu_chung"));
                    row.put("trangThaiLuotKham", rs.getString("trang_thai_luot_kham"));
                    row.put("thoiGianBatDau", rs.getTimestamp("thoi_gian_bat_dau"));
                    row.put("benhNhanId", rs.getLong("benh_nhan_id"));
                    row.put("maBenhNhan", rs.getString("ma_benh_nhan"));
                    row.put("tenBenhNhan", rs.getString("ten_benh_nhan"));
                    row.put("tenBacSi", rs.getString("ten_bac_si"));
                    row.put("hocVi", rs.getString("hoc_vi"));
                    row.put("danhSachChanDoan", rs.getString("danh_sach_chan_doan"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================================
    // 9. Admin Analytics: Cancellation Rate & Doctor Workload
    // =========================================================================

    public Map<String, Object> getAppointmentAnalytics(LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> stats = new HashMap<>();
        int total = 0;
        int completed = 0;
        int cancelled = 0;
        int noShow = 0;

        String sql = "SELECT trang_thai, COUNT(*) AS cnt FROM lich_hen "
                + "WHERE DATE(ngay_dat) BETWEEN ? AND ? GROUP BY trang_thai";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("trang_thai");
                    int cnt = rs.getInt("cnt");
                    total += cnt;
                    if ("HOAN_THANH".equals(st)) completed += cnt;
                    else if ("DA_HUY".equals(st) || "TU_CHOI".equals(st)) cancelled += cnt;
                    else if ("KHONG_DEN".equals(st)) noShow += cnt;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        double cancelRate = total > 0 ? Math.round((cancelled * 1000.0) / total) / 10.0 : 0.0;
        double noShowRate = total > 0 ? Math.round((noShow * 1000.0) / total) / 10.0 : 0.0;
        stats.put("totalAppointments", total);
        stats.put("completedAppointments", completed);
        stats.put("cancelledAppointments", cancelled);
        stats.put("noShowAppointments", noShow);
        stats.put("cancellationRate", cancelRate);
        stats.put("noShowRate", noShowRate);

        List<Map<String, Object>> byDoctor = new ArrayList<>();
        String docSql = "SELECT bs.ho_ten, bs.hoc_vi, COUNT(lh.lich_hen_id) AS tong_lich, "
                + "SUM(CASE WHEN lh.trang_thai = 'HOAN_THANH' THEN 1 ELSE 0 END) AS hoan_thanh, "
                + "SUM(CASE WHEN lh.trang_thai IN ('DA_HUY','TU_CHOI') THEN 1 ELSE 0 END) AS da_huy "
                + "FROM bac_si bs "
                + "LEFT JOIN lich_hen lh ON bs.bac_si_id = lh.bac_si_id AND DATE(lh.ngay_dat) BETWEEN ? AND ? "
                + "GROUP BY bs.bac_si_id, bs.ho_ten, bs.hoc_vi "
                + "ORDER BY tong_lich DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(docSql)) {
            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("tenBacSi", rs.getString("ho_ten"));
                    row.put("hocVi", rs.getString("hoc_vi"));
                    row.put("tongLich", rs.getInt("tong_lich"));
                    row.put("hoanThanh", rs.getInt("hoan_thanh"));
                    row.put("daHuy", rs.getInt("da_huy"));
                    byDoctor.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        stats.put("byDoctor", byDoctor);
        return stats;
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private String generateCode(String prefix) {
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return prefix + "-" + Year.now().getValue() + "-" + rand;
    }
}
