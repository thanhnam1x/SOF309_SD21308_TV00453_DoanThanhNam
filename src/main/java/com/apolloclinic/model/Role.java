package com.apolloclinic.model;

/**
 * Chuẩn hóa 3 vai trò người dùng trong hệ thống Apollo Clinic.
 * Tương ứng với cột {@code ma_vai_tro} của bảng {@code vai_tro}: ADMIN, DOCTOR, PATIENT.
 *
 * <p>Mỗi vai trò gắn với một khu vực URL riêng ({@link #getAreaPrefix()}).
 * Đây là nơi DUY NHẤT khai báo vai trò ↔ khu vực, AuthorizationFilter đọc từ đây.</p>
 */
public enum Role {
    PATIENT("Bệnh nhân", "/patient/"),
    DOCTOR("Bác sĩ", "/doctor/"),
    ADMIN("Quản trị viên", "/admin/");

    private final String description;
    private final String areaPrefix;

    Role(String description, String areaPrefix) {
        this.description = description;
        this.areaPrefix = areaPrefix;
    }

    public String getDescription() {
        return description;
    }

    /** Tiền tố URL của khu vực dành riêng cho vai trò này, ví dụ "/doctor/". */
    public String getAreaPrefix() {
        return areaPrefix;
    }

    /**
     * Chuyển chuỗi (String) thành Enum Role an toàn (không phân biệt hoa thường).
     *
     * @param roleStr tên vai trò, ví dụ giá trị {@code vai_tro.ma_vai_tro}
     * @return Enum Role tương ứng hoặc null nếu không khớp
     */
    public static Role fromString(String roleStr) {
        if (roleStr == null || roleStr.isBlank()) {
            return null;
        }
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Tìm vai trò sở hữu khu vực chứa đường dẫn {@code path} (đã bỏ context path).
     *
     * @return vai trò sở hữu khu vực, hoặc null nếu path không thuộc khu vực riêng nào
     */
    public static Role findAreaOwner(String path) {
        if (path == null) {
            return null;
        }
        for (Role role : values()) {
            if (path.startsWith(role.areaPrefix)) {
                return role;
            }
        }
        return null;
    }
}
