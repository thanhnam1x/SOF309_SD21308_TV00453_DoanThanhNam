package com.apolloclinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code hoan_tien}.
 * Khóa chính: hoan_tien_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class HoanTien {

    /** hoan_tien_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long hoanTienId;

    /** giao_dich_id — BIGINT UNSIGNED, NOT NULL */
    private Long giaoDichId;

    /** ma_hoan_tien_ngoai — VARCHAR(150) */
    private String maHoanTienNgoai;

    /** so_tien — DECIMAL(14,2) UNSIGNED, NOT NULL */
    private BigDecimal soTien;

    /** ly_do — VARCHAR(500) */
    private String lyDo;

    /** trang_thai — ENUM('CHO_XU_LY','THANH_CONG','THAT_BAI'), NOT NULL. Giá trị hợp lệ: CHO_XU_LY, THANH_CONG, THAT_BAI */
    private String trangThai;

    /** nguoi_duyet_id — BIGINT UNSIGNED */
    private Long nguoiDuyetId;

    /** thoi_gian_tao — DATETIME, NOT NULL */
    private LocalDateTime thoiGianTao;

    public HoanTien() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public HoanTien(Long giaoDichId, BigDecimal soTien) {
        this.giaoDichId = giaoDichId;
        this.soTien = soTien;
    }

    public Long getHoanTienId() {
        return hoanTienId;
    }

    public void setHoanTienId(Long hoanTienId) {
        this.hoanTienId = hoanTienId;
    }

    public Long getGiaoDichId() {
        return giaoDichId;
    }

    public void setGiaoDichId(Long giaoDichId) {
        this.giaoDichId = giaoDichId;
    }

    public String getMaHoanTienNgoai() {
        return maHoanTienNgoai;
    }

    public void setMaHoanTienNgoai(String maHoanTienNgoai) {
        this.maHoanTienNgoai = maHoanTienNgoai;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Long getNguoiDuyetId() {
        return nguoiDuyetId;
    }

    public void setNguoiDuyetId(Long nguoiDuyetId) {
        this.nguoiDuyetId = nguoiDuyetId;
    }

    public LocalDateTime getThoiGianTao() {
        return thoiGianTao;
    }

    public void setThoiGianTao(LocalDateTime thoiGianTao) {
        this.thoiGianTao = thoiGianTao;
    }
}
