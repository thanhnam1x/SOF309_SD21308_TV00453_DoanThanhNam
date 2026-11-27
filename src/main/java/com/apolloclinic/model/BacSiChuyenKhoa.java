package com.apolloclinic.model;

import java.time.LocalDate;

/**
 * Model ánh xạ bảng {@code bac_si_chuyen_khoa}.
 * Khóa chính phức hợp: bac_si_id + chuyen_khoa_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class BacSiChuyenKhoa {

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiId;

    /** chuyen_khoa_id — BIGINT UNSIGNED, NOT NULL */
    private Long chuyenKhoaId;

    /** la_chuyen_khoa_chinh — BOOLEAN, NOT NULL */
    private Boolean laChuyenKhoaChinh;

    /** ngay_bat_dau — DATE */
    private LocalDate ngayBatDau;

    public BacSiChuyenKhoa() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public BacSiChuyenKhoa(Long bacSiId, Long chuyenKhoaId) {
        this.bacSiId = bacSiId;
        this.chuyenKhoaId = chuyenKhoaId;
    }

    public Long getBacSiId() {
        return bacSiId;
    }

    public void setBacSiId(Long bacSiId) {
        this.bacSiId = bacSiId;
    }

    public Long getChuyenKhoaId() {
        return chuyenKhoaId;
    }

    public void setChuyenKhoaId(Long chuyenKhoaId) {
        this.chuyenKhoaId = chuyenKhoaId;
    }

    public Boolean getLaChuyenKhoaChinh() {
        return laChuyenKhoaChinh;
    }

    public void setLaChuyenKhoaChinh(Boolean laChuyenKhoaChinh) {
        this.laChuyenKhoaChinh = laChuyenKhoaChinh;
    }

    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }
}
