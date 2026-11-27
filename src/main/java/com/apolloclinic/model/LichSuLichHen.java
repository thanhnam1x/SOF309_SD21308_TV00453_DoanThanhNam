package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code lich_su_lich_hen}.
 * Khóa chính: lich_su_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class LichSuLichHen {

    /** lich_su_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long lichSuId;

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichHenId;

    /** trang_thai_cu — VARCHAR(30) */
    private String trangThaiCu;

    /** trang_thai_moi — VARCHAR(30), NOT NULL */
    private String trangThaiMoi;

    /** hanh_dong — VARCHAR(100), NOT NULL */
    private String hanhDong;

    /** ly_do — VARCHAR(500) */
    private String lyDo;

    /** nguoi_thuc_hien_id — BIGINT UNSIGNED */
    private Long nguoiThucHienId;

    /** thoi_gian — DATETIME, NOT NULL */
    private LocalDateTime thoiGian;

    public LichSuLichHen() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public LichSuLichHen(Long lichHenId, String trangThaiMoi, String hanhDong) {
        this.lichHenId = lichHenId;
        this.trangThaiMoi = trangThaiMoi;
        this.hanhDong = hanhDong;
    }

    public Long getLichSuId() {
        return lichSuId;
    }

    public void setLichSuId(Long lichSuId) {
        this.lichSuId = lichSuId;
    }

    public Long getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Long lichHenId) {
        this.lichHenId = lichHenId;
    }

    public String getTrangThaiCu() {
        return trangThaiCu;
    }

    public void setTrangThaiCu(String trangThaiCu) {
        this.trangThaiCu = trangThaiCu;
    }

    public String getTrangThaiMoi() {
        return trangThaiMoi;
    }

    public void setTrangThaiMoi(String trangThaiMoi) {
        this.trangThaiMoi = trangThaiMoi;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public Long getNguoiThucHienId() {
        return nguoiThucHienId;
    }

    public void setNguoiThucHienId(Long nguoiThucHienId) {
        this.nguoiThucHienId = nguoiThucHienId;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }
}
