package com.apolloclinic.util;

import com.apolloclinic.model.Role;

import javax.servlet.http.HttpSession;

/**
 * Tập trung TÊN các thuộc tính Session và cách đọc chúng.
 * Login/Logout Servlet và các Filter đều dùng class này → không gõ tay chuỗi "currentUser"... ở nhiều nơi.
 *
 * <p>Khi đăng nhập thành công, LoginServlet cần gọi:</p>
 * <pre>
 * HttpSession session = request.getSession();
 * session.setAttribute(SessionUtil.CURRENT_USER, taiKhoan);   // đối tượng TaiKhoan
 * session.setAttribute(SessionUtil.USER_ROLE, Role.PATIENT);  // Role enum
 * </pre>
 */
public final class SessionUtil {

    /** Đối tượng người dùng đang đăng nhập (ví dụ {@code TaiKhoan}). */
    public static final String CURRENT_USER = "currentUser";

    /** Vai trò người dùng đang đăng nhập ({@link Role}). */
    public static final String USER_ROLE = "userRole";

    /** URL người dùng định vào trước khi bị chuyển sang trang đăng nhập. */
    public static final String REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    /** Mã token phiên đăng nhập lưu trong HttpSession và đối chiếu với bảng phien_dang_nhap. */
    public static final String SESSION_TOKEN = "sessionToken";

    /** Tên Cookie lưu token cho tính năng Ghi nhớ đăng nhập (7 ngày). */
    public static final String REMEMBER_ME_COOKIE = "APOLLO_REMEMBER";

    /** Tên Cookie lưu tên đăng nhập khi người dùng chọn Ghi nhớ đăng nhập (30 ngày). */
    public static final String SAVED_USERNAME_COOKIE = "APOLLO_SAVED_USER";

    private SessionUtil() {
    }

    /** Đã đăng nhập hay chưa. */
    public static boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute(CURRENT_USER) != null;
    }

    /** Lấy vai trò hiện tại; chấp nhận cả Role enum lẫn String (ví dụ "DOCTOR"). Trả về null nếu không có. */
    public static Role getRole(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(USER_ROLE);
        if (value instanceof Role) {
            return (Role) value;
        }
        if (value instanceof String) {
            return Role.fromString((String) value);
        }
        return null;
    }
}
