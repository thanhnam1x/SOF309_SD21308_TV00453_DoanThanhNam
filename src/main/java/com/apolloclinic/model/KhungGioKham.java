package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code khung_gio_kham}.
 * Khóa chính: khung_gio_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class KhungGioKham {

    /** khung_gio_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long khungGioId;

    /** lich_lam_viec_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichLamViecId;

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiId;

    /** thoi_gian_bat_dau — DATETIME, NOT NULL */
    private LocalDateTime thoiGianBatDau;

    /** thoi_gian_ket_thuc — DATETIME, NOT NULL */
    private LocalDateTime thoiGianKetThuc;

    /** suc_chua — SMALLINT UNSIGNED, NOT NULL */
    private Integer sucChua;

    /** trang_thai — ENUM('MO','KHOA','DA_DAY','HUY'), NOT NULL. Giá trị hợp lệ: MO, KHOA, DA_DAY, HUY */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public KhungGioKham() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public KhungGioKham(Long lichLamViecId, Long bacSiId, LocalDateTime thoiGianBatDau, LocalDateTime thoiGianKetThuc) {
        this.lichLamViecId = lichLamViecId;
        this.bacSiId = bacSiId;
        this.thoiGianBatDau = thoiGianBatDau;
        this.thoiGianKetThuc = thoiGianKetThuc;
    }

    public Long getKhungGioId() {
        return khungGioId;
    }

    public void setKhungGioId(Long khungGioId) {
        this.khungGioId = khungGioId;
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

    public LocalDateTime getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
    }

    public LocalDateTime getThoiGianKetThuc() {
        return thoiGianKetThuc;
    }

    public void setThoiGianKetThuc(LocalDateTime thoiGianKetThuc) {
        this.thoiGianKetThuc = thoiGianKetThuc;
    }

    public Integer getSucChua() {
        return sucChua;
    }

    public void setSucChua(Integer sucChua) {
        this.sucChua = sucChua;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
