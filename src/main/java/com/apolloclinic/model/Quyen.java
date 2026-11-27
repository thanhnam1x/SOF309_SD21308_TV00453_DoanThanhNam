package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code quyen}.
 * Khóa chính: quyen_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class Quyen {

    /** quyen_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long quyenId;

    /** ma_quyen — VARCHAR(80), NOT NULL */
    private String maQuyen;

    /** ten_quyen — VARCHAR(120), NOT NULL */
    private String tenQuyen;

    /** mo_ta — VARCHAR(255) */
    private String moTa;

    public Quyen() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public Quyen(String maQuyen, String tenQuyen) {
        this.maQuyen = maQuyen;
        this.tenQuyen = tenQuyen;
    }

    public Long getQuyenId() {
        return quyenId;
    }

    public void setQuyenId(Long quyenId) {
        this.quyenId = quyenId;
    }

    public String getMaQuyen() {
        return maQuyen;
    }

    public void setMaQuyen(String maQuyen) {
        this.maQuyen = maQuyen;
    }

    public String getTenQuyen() {
        return tenQuyen;
    }

    public void setTenQuyen(String tenQuyen) {
        this.tenQuyen = tenQuyen;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
