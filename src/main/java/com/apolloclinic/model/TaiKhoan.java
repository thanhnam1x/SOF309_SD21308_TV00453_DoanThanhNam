package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code tai_khoan}.
 * Khóa chính: tai_khoan_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class TaiKhoan {

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long taiKhoanId;

    /** vai_tro_id — BIGINT UNSIGNED, NOT NULL */
    private Long vaiTroId;

    /** ten_dang_nhap — VARCHAR(100), NOT NULL */
    private String tenDangNhap;

    /** email — VARCHAR(254) */
    private String email;

    /** so_dien_thoai — VARCHAR(20) */
    private String soDienThoai;

    /** mat_khau_hash — VARCHAR(255), NOT NULL */
    private String matKhauHash;

    /** trang_thai — ENUM('CHO_XAC_THUC','HOAT_DONG','KHOA','NGUNG'), NOT NULL. Giá trị hợp lệ: CHO_XAC_THUC, HOAT_DONG, KHOA, NGUNG */
    private String trangThai;

    /** email_da_xac_thuc — BOOLEAN, NOT NULL */
    private Boolean emailDaXacThuc;

    /** so_dien_thoai_da_xac_thuc — BOOLEAN, NOT NULL */
    private Boolean soDienThoaiDaXacThuc;

    /** so_lan_dang_nhap_sai — SMALLINT UNSIGNED, NOT NULL */
    private Integer soLanDangNhapSai;

    /** khoa_den — DATETIME */
    private LocalDateTime khoaDen;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    /** ngay_dang_nhap_gan_nhat — DATETIME */
    private LocalDateTime ngayDangNhapGanNhat;

    public TaiKhoan() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public TaiKhoan(Long vaiTroId, String tenDangNhap, String matKhauHash) {
        this.vaiTroId = vaiTroId;
        this.tenDangNhap = tenDangNhap;
        this.matKhauHash = matKhauHash;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public Long getVaiTroId() {
        return vaiTroId;
    }

    public void setVaiTroId(Long vaiTroId) {
        this.vaiTroId = vaiTroId;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getMatKhauHash() {
        return matKhauHash;
    }

    public void setMatKhauHash(String matKhauHash) {
        this.matKhauHash = matKhauHash;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Boolean getEmailDaXacThuc() {
        return emailDaXacThuc;
    }

    public void setEmailDaXacThuc(Boolean emailDaXacThuc) {
        this.emailDaXacThuc = emailDaXacThuc;
    }

    public Boolean getSoDienThoaiDaXacThuc() {
        return soDienThoaiDaXacThuc;
    }

    public void setSoDienThoaiDaXacThuc(Boolean soDienThoaiDaXacThuc) {
        this.soDienThoaiDaXacThuc = soDienThoaiDaXacThuc;
    }

    public Integer getSoLanDangNhapSai() {
        return soLanDangNhapSai;
    }

    public void setSoLanDangNhapSai(Integer soLanDangNhapSai) {
        this.soLanDangNhapSai = soLanDangNhapSai;
    }

    public LocalDateTime getKhoaDen() {
        return khoaDen;
    }

    public void setKhoaDen(LocalDateTime khoaDen) {
        this.khoaDen = khoaDen;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }

    public LocalDateTime getNgayDangNhapGanNhat() {
        return ngayDangNhapGanNhat;
    }

    public void setNgayDangNhapGanNhat(LocalDateTime ngayDangNhapGanNhat) {
        this.ngayDangNhapGanNhat = ngayDangNhapGanNhat;
    }
}
