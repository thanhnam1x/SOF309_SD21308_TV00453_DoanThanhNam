package com.apolloclinic.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng {@code chi_tiet_lich_hen}.
 * Khóa chính: chi_tiet_lich_hen_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChiTietLichHen {

    /** chi_tiet_lich_hen_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chiTietLichHenId;

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichHenId;

    /** dich_vu_id — BIGINT UNSIGNED, NOT NULL */
    private Long dichVuId;

    /** bang_gia_id — BIGINT UNSIGNED */
    private Long bangGiaId;

    /** ten_dich_vu_snapshot — VARCHAR(180), NOT NULL */
    private String tenDichVuSnapshot;

    /** don_gia — DECIMAL(12,2) UNSIGNED, NOT NULL */
    private BigDecimal donGia;

    /** so_luong — SMALLINT UNSIGNED, NOT NULL */
    private Integer soLuong;

    /** thanh_tien — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal thanhTien;

    public ChiTietLichHen() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChiTietLichHen(Long lichHenId, Long dichVuId, String tenDichVuSnapshot, BigDecimal donGia, BigDecimal thanhTien) {
        this.lichHenId = lichHenId;
        this.dichVuId = dichVuId;
        this.tenDichVuSnapshot = tenDichVuSnapshot;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
    }

    public Long getChiTietLichHenId() {
        return chiTietLichHenId;
    }

    public void setChiTietLichHenId(Long chiTietLichHenId) {
        this.chiTietLichHenId = chiTietLichHenId;
    }

    public Long getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Long lichHenId) {
        this.lichHenId = lichHenId;
    }

    public Long getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(Long dichVuId) {
        this.dichVuId = dichVuId;
    }

    public Long getBangGiaId() {
        return bangGiaId;
    }

    public void setBangGiaId(Long bangGiaId) {
        this.bangGiaId = bangGiaId;
    }

    public String getTenDichVuSnapshot() {
        return tenDichVuSnapshot;
    }

    public void setTenDichVuSnapshot(String tenDichVuSnapshot) {
        this.tenDichVuSnapshot = tenDichVuSnapshot;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }
}
