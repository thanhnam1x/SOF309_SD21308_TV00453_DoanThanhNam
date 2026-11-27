package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code dich_vu}.
 * Khóa chính: dich_vu_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class DichVu {

    /** dich_vu_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long dichVuId;

    /** ma_dich_vu — VARCHAR(30), NOT NULL */
    private String maDichVu;

    /** ten_dich_vu — VARCHAR(180), NOT NULL */
    private String tenDichVu;

    /** mo_ta — TEXT */
    private String moTa;

    /** thoi_luong_phut — SMALLINT UNSIGNED, NOT NULL */
    private Integer thoiLuongPhut;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public DichVu() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public DichVu(String maDichVu, String tenDichVu) {
        this.maDichVu = maDichVu;
        this.tenDichVu = tenDichVu;
    }

    public Long getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(Long dichVuId) {
        this.dichVuId = dichVuId;
    }

    public String getMaDichVu() {
        return maDichVu;
    }

    public void setMaDichVu(String maDichVu) {
        this.maDichVu = maDichVu;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Integer getThoiLuongPhut() {
        return thoiLuongPhut;
    }

    public void setThoiLuongPhut(Integer thoiLuongPhut) {
        this.thoiLuongPhut = thoiLuongPhut;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
