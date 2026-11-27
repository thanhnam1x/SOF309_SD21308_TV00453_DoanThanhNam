package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code lich_hen}.
 * Khóa chính: lich_hen_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class LichHen {

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long lichHenId;

    /** ma_lich_hen — VARCHAR(30), NOT NULL */
    private String maLichHen;

    /** benh_nhan_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhNhanId;

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiId;

    /** khung_gio_id — BIGINT UNSIGNED, NOT NULL */
    private Long khungGioId;

    /** ngay_dat — DATETIME, NOT NULL */
    private LocalDateTime ngayDat;

    /** ly_do_kham — VARCHAR(1000) */
    private String lyDoKham;

    /** trieu_chung_ban_dau — TEXT */
    private String trieuChungBanDau;

    /** trang_thai — ENUM('CHO_XAC_NHAN','DA_XAC_NHAN','DA_TIEP_NHAN','DANG_KHAM','HOAN_THANH','DA_HUY','TU_CHOI','KHONG_DEN'), NOT NULL. Giá trị hợp lệ: CHO_XAC_NHAN, DA_XAC_NHAN, DA_TIEP_NHAN, DANG_KHAM, HOAN_THANH, DA_HUY, TU_CHOI, KHONG_DEN */
    private String trangThai;

    /** kenh_dat — ENUM('WEB','QUAY','DIEN_THOAI'), NOT NULL. Giá trị hợp lệ: WEB, QUAY, DIEN_THOAI */
    private String kenhDat;

    /** nguoi_xu_ly_id — BIGINT UNSIGNED */
    private Long nguoiXuLyId;

    /** ghi_chu — VARCHAR(500) */
    private String ghiChu;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    public LichHen() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public LichHen(String maLichHen, Long benhNhanId, Long bacSiId, Long khungGioId) {
        this.maLichHen = maLichHen;
        this.benhNhanId = benhNhanId;
        this.bacSiId = bacSiId;
        this.khungGioId = khungGioId;
    }

    public Long getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Long lichHenId) {
        this.lichHenId = lichHenId;
    }

    public String getMaLichHen() {
        return maLichHen;
    }

    public void setMaLichHen(String maLichHen) {
        this.maLichHen = maLichHen;
    }

    public Long getBenhNhanId() {
        return benhNhanId;
    }

    public void setBenhNhanId(Long benhNhanId) {
        this.benhNhanId = benhNhanId;
    }

    public Long getBacSiId() {
        return bacSiId;
    }

    public void setBacSiId(Long bacSiId) {
        this.bacSiId = bacSiId;
    }

    public Long getKhungGioId() {
        return khungGioId;
    }

    public void setKhungGioId(Long khungGioId) {
        this.khungGioId = khungGioId;
    }

    public LocalDateTime getNgayDat() {
        return ngayDat;
    }

    public void setNgayDat(LocalDateTime ngayDat) {
        this.ngayDat = ngayDat;
    }

    public String getLyDoKham() {
        return lyDoKham;
    }

    public void setLyDoKham(String lyDoKham) {
        this.lyDoKham = lyDoKham;
    }

    public String getTrieuChungBanDau() {
        return trieuChungBanDau;
    }

    public void setTrieuChungBanDau(String trieuChungBanDau) {
        this.trieuChungBanDau = trieuChungBanDau;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getKenhDat() {
        return kenhDat;
    }

    public void setKenhDat(String kenhDat) {
        this.kenhDat = kenhDat;
    }

    public Long getNguoiXuLyId() {
        return nguoiXuLyId;
    }

    public void setNguoiXuLyId(Long nguoiXuLyId) {
        this.nguoiXuLyId = nguoiXuLyId;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
