package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code xa_phuong}.
 * Khóa chính: xa_phuong_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class XaPhuong {

    /** xa_phuong_id — INT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long xaPhuongId;

    /** tinh_thanh_id — INT UNSIGNED, NOT NULL */
    private Long tinhThanhId;

    /** ma_dinh_danh — VARCHAR(20) */
    private String maDinhDanh;

    /** ten_xa_phuong — VARCHAR(120), NOT NULL */
    private String tenXaPhuong;

    public XaPhuong() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public XaPhuong(Long tinhThanhId, String tenXaPhuong) {
        this.tinhThanhId = tinhThanhId;
        this.tenXaPhuong = tenXaPhuong;
    }

    public Long getXaPhuongId() {
        return xaPhuongId;
    }

    public void setXaPhuongId(Long xaPhuongId) {
        this.xaPhuongId = xaPhuongId;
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

    public String getTenXaPhuong() {
        return tenXaPhuong;
    }

    public void setTenXaPhuong(String tenXaPhuong) {
        this.tenXaPhuong = tenXaPhuong;
    }
}
