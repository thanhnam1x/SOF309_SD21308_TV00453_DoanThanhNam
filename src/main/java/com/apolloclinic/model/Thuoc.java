package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code thuoc}.
 * Khóa chính: thuoc_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class Thuoc {

    /** thuoc_id — BIGINT UNSIGNED, NOT NULL, AUTO_INCREMENT */
    private Long thuocId;

    /** ma_thuoc — VARCHAR(40), NOT NULL */
    private String maThuoc;

    /** ten_thuoc — VARCHAR(180), NOT NULL */
    private String tenThuoc;

    /** hoat_chat — VARCHAR(180) */
    private String hoatChat;

    /** ham_luong — VARCHAR(100) */
    private String hamLuong;

    /** don_vi_tinh — VARCHAR(50) */
    private String donViTinh;

    /** dang_bao_che — VARCHAR(100) */
    private String dangBaoChe;

    /** huong_dan_bao_quan — VARCHAR(255) */
    private String huongDanBaoQuan;

    /** trang_thai — ENUM('HOAT_DONG','NGUNG'), NOT NULL. Giá trị hợp lệ: HOAT_DONG, NGUNG */
    private String trangThai;

    public Thuoc() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public Thuoc(String maThuoc, String tenThuoc) {
        this.maThuoc = maThuoc;
        this.tenThuoc = tenThuoc;
    }

    public Long getThuocId() {
        return thuocId;
    }

    public void setThuocId(Long thuocId) {
        this.thuocId = thuocId;
    }

    public String getMaThuoc() {
        return maThuoc;
    }

    public void setMaThuoc(String maThuoc) {
        this.maThuoc = maThuoc;
    }

    public String getTenThuoc() {
        return tenThuoc;
    }

    public void setTenThuoc(String tenThuoc) {
        this.tenThuoc = tenThuoc;
    }

    public String getHoatChat() {
        return hoatChat;
    }

    public void setHoatChat(String hoatChat) {
        this.hoatChat = hoatChat;
    }

    public String getHamLuong() {
        return hamLuong;
    }

    public void setHamLuong(String hamLuong) {
        this.hamLuong = hamLuong;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public String getDangBaoChe() {
        return dangBaoChe;
    }

    public void setDangBaoChe(String dangBaoChe) {
        this.dangBaoChe = dangBaoChe;
    }

    public String getHuongDanBaoQuan() {
        return huongDanBaoQuan;
    }

    public void setHuongDanBaoQuan(String huongDanBaoQuan) {
        this.huongDanBaoQuan = huongDanBaoQuan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
