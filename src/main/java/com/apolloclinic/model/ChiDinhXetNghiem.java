package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code chi_dinh_xet_nghiem}.
 * Khóa chính: chi_dinh_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChiDinhXetNghiem {

    /** chi_dinh_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chiDinhId;

    /** benh_an_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhAnId;

    /** ma_chi_dinh — VARCHAR(30), NOT NULL */
    private String maChiDinh;

    /** ten_xet_nghiem — VARCHAR(180), NOT NULL */
    private String tenXetNghiem;

    /** mo_ta — TEXT */
    private String moTa;

    /** trang_thai — ENUM('CHO_THUC_HIEN','DANG_THUC_HIEN','CO_KET_QUA','DA_HUY'), NOT NULL. Giá trị hợp lệ: CHO_THUC_HIEN, DANG_THUC_HIEN, CO_KET_QUA, DA_HUY */
    private String trangThai;

    /** bac_si_chi_dinh_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiChiDinhId;

    /** thoi_gian_chi_dinh — DATETIME, NOT NULL */
    private LocalDateTime thoiGianChiDinh;

    public ChiDinhXetNghiem() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChiDinhXetNghiem(Long benhAnId, String maChiDinh, String tenXetNghiem, Long bacSiChiDinhId) {
        this.benhAnId = benhAnId;
        this.maChiDinh = maChiDinh;
        this.tenXetNghiem = tenXetNghiem;
        this.bacSiChiDinhId = bacSiChiDinhId;
    }

    public Long getChiDinhId() {
        return chiDinhId;
    }

    public void setChiDinhId(Long chiDinhId) {
        this.chiDinhId = chiDinhId;
    }

    public Long getBenhAnId() {
        return benhAnId;
    }

    public void setBenhAnId(Long benhAnId) {
        this.benhAnId = benhAnId;
    }

    public String getMaChiDinh() {
        return maChiDinh;
    }

    public void setMaChiDinh(String maChiDinh) {
        this.maChiDinh = maChiDinh;
    }

    public String getTenXetNghiem() {
        return tenXetNghiem;
    }

    public void setTenXetNghiem(String tenXetNghiem) {
        this.tenXetNghiem = tenXetNghiem;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Long getBacSiChiDinhId() {
        return bacSiChiDinhId;
    }

    public void setBacSiChiDinhId(Long bacSiChiDinhId) {
        this.bacSiChiDinhId = bacSiChiDinhId;
    }

    public LocalDateTime getThoiGianChiDinh() {
        return thoiGianChiDinh;
    }

    public void setThoiGianChiDinh(LocalDateTime thoiGianChiDinh) {
        this.thoiGianChiDinh = thoiGianChiDinh;
    }
}
