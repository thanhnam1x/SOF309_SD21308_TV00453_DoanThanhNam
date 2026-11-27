package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code dan_toc}.
 * Khóa chính: dan_toc_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class DanToc {

    /** dan_toc_id — SMALLINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Integer danTocId;

    /** ma_dan_toc — VARCHAR(10) */
    private String maDanToc;

    /** ten_dan_toc — VARCHAR(100), NOT NULL */
    private String tenDanToc;

    public DanToc() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public DanToc(String tenDanToc) {
        this.tenDanToc = tenDanToc;
    }

    public Integer getDanTocId() {
        return danTocId;
    }

    public void setDanTocId(Integer danTocId) {
        this.danTocId = danTocId;
    }

    public String getMaDanToc() {
        return maDanToc;
    }

    public void setMaDanToc(String maDanToc) {
        this.maDanToc = maDanToc;
    }

    public String getTenDanToc() {
        return tenDanToc;
    }

    public void setTenDanToc(String tenDanToc) {
        this.tenDanToc = tenDanToc;
    }
}
