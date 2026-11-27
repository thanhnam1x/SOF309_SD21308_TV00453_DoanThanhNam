package com.apolloclinic.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code luot_kham}.
 * Khóa chính: luot_kham_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class LuotKham {

    /** luot_kham_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long luotKhamId;

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichHenId;

    /** benh_nhan_id — BIGINT UNSIGNED, NOT NULL */
    private Long benhNhanId;

    /** bac_si_id — BIGINT UNSIGNED, NOT NULL */
    private Long bacSiId;

    /** thoi_gian_bat_dau — DATETIME */
    private LocalDateTime thoiGianBatDau;

    /** thoi_gian_ket_thuc — DATETIME */
    private LocalDateTime thoiGianKetThuc;

    /** trang_thai — ENUM('CHO_KHAM','DANG_KHAM','HOAN_THANH','TAM_DUNG'), NOT NULL. Giá trị hợp lệ: CHO_KHAM, DANG_KHAM, HOAN_THANH, TAM_DUNG */
    private String trangThai;

    /** ghi_chu — TEXT */
    private String ghiChu;

    public LuotKham() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public LuotKham(Long lichHenId, Long benhNhanId, Long bacSiId) {
        this.lichHenId = lichHenId;
        this.benhNhanId = benhNhanId;
        this.bacSiId = bacSiId;
    }

    public Long getLuotKhamId() {
        return luotKhamId;
    }

    public void setLuotKhamId(Long luotKhamId) {
        this.luotKhamId = luotKhamId;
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

    public Long getBacSiId() {
        return bacSiId;
    }

    public void setBacSiId(Long bacSiId) {
        this.bacSiId = bacSiId;
    }

    public LocalDateTime getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
    }

    public LocalDateTime getThoiGianKetThuc() {
        return thoiGianKetThuc;
    }

    public void setThoiGianKetThuc(LocalDateTime thoiGianKetThuc) {
        this.thoiGianKetThuc = thoiGianKetThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
