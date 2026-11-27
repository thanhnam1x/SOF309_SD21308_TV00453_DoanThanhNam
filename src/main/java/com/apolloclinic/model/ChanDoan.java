package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code chan_doan}.
 * Khóa chính: chan_doan_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChanDoan {

    /** chan_doan_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chanDoanId;

    /** ma_chan_doan — VARCHAR(30) */
    private String maChanDoan;

    /** ten_chan_doan — VARCHAR(255), NOT NULL */
    private String tenChanDoan;

    /** mo_ta — TEXT */
    private String moTa;

    public ChanDoan() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChanDoan(String tenChanDoan) {
        this.tenChanDoan = tenChanDoan;
    }

    public Long getChanDoanId() {
        return chanDoanId;
    }

    public void setChanDoanId(Long chanDoanId) {
        this.chanDoanId = chanDoanId;
    }

    public String getMaChanDoan() {
        return maChanDoan;
    }

    public void setMaChanDoan(String maChanDoan) {
        this.maChanDoan = maChanDoan;
    }

    public String getTenChanDoan() {
        return tenChanDoan;
    }

    public void setTenChanDoan(String tenChanDoan) {
        this.tenChanDoan = tenChanDoan;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
