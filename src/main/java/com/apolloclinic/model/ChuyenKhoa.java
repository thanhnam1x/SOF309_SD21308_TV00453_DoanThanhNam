package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code chuyen_khoa}.
 * Khóa chính: chuyen_khoa_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ChuyenKhoa {

    /** chuyen_khoa_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long chuyenKhoaId;

    /** ma_chuyen_khoa — VARCHAR(30), NOT NULL */
    private String maChuyenKhoa;

    /** ten_chuyen_khoa — VARCHAR(150), NOT NULL */
    private String tenChuyenKhoa;

    /** mo_ta — TEXT */
    private String moTa;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public ChuyenKhoa() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ChuyenKhoa(String maChuyenKhoa, String tenChuyenKhoa) {
        this.maChuyenKhoa = maChuyenKhoa;
        this.tenChuyenKhoa = tenChuyenKhoa;
    }

    public Long getChuyenKhoaId() {
        return chuyenKhoaId;
    }

    public void setChuyenKhoaId(Long chuyenKhoaId) {
        this.chuyenKhoaId = chuyenKhoaId;
    }

    public String getMaChuyenKhoa() {
        return maChuyenKhoa;
    }

    public void setMaChuyenKhoa(String maChuyenKhoa) {
        this.maChuyenKhoa = maChuyenKhoa;
    }

    public String getTenChuyenKhoa() {
        return tenChuyenKhoa;
    }

    public void setTenChuyenKhoa(String tenChuyenKhoa) {
        this.tenChuyenKhoa = tenChuyenKhoa;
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

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
