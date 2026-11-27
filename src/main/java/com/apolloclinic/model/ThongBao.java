package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code thong_bao}.
 * Khóa chính: thong_bao_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class ThongBao {

    /** thong_bao_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long thongBaoId;

    /** tai_khoan_id — BIGINT UNSIGNED, NOT NULL */
    private Long taiKhoanId;

    /** tieu_de — VARCHAR(180), NOT NULL */
    private String tieuDe;

    /** noi_dung — TEXT, NOT NULL */
    private String noiDung;

    /** loai_thong_bao — VARCHAR(50), NOT NULL */
    private String loaiThongBao;

    /** kenh — ENUM('TRONG_UNG_DUNG','EMAIL','SMS'), NOT NULL. Giá trị hợp lệ: TRONG_UNG_DUNG, EMAIL, SMS */
    private String kenh;

    /** lien_ket — VARCHAR(500) */
    private String lienKet;

    /** da_doc — BOOLEAN, NOT NULL */
    private Boolean daDoc;

    /** thoi_gian_doc — DATETIME */
    private LocalDateTime thoiGianDoc;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public ThongBao() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public ThongBao(Long taiKhoanId, String tieuDe, String noiDung, String loaiThongBao) {
        this.taiKhoanId = taiKhoanId;
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.loaiThongBao = loaiThongBao;
    }

    public Long getThongBaoId() {
        return thongBaoId;
    }

    public void setThongBaoId(Long thongBaoId) {
        this.thongBaoId = thongBaoId;
    }

    public Long getTaiKhoanId() {
        return taiKhoanId;
    }

    public void setTaiKhoanId(Long taiKhoanId) {
        this.taiKhoanId = taiKhoanId;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getLoaiThongBao() {
        return loaiThongBao;
    }

    public void setLoaiThongBao(String loaiThongBao) {
        this.loaiThongBao = loaiThongBao;
    }

    public String getKenh() {
        return kenh;
    }

    public void setKenh(String kenh) {
        this.kenh = kenh;
    }

    public String getLienKet() {
        return lienKet;
    }

    public void setLienKet(String lienKet) {
        this.lienKet = lienKet;
    }

    public Boolean getDaDoc() {
        return daDoc;
    }

    public void setDaDoc(Boolean daDoc) {
        this.daDoc = daDoc;
    }

    public LocalDateTime getThoiGianDoc() {
        return thoiGianDoc;
    }

    public void setThoiGianDoc(LocalDateTime thoiGianDoc) {
        this.thoiGianDoc = thoiGianDoc;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
