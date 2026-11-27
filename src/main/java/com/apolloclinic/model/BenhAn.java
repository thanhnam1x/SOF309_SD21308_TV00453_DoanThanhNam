package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code benh_an}.
 * Khóa chính: benh_an_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class BenhAn {

    /** benh_an_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long benhAnId;

    /** luot_kham_id — BIGINT UNSIGNED, NOT NULL */
    private Long luotKhamId;

    /** ma_benh_an — VARCHAR(30), NOT NULL */
    private String maBenhAn;

    /** tien_su_benh — TEXT */
    private String tienSuBenh;

    /** tien_su_di_ung — TEXT */
    private String tienSuDiUng;

    /** mach — SMALLINT UNSIGNED */
    private Integer mach;

    /** nhiet_do — DECIMAL(4,1) */
    private BigDecimal nhietDo;

    /** huyet_ap — VARCHAR(20) */
    private String huyetAp;

    /** nhip_tho — SMALLINT UNSIGNED */
    private Integer nhipTho;

    /** can_nang — DECIMAL(5,2) */
    private BigDecimal canNang;

    /** chieu_cao — DECIMAL(5,2) */
    private BigDecimal chieuCao;

    /** trieu_chung — TEXT */
    private String trieuChung;

    /** ket_qua_kham — TEXT */
    private String ketQuaKham;

    /** huong_dieu_tri — TEXT */
    private String huongDieuTri;

    /** ghi_chu — TEXT */
    private String ghiChu;

    /** nguoi_tao_id — BIGINT UNSIGNED, NOT NULL */
    private Long nguoiTaoId;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    /** ngay_cap_nhat — DATETIME, NOT NULL */
    private LocalDateTime ngayCapNhat;

    public BenhAn() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public BenhAn(Long luotKhamId, String maBenhAn, Long nguoiTaoId) {
        this.luotKhamId = luotKhamId;
        this.maBenhAn = maBenhAn;
        this.nguoiTaoId = nguoiTaoId;
    }

    public Long getBenhAnId() {
        return benhAnId;
    }

    public void setBenhAnId(Long benhAnId) {
        this.benhAnId = benhAnId;
    }

    public Long getLuotKhamId() {
        return luotKhamId;
    }

    public void setLuotKhamId(Long luotKhamId) {
        this.luotKhamId = luotKhamId;
    }

    public String getMaBenhAn() {
        return maBenhAn;
    }

    public void setMaBenhAn(String maBenhAn) {
        this.maBenhAn = maBenhAn;
    }

    public String getTienSuBenh() {
        return tienSuBenh;
    }

    public void setTienSuBenh(String tienSuBenh) {
        this.tienSuBenh = tienSuBenh;
    }

    public String getTienSuDiUng() {
        return tienSuDiUng;
    }

    public void setTienSuDiUng(String tienSuDiUng) {
        this.tienSuDiUng = tienSuDiUng;
    }

    public Integer getMach() {
        return mach;
    }

    public void setMach(Integer mach) {
        this.mach = mach;
    }

    public BigDecimal getNhietDo() {
        return nhietDo;
    }

    public void setNhietDo(BigDecimal nhietDo) {
        this.nhietDo = nhietDo;
    }

    public String getHuyetAp() {
        return huyetAp;
    }

    public void setHuyetAp(String huyetAp) {
        this.huyetAp = huyetAp;
    }

    public Integer getNhipTho() {
        return nhipTho;
    }

    public void setNhipTho(Integer nhipTho) {
        this.nhipTho = nhipTho;
    }

    public BigDecimal getCanNang() {
        return canNang;
    }

    public void setCanNang(BigDecimal canNang) {
        this.canNang = canNang;
    }

    public BigDecimal getChieuCao() {
        return chieuCao;
    }

    public void setChieuCao(BigDecimal chieuCao) {
        this.chieuCao = chieuCao;
    }

    public String getTrieuChung() {
        return trieuChung;
    }

    public void setTrieuChung(String trieuChung) {
        this.trieuChung = trieuChung;
    }

    public String getKetQuaKham() {
        return ketQuaKham;
    }

    public void setKetQuaKham(String ketQuaKham) {
        this.ketQuaKham = ketQuaKham;
    }

    public String getHuongDieuTri() {
        return huongDieuTri;
    }

    public void setHuongDieuTri(String huongDieuTri) {
        this.huongDieuTri = huongDieuTri;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public Long getNguoiTaoId() {
        return nguoiTaoId;
    }

    public void setNguoiTaoId(Long nguoiTaoId) {
        this.nguoiTaoId = nguoiTaoId;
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
