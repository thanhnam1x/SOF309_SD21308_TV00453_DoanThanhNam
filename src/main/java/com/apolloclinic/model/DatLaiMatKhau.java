package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code dat_lai_mat_khau}.
 * Khóa chính: dat_lai_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class DatLaiMatKhau {

    /** dat_lai_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long datLaiId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** token_hash — CHAR(64), NOT NULL */
    private String tokenHash;

    /** het_han_luc — DATETIME, NOT NULL */
    private LocalDateTime hetHanLuc;

    /** da_su_dung_luc — DATETIME */
    private LocalDateTime daSuDungLuc;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public DatLaiMatKhau() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public DatLaiMatKhau(Long taiKhoanId, String tokenHash, LocalDateTime hetHanLuc) {
        this.taiKhoanId = taiKhoanId;
        this.tokenHash = tokenHash;
        this.hetHanLuc = hetHanLuc;
    }

    public Long getDatLaiId() {
        return datLaiId;
    }

    public void setDatLaiId(Long datLaiId) {
        this.datLaiId = datLaiId;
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

    public LocalDateTime getHetHanLuc() {
        return hetHanLuc;
    }

    public void setHetHanLuc(LocalDateTime hetHanLuc) {
        this.hetHanLuc = hetHanLuc;
    }

    public LocalDateTime getDaSuDungLuc() {
        return daSuDungLuc;
    }

    public void setDaSuDungLuc(LocalDateTime daSuDungLuc) {
        this.daSuDungLuc = daSuDungLuc;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
