package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code chi_tiet_chan_doan}.
 * Khóa chính phức hợp: benh_an_id + chan_doan_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChiTietChanDoan {

    /** benh_an_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhAnId;

    /** chan_doan_id — BIGINT UNSIGNED, NOT NULL */
    private Long chanDoanId;

    /** loai_chan_doan — ENUM('CHINH','PHU'), NOT NULL. Giá trị hợp lệ: CHINH, PHU */
    private String loaiChanDoan;

    /** ghi_chu — VARCHAR(500) */
    private String ghiChu;

    public ChiTietChanDoan() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChiTietChanDoan(Long benhAnId, Long chanDoanId) {
        this.benhAnId = benhAnId;
        this.chanDoanId = chanDoanId;
    }

    public Long getBenhAnId() {
        return benhAnId;
    }

    public void setBenhAnId(Long benhAnId) {
        this.benhAnId = benhAnId;
    }

    public Long getChanDoanId() {
        return chanDoanId;
    }

    public void setChanDoanId(Long chanDoanId) {
        this.chanDoanId = chanDoanId;
    }

    public String getLoaiChanDoan() {
        return loaiChanDoan;
    }

    public void setLoaiChanDoan(String loaiChanDoan) {
        this.loaiChanDoan = loaiChanDoan;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
