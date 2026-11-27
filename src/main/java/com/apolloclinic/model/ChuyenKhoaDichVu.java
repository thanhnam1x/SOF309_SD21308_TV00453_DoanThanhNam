package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code chuyen_khoa_dich_vu}.
 * Khóa chính phức hợp: chuyen_khoa_id + dich_vu_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChuyenKhoaDichVu {

    /** chuyen_khoa_id — BIGINT UNSIGNED, NOT NULL */
    private Long chuyenKhoaId;

    /** dich_vu_id — BIGINT UNSIGNED, NOT NULL */
    private Long dichVuId;

    public ChuyenKhoaDichVu() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChuyenKhoaDichVu(Long chuyenKhoaId, Long dichVuId) {
        this.chuyenKhoaId = chuyenKhoaId;
        this.dichVuId = dichVuId;
    }

    public Long getChuyenKhoaId() {
        return chuyenKhoaId;
    }

    public void setChuyenKhoaId(Long chuyenKhoaId) {
        this.chuyenKhoaId = chuyenKhoaId;
    }

    public Long getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(Long dichVuId) {
        this.dichVuId = dichVuId;
    }
}
