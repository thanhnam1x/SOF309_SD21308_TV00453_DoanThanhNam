package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code don_thuoc}.
 * Khóa chính: don_thuoc_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class DonThuoc {

    /** don_thuoc_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long donThuocId;

    /** benh_an_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhAnId;

    /** ma_don_thuoc — VARCHAR(30), NOT NULL */
    private String maDonThuoc;

    /** lan_phat_hanh — SMALLINT UNSIGNED, NOT NULL */
    private Integer lanPhatHanh;

    /** trang_thai — ENUM('NHAP','DA_PHAT_HANH','DA_HUY'), NOT NULL. Giá trị hợp lệ: NHAP, DA_PHAT_HANH, DA_HUY */
    private String trangThai;

    /** loi_dan — TEXT */
    private String loiDan;

    /** bac_si_ke_don_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiKeDonId;

    /** ngay_ke — DATETIME, NOT NULL */
    private LocalDateTime ngayKe;

    public DonThuoc() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public DonThuoc(Long benhAnId, String maDonThuoc, Long bacSiKeDonId) {
        this.benhAnId = benhAnId;
        this.maDonThuoc = maDonThuoc;
        this.bacSiKeDonId = bacSiKeDonId;
    }

    public Long getDonThuocId() {
        return donThuocId;
    }

    public void setDonThuocId(Long donThuocId) {
        this.donThuocId = donThuocId;
    }

    public Long getBenhAnId() {
        return benhAnId;
    }

    public void setBenhAnId(Long benhAnId) {
        this.benhAnId = benhAnId;
    }

    public String getMaDonThuoc() {
        return maDonThuoc;
    }

    public void setMaDonThuoc(String maDonThuoc) {
        this.maDonThuoc = maDonThuoc;
    }

    public Integer getLanPhatHanh() {
        return lanPhatHanh;
    }

    public void setLanPhatHanh(Integer lanPhatHanh) {
        this.lanPhatHanh = lanPhatHanh;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getLoiDan() {
        return loiDan;
    }

    public void setLoiDan(String loiDan) {
        this.loiDan = loiDan;
    }

    public Long getBacSiKeDonId() {
        return bacSiKeDonId;
    }

    public void setBacSiKeDonId(Long bacSiKeDonId) {
        this.bacSiKeDonId = bacSiKeDonId;
    }

    public LocalDateTime getNgayKe() {
        return ngayKe;
    }

    public void setNgayKe(LocalDateTime ngayKe) {
        this.ngayKe = ngayKe;
    }
}
