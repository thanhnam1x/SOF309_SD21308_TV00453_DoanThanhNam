package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code hoa_don}.
 * Khóa chính: hoa_don_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class HoaDon {

    /** hoa_don_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long hoaDonId;

    /** ma_hoa_don — VARCHAR(30), NOT NULL */
    private String maHoaDon;

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichHenId;

    /** benh_nhan_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhNhanId;

    /** tong_tien — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal tongTien;

    /** giam_gia — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal giamGia;

    /** thue — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal thue;

    /** phai_thanh_toan — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal phaiThanhToan;

    /** trang_thai — ENUM('CHUA_THANH_TOAN','THANH_TOAN_MOT_PHAN','DA_THANH_TOAN','DA_HUY','HOAN_TIEN_MOT_PHAN','DA_HOAN_TIEN'), NOT NULL. Giá trị hợp lệ: CHUA_THANH_TOAN, THANH_TOAN_MOT_PHAN, DA_THANH_TOAN, DA_HUY, HOAN_TIEN_MOT_PHAN, DA_HOAN_TIEN */
    private String trangThai;

    /** ngay_phat_hanh — DATETIME, NOT NULL */
    private LocalDateTime ngayPhatHanh;

    /** nguoi_tao_id — BIGINT UNSIGNED */
    private Long nguoiTaoId;

    public HoaDon() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public HoaDon(String maHoaDon, Long lichHenId, Long benhNhanId) {
        this.maHoaDon = maHoaDon;
        this.lichHenId = lichHenId;
        this.benhNhanId = benhNhanId;
    }

    public Long getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(Long hoaDonId) {
        this.hoaDonId = hoaDonId;
    }

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public Long getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Long lichHenId) {
        this.lichHenId = lichHenId;
    }

    public Long getBenhNhanId() {
        return benhNhanId;
    }

    public void setBenhNhanId(Long benhNhanId) {
        this.benhNhanId = benhNhanId;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public BigDecimal getGiamGia() {
        return giamGia;
    }

    public void setGiamGia(BigDecimal giamGia) {
        this.giamGia = giamGia;
    }

    public BigDecimal getThue() {
        return thue;
    }

    public void setThue(BigDecimal thue) {
        this.thue = thue;
    }

    public BigDecimal getPhaiThanhToan() {
        return phaiThanhToan;
    }

    public void setPhaiThanhToan(BigDecimal phaiThanhToan) {
        this.phaiThanhToan = phaiThanhToan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayPhatHanh() {
        return ngayPhatHanh;
    }

    public void setNgayPhatHanh(LocalDateTime ngayPhatHanh) {
        this.ngayPhatHanh = ngayPhatHanh;
    }

    public Long getNguoiTaoId() {
        return nguoiTaoId;
    }

    public void setNguoiTaoId(Long nguoiTaoId) {
        this.nguoiTaoId = nguoiTaoId;
    }
}
