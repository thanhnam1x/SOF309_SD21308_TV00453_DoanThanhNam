package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code phien_dang_nhap}.
 * Khóa chính: phien_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class PhienDangNhap {

    /** phien_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long phienId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** token_hash — CHAR(64), NOT NULL */
    private String tokenHash;

    /** thiet_bi — VARCHAR(255) */
    private String thietBi;

    /** dia_chi_ip — VARCHAR(45) */
    private String diaChiIp;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    /** het_han_luc — DATETIME, NOT NULL */
    private LocalDateTime hetHanLuc;

    /** ngay_dang_xuat — DATETIME */
    private LocalDateTime ngayDangXuat;

    public PhienDangNhap() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public PhienDangNhap(Long taiKhoanId, String tokenHash, LocalDateTime hetHanLuc) {
        this.taiKhoanId = taiKhoanId;
        this.tokenHash = tokenHash;
        this.hetHanLuc = hetHanLuc;
    }

    public Long getPhienId() {
        return phienId;
    }

    public void setPhienId(Long phienId) {
        this.phienId = phienId;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public String getThietBi() {
        return thietBi;
    }

    public void setThietBi(String thietBi) {
        this.thietBi = thietBi;
    }

    public String getDiaChiIp() {
        return diaChiIp;
    }

    public void setDiaChiIp(String diaChiIp) {
        this.diaChiIp = diaChiIp;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getHetHanLuc() {
        return hetHanLuc;
    }

    public void setHetHanLuc(LocalDateTime hetHanLuc) {
        this.hetHanLuc = hetHanLuc;
    }

    public LocalDateTime getNgayDangXuat() {
        return ngayDangXuat;
    }

    public void setNgayDangXuat(LocalDateTime ngayDangXuat) {
        this.ngayDangXuat = ngayDangXuat;
    }
}
