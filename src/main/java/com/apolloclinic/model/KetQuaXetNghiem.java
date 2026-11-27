package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code ket_qua_xet_nghiem}.
 * Khóa chính: ket_qua_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class KetQuaXetNghiem {

    /** ket_qua_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long ketQuaId;

    /** chi_dinh_id — BIGINT UNSIGNED, NOT NULL */
    private Long chiDinhId;

    /** gia_tri — TEXT, NOT NULL */
    private String giaTri;

    /** don_vi — VARCHAR(50) */
    private String donVi;

    /** khoang_tham_chieu — VARCHAR(100) */
    private String khoangThamChieu;

    /** ket_luan — TEXT */
    private String ketLuan;

    /** tep_dinh_kem_url — VARCHAR(1000) */
    private String tepDinhKemUrl;

    /** nguoi_nhap_id — BIGINT UNSIGNED, NOT NULL */
    private Long nguoiNhapId;

    /** thoi_gian_tra_ket_qua — DATETIME, NOT NULL */
    private LocalDateTime thoiGianTraKetQua;

    public KetQuaXetNghiem() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public KetQuaXetNghiem(Long chiDinhId, String giaTri, Long nguoiNhapId) {
        this.chiDinhId = chiDinhId;
        this.giaTri = giaTri;
        this.nguoiNhapId = nguoiNhapId;
    }

    public Long getKetQuaId() {
        return ketQuaId;
    }

    public void setKetQuaId(Long ketQuaId) {
        this.ketQuaId = ketQuaId;
    }

    public Long getChiDinhId() {
        return chiDinhId;
    }

    public void setChiDinhId(Long chiDinhId) {
        this.chiDinhId = chiDinhId;
    }

    public String getGiaTri() {
        return giaTri;
    }

    public void setGiaTri(String giaTri) {
        this.giaTri = giaTri;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public String getKhoangThamChieu() {
        return khoangThamChieu;
    }

    public void setKhoangThamChieu(String khoangThamChieu) {
        this.khoangThamChieu = khoangThamChieu;
    }

    public String getKetLuan() {
        return ketLuan;
    }

    public void setKetLuan(String ketLuan) {
        this.ketLuan = ketLuan;
    }

    public String getTepDinhKemUrl() {
        return tepDinhKemUrl;
    }

    public void setTepDinhKemUrl(String tepDinhKemUrl) {
        this.tepDinhKemUrl = tepDinhKemUrl;
    }

    public Long getNguoiNhapId() {
        return nguoiNhapId;
    }

    public void setNguoiNhapId(Long nguoiNhapId) {
        this.nguoiNhapId = nguoiNhapId;
    }

    public LocalDateTime getThoiGianTraKetQua() {
        return thoiGianTraKetQua;
    }

    public void setThoiGianTraKetQua(LocalDateTime thoiGianTraKetQua) {
        this.thoiGianTraKetQua = thoiGianTraKetQua;
    }
}
