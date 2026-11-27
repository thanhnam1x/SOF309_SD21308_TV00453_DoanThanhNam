package com.apolloclinic.model;

/**
 * Model ánh xạ bảng {@code vai_tro_quyen}.
 * Khóa chính phức hợp: vai_tro_id + quyen_id.
 * Chỉ chứa dữ liệu (field, constructor, getter/setter) — không chứa SQL hay logic truy vấn.
 */
public class VaiTroQuyen {

    /** vai_tro_id — BIGINT UNSIGNED, NOT NULL */
    private Long vaiTroId;

    /** quyen_id — BIGINT UNSIGNED, NOT NULL */
    private Long quyenId;

    public VaiTroQuyen() {
    }

    /** Constructor với các cột bắt buộc khi INSERT (NOT NULL, không có DEFAULT). */
    public VaiTroQuyen(Long vaiTroId, Long quyenId) {
        this.vaiTroId = vaiTroId;
        this.quyenId = quyenId;
    }

    public Long getVaiTroId() {
        return vaiTroId;
    }

    public void setVaiTroId(Long vaiTroId) {
        this.vaiTroId = vaiTroId;
    }

    public Long getQuyenId() {
        return quyenId;
    }

    public void setQuyenId(Long quyenId) {
        this.quyenId = quyenId;
    }
}
