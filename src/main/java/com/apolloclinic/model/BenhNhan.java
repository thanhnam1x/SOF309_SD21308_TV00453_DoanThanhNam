package com.apolloclinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code benh_nhan}.
 * Khóa chính: benh_nhan_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class BenhNhan {

    /** benh_nhan_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long benhNhanId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** ma_benh_nhan — VARCHAR(30), NOT NULL */
    private String maBenhNhan;

    /** ho_ten — VARCHAR(150), NOT NULL */
    private String hoTen;

    /** ngay_sinh — DATE, NOT NULL */
    private LocalDate ngaySinh;

    /** gioi_tinh — ENUM('NAM','NU','KHAC','KHONG_TIET_LO'), NOT NULL. Giá trị hợp lệ: NAM, NU, KHAC, KHONG_TIET_LO */
    private String gioiTinh;

    /** dan_toc_id — SMALLINT UNSIGNED */
    private Integer danTocId;

    /** nghe_nghiep — VARCHAR(120) */
    private String ngheNghiep;

    /** so_cccd_ma_hoa — VARBINARY(512) */
    private byte[] soCccdMaHoa;

    /** so_cccd_hash — CHAR(64) */
    private String soCccdHash;

    /** tinh_thanh_id — INT UNSIGNED */
    private Long tinhThanhId;

    /** xa_phuong_id — INT UNSIGNED */
    private Long xaPhuongId;

    /** dia_chi_chi_tiet — VARCHAR(255) */
    private String diaChiChiTiet;

    /** nguoi_lien_he_khan_cap — VARCHAR(150) */
    private String nguoiLienHeKhanCap;

    /** sdt_nguoi_lien_he — VARCHAR(20) */
    private String sdtNguoiLienHe;

    /** moi_quan_he_nguoi_lien_he — VARCHAR(50) */
    private String moiQuanHeNguoiLienHe;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    public BenhNhan() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public BenhNhan(Long taiKhoanId, String maBenhNhan, String hoTen, LocalDate ngaySinh, String gioiTinh) {
        this.taiKhoanId = taiKhoanId;
        this.maBenhNhan = maBenhNhan;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
    }

    public Long getBenhNhanId() {
        return benhNhanId;
    }

    public void setBenhNhanId(Long benhNhanId) {
        this.benhNhanId = benhNhanId;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public String getMaBenhNhan() {
        return maBenhNhan;
    }

    public void setMaBenhNhan(String maBenhNhan) {
        this.maBenhNhan = maBenhNhan;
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

    public Integer getDanTocId() {
        return danTocId;
    }

    public void setDanTocId(Integer danTocId) {
        this.danTocId = danTocId;
    }

    public String getNgheNghiep() {
        return ngheNghiep;
    }

    public void setNgheNghiep(String ngheNghiep) {
        this.ngheNghiep = ngheNghiep;
    }

    public byte[] getSoCccdMaHoa() {
        return soCccdMaHoa;
    }

    public void setSoCccdMaHoa(byte[] soCccdMaHoa) {
        this.soCccdMaHoa = soCccdMaHoa;
    }

    public String getSoCccdHash() {
        return soCccdHash;
    }

    public void setSoCccdHash(String soCccdHash) {
        this.soCccdHash = soCccdHash;
    }

    public Long getTinhThanhId() {
        return tinhThanhId;
    }

    public void setTinhThanhId(Long tinhThanhId) {
        this.tinhThanhId = tinhThanhId;
    }

    public Long getXaPhuongId() {
        return xaPhuongId;
    }

    public void setXaPhuongId(Long xaPhuongId) {
        this.xaPhuongId = xaPhuongId;
    }

    public String getDiaChiChiTiet() {
        return diaChiChiTiet;
    }

    public void setDiaChiChiTiet(String diaChiChiTiet) {
        this.diaChiChiTiet = diaChiChiTiet;
    }

    public String getNguoiLienHeKhanCap() {
        return nguoiLienHeKhanCap;
    }

    public void setNguoiLienHeKhanCap(String nguoiLienHeKhanCap) {
        this.nguoiLienHeKhanCap = nguoiLienHeKhanCap;
    }

    public String getSdtNguoiLienHe() {
        return sdtNguoiLienHe;
    }

    public void setSdtNguoiLienHe(String sdtNguoiLienHe) {
        this.sdtNguoiLienHe = sdtNguoiLienHe;
    }

    public String getMoiQuanHeNguoiLienHe() {
        return moiQuanHeNguoiLienHe;
    }

    public void setMoiQuanHeNguoiLienHe(String moiQuanHeNguoiLienHe) {
        this.moiQuanHeNguoiLienHe = moiQuanHeNguoiLienHe;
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
