package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code lich_su_benh_an}.
 * Khóa chính: lich_su_benh_an_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class LichSuBenhAn {

    /** lich_su_benh_an_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long lichSuBenhAnId;

    /** benh_an_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhAnId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** hanh_dong — ENUM('TAO_MOI','CAP_NHAT','XEM','KHOA'), NOT NULL. Giá trị hợp lệ: TAO_MOI, CAP_NHAT, XEM, KHOA */
    private String hanhDong;

    /** noi_dung_thay_doi — JSON */
    private String noiDungThayDoi;

    /** dia_chi_ip — VARCHAR(45) */
    private String diaChiIp;

    /** thoi_gian — DATETIME, NOT NULL */
    private LocalDateTime thoiGian;

    public LichSuBenhAn() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public LichSuBenhAn(Long benhAnId, Long taiKhoanId, String hanhDong) {
        this.benhAnId = benhAnId;
        this.taiKhoanId = taiKhoanId;
        this.hanhDong = hanhDong;
    }

    public Long getLichSuBenhAnId() {
        return lichSuBenhAnId;
    }

    public void setLichSuBenhAnId(Long lichSuBenhAnId) {
        this.lichSuBenhAnId = lichSuBenhAnId;
    }

    public Long getBenhAnId() {
        return benhAnId;
    }

    public void setBenhAnId(Long benhAnId) {
        this.benhAnId = benhAnId;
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

    public String getNoiDungThayDoi() {
        return noiDungThayDoi;
    }

    public void setNoiDungThayDoi(String noiDungThayDoi) {
        this.noiDungThayDoi = noiDungThayDoi;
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
