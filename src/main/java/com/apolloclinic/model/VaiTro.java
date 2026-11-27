package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code vai_tro}.
 * Khóa chính: vai_tro_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class VaiTro {

    /** vai_tro_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long vaiTroId;

    /** ma_vai_tro — VARCHAR(30), NOT NULL */
    private String maVaiTro;

    /** ten_vai_tro — VARCHAR(100), NOT NULL */
    private String tenVaiTro;

    /** mo_ta — VARCHAR(255) */
    private String moTa;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    /** ngay_tao — DATETIME, NOT NULL */
    private LocalDateTime ngayTao;

    public VaiTro() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public VaiTro(String maVaiTro, String tenVaiTro) {
        this.maVaiTro = maVaiTro;
        this.tenVaiTro = tenVaiTro;
    }

    public Long getVaiTroId() {
        return vaiTroId;
    }

    public void setVaiTroId(Long vaiTroId) {
        this.vaiTroId = vaiTroId;
    }

    public String getMaVaiTro() {
        return maVaiTro;
    }

    public void setMaVaiTro(String maVaiTro) {
        this.maVaiTro = maVaiTro;
    }

    public String getTenVaiTro() {
        return tenVaiTro;
    }

    public void setTenVaiTro(String tenVaiTro) {
        this.tenVaiTro = tenVaiTro;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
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
}
