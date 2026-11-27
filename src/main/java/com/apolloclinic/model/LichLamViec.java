package com.apolloclinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Model ánh xạ bảng {@code lich_lam_viec}.
 * Khóa chính: lich_lam_viec_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class LichLamViec {

    /** lich_lam_viec_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long lichLamViecId;

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiId;

    /** ngay_lam — DATE, NOT NULL */
    private LocalDate ngayLam;

    /** gio_bat_dau — TIME, NOT NULL */
    private LocalTime gioBatDau;

    /** gio_ket_thuc — TIME, NOT NULL */
    private LocalTime gioKetThuc;

    /** trang_thai — ENUM('CHO_DUYET','DA_DUYET','TU_CHOI','HUY'), NOT NULL. Giá trị hợp lệ: CHO_DUYET, DA_DUYET, TU_CHOI, HUY */
    private String trangThai;

    /** ghi_chu — VARCHAR(255) */
    private String ghiChu;

    /** nguoi_tao_id — BIGINT UNSIGNED */
    private Long nguoiTaoId;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public LichLamViec() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public LichLamViec(Long bacSiId, LocalDate ngayLam, LocalTime gioBatDau, LocalTime gioKetThuc) {
        this.bacSiId = bacSiId;
        this.ngayLam = ngayLam;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
    }

    public Long getLichLamViecId() {
        return lichLamViecId;
    }

    public void setLichLamViecId(Long lichLamViecId) {
        this.lichLamViecId = lichLamViecId;
    }

    public Long getBacSiId() {
        return bacSiId;
    }

    public void setBacSiId(Long bacSiId) {
        this.bacSiId = bacSiId;
    }

    public LocalDate getNgayLam() {
        return ngayLam;
    }

    public void setNgayLam(LocalDate ngayLam) {
        this.ngayLam = ngayLam;
    }

    public LocalTime getGioBatDau() {
        return gioBatDau;
    }

    public void setGioBatDau(LocalTime gioBatDau) {
        this.gioBatDau = gioBatDau;
    }

    public LocalTime getGioKetThuc() {
        return gioKetThuc;
    }

    public void setGioKetThuc(LocalTime gioKetThuc) {
        this.gioKetThuc = gioKetThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public Long getNguoiTaoId() {
        return nguoiTaoId;
    }

    public void setNguoiTaoId(Long nguoiTaoId) {
        this.nguoiTaoId = nguoiTaoId;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
