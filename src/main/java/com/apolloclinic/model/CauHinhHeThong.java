package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code cau_hinh_he_thong}.
 * Khóa chính: cau_hinh_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class CauHinhHeThong {

    /** cau_hinh_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long cauHinhId;

    /** ma_cau_hinh — VARCHAR(100), NOT NULL */
    private String maCauHinh;

    /** gia_tri — TEXT */
    private String giaTri;

    /** mo_ta — VARCHAR(255) */
    private String moTa;

    /** cong_khai — BOOLEAN, NOT NULL */
    private Boolean congKhai;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    /** nguoi_cap_nhat_id — BIGINT UNSIGNED */
    private Long nguoiCapNhatId;

    public CauHinhHeThong() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public CauHinhHeThong(String maCauHinh) {
        this.maCauHinh = maCauHinh;
    }

    public Long getCauHinhId() {
        return cauHinhId;
    }

    public void setCauHinhId(Long cauHinhId) {
        this.cauHinhId = cauHinhId;
    }

    public String getMaCauHinh() {
        return maCauHinh;
    }

    public void setMaCauHinh(String maCauHinh) {
        this.maCauHinh = maCauHinh;
    }

    public String getGiaTri() {
        return giaTri;
    }

    public void setGiaTri(String giaTri) {
        this.giaTri = giaTri;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Boolean getCongKhai() {
        return congKhai;
    }

    public void setCongKhai(Boolean congKhai) {
        this.congKhai = congKhai;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }

    public Long getNguoiCapNhatId() {
        return nguoiCapNhatId;
    }

    public void setNguoiCapNhatId(Long nguoiCapNhatId) {
        this.nguoiCapNhatId = nguoiCapNhatId;
    }
}
