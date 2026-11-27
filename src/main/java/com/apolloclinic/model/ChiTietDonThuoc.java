package com.apolloclinic.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng {@code chi_tiet_don_thuoc}.
 * Khóa chính: chi_tiet_don_thuoc_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChiTietDonThuoc {

    /** chi_tiet_don_thuoc_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chiTietDonThuocId;

    /** don_thuoc_id — BIGINT UNSIGNED, NOT NULL */
    private Long donThuocId;

    /** thuoc_id — BIGINT UNSIGNED, NOT NULL */
    private Long thuocId;

    /** ten_thuoc_snapshot — VARCHAR(180), NOT NULL */
    private String tenThuocSnapshot;

    /** ham_luong_snapshot — VARCHAR(100) */
    private String hamLuongSnapshot;

    /** so_luong — DECIMAL(10,2) UNSIGNED, NOT NULL */
    private BigDecimal soLuong;

    /** don_vi_tinh — VARCHAR(50) */
    private String donViTinh;

    /** lieu_dung — VARCHAR(255), NOT NULL */
    private String lieuDung;

    /** tan_suat — VARCHAR(100) */
    private String tanSuat;

    /** duong_dung — VARCHAR(100) */
    private String duongDung;

    /** so_ngay_dung — SMALLINT UNSIGNED */
    private Integer soNgayDung;

    /** huong_dan — VARCHAR(500) */
    private String huongDan;

    public ChiTietDonThuoc() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChiTietDonThuoc(Long donThuocId, Long thuocId, String tenThuocSnapshot, BigDecimal soLuong, String lieuDung) {
        this.donThuocId = donThuocId;
        this.thuocId = thuocId;
        this.tenThuocSnapshot = tenThuocSnapshot;
        this.soLuong = soLuong;
        this.lieuDung = lieuDung;
    }

    public Long getChiTietDonThuocId() {
        return chiTietDonThuocId;
    }

    public void setChiTietDonThuocId(Long chiTietDonThuocId) {
        this.chiTietDonThuocId = chiTietDonThuocId;
    }

    public Long getDonThuocId() {
        return donThuocId;
    }

    public void setDonThuocId(Long donThuocId) {
        this.donThuocId = donThuocId;
    }

    public Long getThuocId() {
        return thuocId;
    }

    public void setThuocId(Long thuocId) {
        this.thuocId = thuocId;
    }

    public String getTenThuocSnapshot() {
        return tenThuocSnapshot;
    }

    public void setTenThuocSnapshot(String tenThuocSnapshot) {
        this.tenThuocSnapshot = tenThuocSnapshot;
    }

    public String getHamLuongSnapshot() {
        return hamLuongSnapshot;
    }

    public void setHamLuongSnapshot(String hamLuongSnapshot) {
        this.hamLuongSnapshot = hamLuongSnapshot;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public String getLieuDung() {
        return lieuDung;
    }

    public void setLieuDung(String lieuDung) {
        this.lieuDung = lieuDung;
    }

    public String getTanSuat() {
        return tanSuat;
    }

    public void setTanSuat(String tanSuat) {
        this.tanSuat = tanSuat;
    }

    public String getDuongDung() {
        return duongDung;
    }

    public void setDuongDung(String duongDung) {
        this.duongDung = duongDung;
    }

    public Integer getSoNgayDung() {
        return soNgayDung;
    }

    public void setSoNgayDung(Integer soNgayDung) {
        this.soNgayDung = soNgayDung;
    }

    public String getHuongDan() {
        return huongDan;
    }

    public void setHuongDan(String huongDan) {
        this.huongDan = huongDan;
    }
}
