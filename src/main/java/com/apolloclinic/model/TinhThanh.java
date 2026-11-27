package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code tinh_thanh}.
 * Khóa chính: tinh_thanh_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class TinhThanh {

    /** tinh_thanh_id — INT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long tinhThanhId;

    /** ma_dinh_danh — VARCHAR(20) */
    private String maDinhDanh;

    /** ten_tinh_thanh — VARCHAR(120), NOT NULL */
    private String tenTinhThanh;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    public TinhThanh() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public TinhThanh(String tenTinhThanh) {
        this.tenTinhThanh = tenTinhThanh;
    }

    public Long getTinhThanhId() {
        return tinhThanhId;
    }

    public void setTinhThanhId(Long tinhThanhId) {
        this.tinhThanhId = tinhThanhId;
    }

    public String getMaDinhDanh() {
        return maDinhDanh;
    }

    public void setMaDinhDanh(String maDinhDanh) {
        this.maDinhDanh = maDinhDanh;
    }

    public String getTenTinhThanh() {
        return tenTinhThanh;
    }

    public void setTenTinhThanh(String tenTinhThanh) {
        this.tenTinhThanh = tenTinhThanh;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
