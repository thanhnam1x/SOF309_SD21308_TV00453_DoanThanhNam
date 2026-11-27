package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code bac_si}.
 * Khóa chính: bac_si_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class BacSi {

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long bacSiId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** ma_bac_si — VARCHAR(30), NOT NULL */
    private String maBacSi;

    /** ho_ten — VARCHAR(150), NOT NULL */
    private String hoTen;

    /** ngay_sinh — DATE */
    private LocalDate ngaySinh;

    /** gioi_tinh — ENUM('NAM','NU','KHAC','KHONG_TIET_LO'). Giá trị hợp lệ: NAM, NU, KHAC, KHONG_TIET_LO */
    private String gioiTinh;

    /** email_cong_viec — VARCHAR(254) */
    private String emailCongViec;

    /** so_dien_thoai — VARCHAR(20) */
    private String soDienThoai;

    /** so_chung_chi_hanh_nghe — VARCHAR(100) */
    private String soChungChiHanhNghe;

    /** hoc_vi — VARCHAR(100) */
    private String hocVi;

    /** kinh_nghiem_nam — DECIMAL(4,1) UNSIGNED, NOT NULL */
    private BigDecimal kinhNghiemNam;

    /** gioi_thieu — TEXT */
    private String gioiThieu;

    /** gia_kham_mac_dinh — DECIMAL(12,2) UNSIGNED, NOT NULL */
    private BigDecimal giaKhamMacDinh;

    /** trang_thai — ENUM('HOAT_DONG','TAM_NGHI','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, TAM_NGHI, NGUNG */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    public BacSi() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public BacSi(Long taiKhoanId, String maBacSi, String hoTen) {
        this.taiKhoanId = taiKhoanId;
        this.maBacSi = maBacSi;
        this.hoTen = hoTen;
    }

    public Long getBacSiId() {
        return bacSiId;
    }

    public void setBacSiId(Long bacSiId) {
        this.bacSiId = bacSiId;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public String getMaBacSi() {
        return maBacSi;
    }

    public void setMaBacSi(String maBacSi) {
        this.maBacSi = maBacSi;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getEmailCongViec() {
        return emailCongViec;
    }

    public void setEmailCongViec(String emailCongViec) {
        this.emailCongViec = emailCongViec;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getSoChungChiHanhNghe() {
        return soChungChiHanhNghe;
    }

    public void setSoChungChiHanhNghe(String soChungChiHanhNghe) {
        this.soChungChiHanhNghe = soChungChiHanhNghe;
    }

    public String getHocVi() {
        return hocVi;
    }

    public void setHocVi(String hocVi) {
        this.hocVi = hocVi;
    }

    public BigDecimal getKinhNghiemNam() {
        return kinhNghiemNam;
    }

    public void setKinhNghiemNam(BigDecimal kinhNghiemNam) {
        this.kinhNghiemNam = kinhNghiemNam;
    }

    public String getGioiThieu() {
        return gioiThieu;
    }

    public void setGioiThieu(String gioiThieu) {
        this.gioiThieu = gioiThieu;
    }

    public BigDecimal getGiaKhamMacDinh() {
        return giaKhamMacDinh;
    }

    public void setGiaKhamMacDinh(BigDecimal giaKhamMacDinh) {
        this.giaKhamMacDinh = giaKhamMacDinh;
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

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
