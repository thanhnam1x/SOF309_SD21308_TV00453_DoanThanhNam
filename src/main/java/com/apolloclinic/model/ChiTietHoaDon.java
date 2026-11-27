package com.apolloclinic.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng {@code chi_tiet_hoa_don}.
 * Khóa chính: chi_tiet_hoa_don_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChiTietHoaDon {

    /** chi_tiet_hoa_don_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chiTietHoaDonId;

    /** hoa_don_id — BIGINT UNSIGNED, NOT NULL */
    private Long hoaDonId;

    /** dich_vu_id — BIGINT UNSIGNED */
    private Long dichVuId;

    /** ten_hang_muc — VARCHAR(180), NOT NULL */
    private String tenHangMuc;

    /** so_luong — DECIMAL(10,2) UNSIGNED, NOT NULL */
    private BigDecimal soLuong;

    /** don_gia — DECIMAL(12,2) UNSIGNED, NOT NULL */
    private BigDecimal donGia;

    /** thanh_tien — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal thanhTien;

    public ChiTietHoaDon() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChiTietHoaDon(Long hoaDonId, String tenHangMuc, BigDecimal donGia, BigDecimal thanhTien) {
        this.hoaDonId = hoaDonId;
        this.tenHangMuc = tenHangMuc;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
    }

    public Long getChiTietHoaDonId() {
        return chiTietHoaDonId;
    }

    public void setChiTietHoaDonId(Long chiTietHoaDonId) {
        this.chiTietHoaDonId = chiTietHoaDonId;
    }

    public Long getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(Long hoaDonId) {
        this.hoaDonId = hoaDonId;
    }

    public Long getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(Long dichVuId) {
        this.dichVuId = dichVuId;
    }

    public String getTenHangMuc() {
        return tenHangMuc;
    }

    public void setTenHangMuc(String tenHangMuc) {
        this.tenHangMuc = tenHangMuc;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }
}
