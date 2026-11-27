package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code giao_dich}.
 * Khóa chính: giao_dich_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class GiaoDich {

    /** giao_dich_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long giaoDichId;

    /** hoa_don_id — BIGINT UNSIGNED, NOT NULL */
    private Long hoaDonId;

    /** ma_giao_dich_ngoai — VARCHAR(150) */
    private String maGiaoDichNgoai;

    /** phuong_thuc — ENUM('TIEN_MAT','CHUYEN_KHOAN','THE','CONG_THANH_TOAN'), NOT NULL. Giá trị hợp lệ: TIEN_MAT, CHUYEN_KHOAN, THE, CONG_THANH_TOAN */
    private String phuongThuc;

    /** nha_cung_cap — VARCHAR(50), NOT NULL */
    private String nhaCungCap;

    /** ma_thanh_toan — VARCHAR(100) */
    private String maThanhToan;

    /** ma_tham_chieu_ngan_hang — VARCHAR(150) */
    private String maThamChieuNganHang;

    /** ngan_hang — VARCHAR(100) */
    private String nganHang;

    /** noi_dung_chuyen_khoan — VARCHAR(500) */
    private String noiDungChuyenKhoan;

    /** loai_giao_dich — ENUM('TIEN_VAO','TIEN_RA'). Giá trị hợp lệ: TIEN_VAO, TIEN_RA */
    private String loaiGiaoDich;

    /** thoi_gian_giao_dich — DATETIME */
    private LocalDateTime thoiGianGiaoDich;

    /** so_tien — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal soTien;

    /** trang_thai — ENUM('KHOI_TAO','CHO_XU_LY','THANH_CONG','THAT_BAI','DA_HUY'), NOT NULL. Giá trị hợp lệ: KHOI_TAO, CHO_XU_LY, THANH_CONG, THAT_BAI, DA_HUY */
    private String trangThai;

    /** idempotency_key — VARCHAR(100) */
    private String idempotencyKey;

    /** du_lieu_phan_hoi — JSON */
    private String duLieuPhanHoi;

    /** thoi_gian_tao — DATETIME, NOT NULL */
    private LocalDateTime thoiGianTao;

    /** thoi_gian_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime thoiGianCapNhat;

    public GiaoDich() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public GiaoDich(Long hoaDonId, String phuongThuc, BigDecimal soTien) {
        this.hoaDonId = hoaDonId;
        this.phuongThuc = phuongThuc;
        this.soTien = soTien;
    }

    public Long getGiaoDichId() {
        return giaoDichId;
    }

    public void setGiaoDichId(Long giaoDichId) {
        this.giaoDichId = giaoDichId;
    }

    public Long getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(Long hoaDonId) {
        this.hoaDonId = hoaDonId;
    }

    public String getMaGiaoDichNgoai() {
        return maGiaoDichNgoai;
    }

    public void setMaGiaoDichNgoai(String maGiaoDichNgoai) {
        this.maGiaoDichNgoai = maGiaoDichNgoai;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(String nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public String getMaThanhToan() {
        return maThanhToan;
    }

    public void setMaThanhToan(String maThanhToan) {
        this.maThanhToan = maThanhToan;
    }

    public String getMaThamChieuNganHang() {
        return maThamChieuNganHang;
    }

    public void setMaThamChieuNganHang(String maThamChieuNganHang) {
        this.maThamChieuNganHang = maThamChieuNganHang;
    }

    public String getNganHang() {
        return nganHang;
    }

    public void setNganHang(String nganHang) {
        this.nganHang = nganHang;
    }

    public String getNoiDungChuyenKhoan() {
        return noiDungChuyenKhoan;
    }

    public void setNoiDungChuyenKhoan(String noiDungChuyenKhoan) {
        this.noiDungChuyenKhoan = noiDungChuyenKhoan;
    }

    public String getLoaiGiaoDich() {
        return loaiGiaoDich;
    }

    public void setLoaiGiaoDich(String loaiGiaoDich) {
        this.loaiGiaoDich = loaiGiaoDich;
    }

    public LocalDateTime getThoiGianGiaoDich() {
        return thoiGianGiaoDich;
    }

    public void setThoiGianGiaoDich(LocalDateTime thoiGianGiaoDich) {
        this.thoiGianGiaoDich = thoiGianGiaoDich;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getDuLieuPhanHoi() {
        return duLieuPhanHoi;
    }

    public void setDuLieuPhanHoi(String duLieuPhanHoi) {
        this.duLieuPhanHoi = duLieuPhanHoi;
    }

    public LocalDateTime getThoiGianTao() {
        return thoiGianTao;
    }

    public void setThoiGianTao(LocalDateTime thoiGianTao) {
        this.thoiGianTao = thoiGianTao;
    }

    public LocalDateTime getThoiGianCapNhat() {
        return thoiGianCapNhat;
    }

    public void setThoiGianCapNhat(LocalDateTime thoiGianCapNhat) {
        this.thoiGianCapNhat = thoiGianCapNhat;
    }
}
