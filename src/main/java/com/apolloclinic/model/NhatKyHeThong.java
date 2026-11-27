package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code nhat_ky_he_thong}.
 * Khóa chính: nhat_ky_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class NhatKyHeThong {

    /** nhat_ky_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long nhatKyId;

    /** tai_khoan_id — BIGINT UNSIGNED */
    private Long taiKhoanId;

    /** hanh_dong — VARCHAR(100), NOT NULL */
    private String hanhDong;

    /** doi_tuong — VARCHAR(100), NOT NULL */
    private String doiTuong;

    /** doi_tuong_id — VARCHAR(80) */
    private String doiTuongId;

    /** mo_ta — TEXT */
    private String moTa;

    /** du_lieu_cu — JSON */
    private String duLieuCu;

    /** du_lieu_moi — JSON */
    private String duLieuMoi;

    /** dia_chi_ip — VARCHAR(45) */
    private String diaChiIp;

    /** thoi_gian — DATETIME, NOT NULL */
    private LocalDateTime thoiGian;

    public NhatKyHeThong() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public NhatKyHeThong(String hanhDong, String doiTuong) {
        this.hanhDong = hanhDong;
        this.doiTuong = doiTuong;
    }

    public Long getNhatKyId() {
        return nhatKyId;
    }

    public void setNhatKyId(Long nhatKyId) {
        this.nhatKyId = nhatKyId;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getDoiTuong() {
        return doiTuong;
    }

    public void setDoiTuong(String doiTuong) {
        this.doiTuong = doiTuong;
    }

    public String getDoiTuongId() {
        return doiTuongId;
    }

    public void setDoiTuongId(String doiTuongId) {
        this.doiTuongId = doiTuongId;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getDuLieuCu() {
        return duLieuCu;
    }

    public void setDuLieuCu(String duLieuCu) {
        this.duLieuCu = duLieuCu;
    }

    public String getDuLieuMoi() {
        return duLieuMoi;
    }

    public void setDuLieuMoi(String duLieuMoi) {
        this.duLieuMoi = duLieuMoi;
    }

    public String getDiaChiIp() {
        return diaChiIp;
    }

    public void setDiaChiIp(String diaChiIp) {
        this.diaChiIp = diaChiIp;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }
}
