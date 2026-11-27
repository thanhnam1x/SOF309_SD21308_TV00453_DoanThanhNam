package com.apolloclinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng {@code hang_doi}.
 * Khóa chính: hang_doi_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class HangDoi {

    /** hang_doi_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long hangDoiId;

    /** lich_hen_id — BIGINT UNSIGNED, NOT NULL */
    private Long lichHenId;

    /** so_thu_tu — INT UNSIGNED, NOT NULL */
    private Long soThuTu;

    /** ngay_kham — DATE, NOT NULL */
    private LocalDate ngayKham;

    /** trang_thai — ENUM('DANG_CHO','DANG_GOI','DANG_KHAM','DA_KHAM','BO_QUA','HUY'), NOT NULL. Giá trị hợp lệ: DANG_CHO, DANG_GOI, DANG_KHAM, DA_KHAM, BO_QUA, HUY */
    private String trangThai;

    /** thoi_gian_checkin — DATETIME, NOT NULL */
    private LocalDateTime thoiGianCheckin;

    /** thoi_gian_goi — DATETIME */
    private LocalDateTime thoiGianGoi;

    public HangDoi() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public HangDoi(Long lichHenId, Long soThuTu, LocalDate ngayKham) {
        this.lichHenId = lichHenId;
        this.soThuTu = soThuTu;
        this.ngayKham = ngayKham;
    }

    public Long getHangDoiId() {
        return hangDoiId;
    }

    public void setHangDoiId(Long hangDoiId) {
        this.hangDoiId = hangDoiId;
    }

    public Long getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Long lichHenId) {
        this.lichHenId = lichHenId;
    }

    public Long getSoThuTu() {
        return soThuTu;
    }

    public void setSoThuTu(Long soThuTu) {
        this.soThuTu = soThuTu;
    }

    public LocalDate getNgayKham() {
        return ngayKham;
    }

    public void setNgayKham(LocalDate ngayKham) {
        this.ngayKham = ngayKham;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getThoiGianCheckin() {
        return thoiGianCheckin;
    }

    public void setThoiGianCheckin(LocalDateTime thoiGianCheckin) {
        this.thoiGianCheckin = thoiGianCheckin;
    }

    public LocalDateTime getThoiGianGoi() {
        return thoiGianGoi;
    }

    public void setThoiGianGoi(LocalDateTime thoiGianGoi) {
        this.thoiGianGoi = thoiGianGoi;
    }
}
