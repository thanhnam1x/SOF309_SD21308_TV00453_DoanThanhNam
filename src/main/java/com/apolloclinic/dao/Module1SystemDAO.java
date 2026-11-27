package com.apolloclinic.dao;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.model.CauHinhHeThong;
import com.apolloclinic.model.DanToc;
import com.apolloclinic.model.NhatKyHeThong;
import com.apolloclinic.model.Quyen;
import com.apolloclinic.model.ThongBao;
import com.apolloclinic.model.TinhThanh;
import com.apolloclinic.model.VaiTro;
import com.apolloclinic.model.XaPhuong;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO tổng hợp cho các bảng danh mục và hệ thống thuộc Module 1:
 * {@code dan_toc}, {@code tinh_thanh}, {@code xa_phuong}, {@code vai_tro},
 * {@code quyen}, {@code vai_tro_quyen}, {@code phien_dang_nhap},
 * {@code dat_lai_mat_khau}, {@code thong_bao}, {@code nhat_ky_he_thong},
 * {@code cau_hinh_he_thong}.
 */
public class Module1SystemDAO {

    // ==================== DAN TOC ====================

    public List<DanToc> findAllDanToc() {
        List<DanToc> list = new ArrayList<>();
        String sql = "SELECT dan_toc_id, ma_dan_toc, ten_dan_toc FROM dan_toc ORDER BY dan_toc_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DanToc dt = new DanToc();
                dt.setDanTocId(rs.getInt("dan_toc_id"));
                dt.setMaDanToc(rs.getString("ma_dan_toc"));
                dt.setTenDanToc(rs.getString("ten_dan_toc"));
                list.add(dt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertDanToc(String ma, String ten) {
        if (ten == null || ten.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO dan_toc (ma_dan_toc, ten_dan_toc) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (ma != null && !ma.trim().isEmpty()) {
                ps.setString(1, ma.trim());
            } else {
                ps.setNull(1, Types.VARCHAR);
            }
            ps.setString(2, ten.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== TINH THANH & XA PHUONG ====================

    public List<TinhThanh> findAllTinhThanh() {
        List<TinhThanh> list = new ArrayList<>();
        String sql = "SELECT tinh_thanh_id, ma_dinh_danh, ten_tinh_thanh, trang_thai "
                + "FROM tinh_thanh ORDER BY tinh_thanh_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TinhThanh tt = new TinhThanh();
                tt.setTinhThanhId(rs.getLong("tinh_thanh_id"));
                tt.setMaDinhDanh(rs.getString("ma_dinh_danh"));
                tt.setTenTinhThanh(rs.getString("ten_tinh_thanh"));
                tt.setTrangThai(rs.getString("trang_thai"));
                list.add(tt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<XaPhuong> findAllXaPhuong() {
        List<XaPhuong> list = new ArrayList<>();
        String sql = "SELECT xa_phuong_id, tinh_thanh_id, ma_dinh_danh, ten_xa_phuong "
                + "FROM xa_phuong ORDER BY xa_phuong_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapXaPhuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<XaPhuong> findXaPhuongByTinhThanh(Long tinhThanhId) {
        List<XaPhuong> list = new ArrayList<>();
        if (tinhThanhId == null) {
            return list;
        }
        String sql = "SELECT xa_phuong_id, tinh_thanh_id, ma_dinh_danh, ten_xa_phuong "
                + "FROM xa_phuong WHERE tinh_thanh_id = ? ORDER BY xa_phuong_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tinhThanhId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapXaPhuong(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertTinhThanh(String ma, String ten) {
        if (ten == null || ten.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO tinh_thanh (ma_dinh_danh, ten_tinh_thanh, trang_thai) VALUES (?, ?, 'HOAT_DONG')";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (ma != null && !ma.trim().isEmpty()) {
                ps.setString(1, ma.trim());
            } else {
                ps.setNull(1, Types.VARCHAR);
            }
            ps.setString(2, ten.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertXaPhuong(Long tinhThanhId, String ma, String ten) {
        if (tinhThanhId == null || ten == null || ten.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO xa_phuong (tinh_thanh_id, ma_dinh_danh, ten_xa_phuong) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tinhThanhId);
            if (ma != null && !ma.trim().isEmpty()) {
                ps.setString(2, ma.trim());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, ten.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private XaPhuong mapXaPhuong(ResultSet rs) throws SQLException {
        XaPhuong xp = new XaPhuong();
        xp.setXaPhuongId(rs.getLong("xa_phuong_id"));
        xp.setTinhThanhId(rs.getLong("tinh_thanh_id"));
        xp.setMaDinhDanh(rs.getString("ma_dinh_danh"));
        xp.setTenXaPhuong(rs.getString("ten_xa_phuong"));
        return xp;
    }

    // ==================== VAI TRO & QUYEN ====================

    public List<VaiTro> findAllVaiTro() {
        List<VaiTro> list = new ArrayList<>();
        String sql = "SELECT vai_tro_id, ma_vai_tro, ten_vai_tro, mo_ta, trang_thai, ngay_tao "
                + "FROM vai_tro ORDER BY vai_tro_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                VaiTro vt = new VaiTro();
                vt.setVaiTroId(rs.getLong("vai_tro_id"));
                vt.setMaVaiTro(rs.getString("ma_vai_tro"));
                vt.setTenVaiTro(rs.getString("ten_vai_tro"));
                vt.setMoTa(rs.getString("mo_ta"));
                vt.setTrangThai(rs.getString("trang_thai"));
                Timestamp ngayTao = rs.getTimestamp("ngay_tao");
                if (ngayTao != null) {
                    vt.setNgayTao(ngayTao.toLocalDateTime());
                }
                list.add(vt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Quyen> findAllQuyen() {
        List<Quyen> list = new ArrayList<>();
        String sql = "SELECT quyen_id, ma_quyen, ten_quyen, mo_ta FROM quyen ORDER BY quyen_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Quyen q = new Quyen();
                q.setQuyenId(rs.getLong("quyen_id"));
                q.setMaQuyen(rs.getString("ma_quyen"));
                q.setTenQuyen(rs.getString("ten_quyen"));
                q.setMoTa(rs.getString("mo_ta"));
                list.add(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Set<Long> findQuyenIdsByVaiTro(Long vaiTroId) {
        Set<Long> ids = new LinkedHashSet<>();
        if (vaiTroId == null) {
            return ids;
        }
        String sql = "SELECT quyen_id FROM vai_tro_quyen WHERE vai_tro_id = ? ORDER BY quyen_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vaiTroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("quyen_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public boolean updateVaiTroQuyen(Long vaiTroId, Long quyenId, boolean grant) {
        if (vaiTroId == null || quyenId == null) {
            return false;
        }
        String sql = grant
                ? "INSERT IGNORE INTO vai_tro_quyen (vai_tro_id, quyen_id) VALUES (?, ?)"
                : "DELETE FROM vai_tro_quyen WHERE vai_tro_id = ? AND quyen_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vaiTroId);
            ps.setLong(2, quyenId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== PHIEN DANG NHAP ====================

    public boolean insertPhienDangNhap(Long taiKhoanId, String maPhienHash, String ip, String userAgent) {
        if (taiKhoanId == null || maPhienHash == null || maPhienHash.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO phien_dang_nhap (tai_khoan_id, token_hash, thiet_bi, dia_chi_ip, het_han_luc) "
                + "VALUES (?, ?, ?, ?, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 7 DAY))";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            ps.setString(2, maPhienHash.trim());
            ps.setString(3, userAgent);
            ps.setString(4, ip);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean revokePhienDangNhap(String maPhienHash) {
        if (maPhienHash == null || maPhienHash.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE phien_dang_nhap SET ngay_dang_xuat = CURRENT_TIMESTAMP "
                + "WHERE token_hash = ? AND ngay_dang_xuat IS NULL";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhienHash.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int revokeAllPhienDangNhapByTaiKhoan(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return 0;
        }
        String sql = "UPDATE phien_dang_nhap SET ngay_dang_xuat = CURRENT_TIMESTAMP "
                + "WHERE tai_khoan_id = ? AND ngay_dang_xuat IS NULL";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean isPhienDangNhapActive(String tokenHash) {
        if (tokenHash == null || tokenHash.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM phien_dang_nhap "
                + "WHERE token_hash = ? AND ngay_dang_xuat IS NULL AND het_han_luc > CURRENT_TIMESTAMP LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Long findTaiKhoanIdByActiveToken(String tokenHash) {
        if (tokenHash == null || tokenHash.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT tai_khoan_id FROM phien_dang_nhap "
                + "WHERE token_hash = ? AND ngay_dang_xuat IS NULL AND het_han_luc > CURRENT_TIMESTAMP "
                + "ORDER BY phien_id DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("tai_khoan_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ==================== DAT LAI MAT KHAU ====================

    public boolean createDatLaiMatKhau(Long taiKhoanId, String tokenHash, String loai) {
        if (taiKhoanId == null || tokenHash == null || tokenHash.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO dat_lai_mat_khau (tai_khoan_id, token_hash, het_han_luc) "
                + "VALUES (?, ?, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 15 MINUTE))";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            ps.setString(2, tokenHash.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Long findValidResetTaiKhoanId(String tokenHash) {
        if (tokenHash == null || tokenHash.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT tai_khoan_id FROM dat_lai_mat_khau "
                + "WHERE token_hash = ? AND da_su_dung_luc IS NULL AND het_han_luc > CURRENT_TIMESTAMP "
                + "ORDER BY dat_lai_id DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("tai_khoan_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean markResetTokenUsed(String tokenHash) {
        if (tokenHash == null || tokenHash.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE dat_lai_mat_khau SET da_su_dung_luc = CURRENT_TIMESTAMP WHERE token_hash = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== THONG BAO ====================

    public List<ThongBao> findThongBaoByTaiKhoan(Long taiKhoanId) {
        List<ThongBao> list = new ArrayList<>();
        if (taiKhoanId == null) {
            return list;
        }
        String sql = "SELECT thong_bao_id, tai_khoan_id, tieu_de, noi_dung, loai_thong_bao, "
                + "kenh, lien_ket, da_doc, thoi_gian_doc, ngay_tao "
                + "FROM thong_bao WHERE tai_khoan_id = ? ORDER BY ngay_tao DESC, thong_bao_id DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThongBao tb = new ThongBao();
                    tb.setThongBaoId(rs.getLong("thong_bao_id"));
                    tb.setTaiKhoanId(rs.getLong("tai_khoan_id"));
                    tb.setTieuDe(rs.getString("tieu_de"));
                    tb.setNoiDung(rs.getString("noi_dung"));
                    tb.setLoaiThongBao(rs.getString("loai_thong_bao"));
                    tb.setKenh(rs.getString("kenh"));
                    tb.setLienKet(rs.getString("lien_ket"));
                    tb.setDaDoc(rs.getBoolean("da_doc"));
                    Timestamp thoiGianDoc = rs.getTimestamp("thoi_gian_doc");
                    if (thoiGianDoc != null) {
                        tb.setThoiGianDoc(thoiGianDoc.toLocalDateTime());
                    }
                    Timestamp ngayTao = rs.getTimestamp("ngay_tao");
                    if (ngayTao != null) {
                        tb.setNgayTao(ngayTao.toLocalDateTime());
                    }
                    list.add(tb);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countUnreadThongBao(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM thong_bao WHERE tai_khoan_id = ? AND da_doc = FALSE";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean insertThongBao(Long taiKhoanId, String tieuDe, String noiDung, String loaiThongBao) {
        if (taiKhoanId == null || tieuDe == null || noiDung == null) {
            return false;
        }
        String loai = (loaiThongBao != null && !loaiThongBao.trim().isEmpty())
                ? loaiThongBao.trim() : "HE_THONG";
        String sql = "INSERT INTO thong_bao (tai_khoan_id, tieu_de, noi_dung, loai_thong_bao, kenh, da_doc) "
                + "VALUES (?, ?, ?, ?, 'TRONG_UNG_DUNG', FALSE)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            ps.setString(2, tieuDe.trim());
            ps.setString(3, noiDung);
            ps.setString(4, loai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean markThongBaoRead(Long thongBaoId, Long taiKhoanId) {
        if (thongBaoId == null || taiKhoanId == null) {
            return false;
        }
        String sql = "UPDATE thong_bao SET da_doc = TRUE, thoi_gian_doc = CURRENT_TIMESTAMP "
                + "WHERE thong_bao_id = ? AND tai_khoan_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, thongBaoId);
            ps.setLong(2, taiKhoanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int markAllThongBaoRead(Long taiKhoanId) {
        if (taiKhoanId == null) {
            return 0;
        }
        String sql = "UPDATE thong_bao SET da_doc = TRUE, thoi_gian_doc = CURRENT_TIMESTAMP "
                + "WHERE tai_khoan_id = ? AND da_doc = FALSE";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, taiKhoanId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ==================== NHAT KY HE THONG ====================

    public boolean insertNhatKy(Long taiKhoanId, String hanhDong, String doiTuong, Long doiTuongId, String chiTiet, String ip) {
        if (hanhDong == null || hanhDong.trim().isEmpty() || doiTuong == null || doiTuong.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO nhat_ky_he_thong (tai_khoan_id, hanh_dong, doi_tuong, doi_tuong_id, mo_ta, dia_chi_ip) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (taiKhoanId != null) {
                ps.setLong(1, taiKhoanId);
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setString(2, hanhDong.trim());
            ps.setString(3, doiTuong.trim());
            ps.setString(4, doiTuongId != null ? String.valueOf(doiTuongId) : null);
            ps.setString(5, chiTiet);
            ps.setString(6, ip);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<NhatKyHeThong> findRecentNhatKy(int limit) {
        List<NhatKyHeThong> list = new ArrayList<>();
        int safeLimit = limit > 0 ? limit : 50;
        String sql = "SELECT nhat_ky_id, tai_khoan_id, hanh_dong, doi_tuong, doi_tuong_id, "
                + "mo_ta, du_lieu_cu, du_lieu_moi, dia_chi_ip, thoi_gian "
                + "FROM nhat_ky_he_thong ORDER BY thoi_gian DESC, nhat_ky_id DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NhatKyHeThong nk = new NhatKyHeThong();
                    nk.setNhatKyId(rs.getLong("nhat_ky_id"));
                    long tkId = rs.getLong("tai_khoan_id");
                    if (!rs.wasNull()) {
                        nk.setTaiKhoanId(tkId);
                    }
                    nk.setHanhDong(rs.getString("hanh_dong"));
                    nk.setDoiTuong(rs.getString("doi_tuong"));
                    nk.setDoiTuongId(rs.getString("doi_tuong_id"));
                    nk.setMoTa(rs.getString("mo_ta"));
                    nk.setDuLieuCu(rs.getString("du_lieu_cu"));
                    nk.setDuLieuMoi(rs.getString("du_lieu_moi"));
                    nk.setDiaChiIp(rs.getString("dia_chi_ip"));
                    Timestamp thoiGian = rs.getTimestamp("thoi_gian");
                    if (thoiGian != null) {
                        nk.setThoiGian(thoiGian.toLocalDateTime());
                    }
                    list.add(nk);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== CAU HINH HE THONG ====================

    public List<CauHinhHeThong> findAllCauHinh() {
        List<CauHinhHeThong> list = new ArrayList<>();
        String sql = "SELECT cau_hinh_id, ma_cau_hinh, gia_tri, mo_ta, cong_khai, ngay_cap_nhat, nguoi_cap_nhat_id "
                + "FROM cau_hinh_he_thong ORDER BY cau_hinh_id ASC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CauHinhHeThong ch = new CauHinhHeThong();
                ch.setCauHinhId(rs.getLong("cau_hinh_id"));
                ch.setMaCauHinh(rs.getString("ma_cau_hinh"));
                ch.setGiaTri(rs.getString("gia_tri"));
                ch.setMoTa(rs.getString("mo_ta"));
                ch.setCongKhai(rs.getBoolean("cong_khai"));
                Timestamp ngayCapNhat = rs.getTimestamp("ngay_cap_nhat");
                if (ngayCapNhat != null) {
                    ch.setNgayCapNhat(ngayCapNhat.toLocalDateTime());
                }
                long nguoiCapNhatId = rs.getLong("nguoi_cap_nhat_id");
                if (!rs.wasNull()) {
                    ch.setNguoiCapNhatId(nguoiCapNhatId);
                }
                list.add(ch);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateCauHinh(String maCauHinh, String giaTri) {
        if (maCauHinh == null || maCauHinh.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE cau_hinh_he_thong SET gia_tri = ? WHERE ma_cau_hinh = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, giaTri);
            ps.setString(2, maCauHinh.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
