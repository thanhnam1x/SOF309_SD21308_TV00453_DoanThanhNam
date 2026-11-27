package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code bang_gia_dich_vu}.
 * Khóa chính: bang_gia_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class BangGiaDichVu {

    /** bang_gia_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long bangGiaId;

    /** dich_vu_id — BIGINT UNSIGNED, NOT NULL */
    private Long dichVuId;

    /** don_gia — DECIMAL(12,2) UNSIGNED, NOT NULL */
    private BigDecimal donGia;

    /** hieu_luc_tu — DATETIME, NOT NULL */
    private LocalDateTime hieuLucTu;

    /** hieu_luc_den — DATETIME */
    private LocalDateTime hieuLucDen;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public BangGiaDichVu() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public BangGiaDichVu(Long dichVuId, BigDecimal donGia, LocalDateTime hieuLucTu) {
        this.dichVuId = dichVuId;
        this.donGia = donGia;
        this.hieuLucTu = hieuLucTu;
    }

    public Long getBangGiaId() {
        return bangGiaId;
    }

    public void setBangGiaId(Long bangGiaId) {
        this.bangGiaId = bangGiaId;
    }

    public Long getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(Long dichVuId) {
        this.dichVuId = dichVuId;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public LocalDateTime getHieuLucTu() {
        return hieuLucTu;
    }

    public void setHieuLucTu(LocalDateTime hieuLucTu) {
        this.hieuLucTu = hieuLucTu;
    }

    public LocalDateTime getHieuLucDen() {
        return hieuLucDen;
    }

    public void setHieuLucDen(LocalDateTime hieuLucDen) {
        this.hieuLucDen = hieuLucDen;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
