package com.apolloclinic.filter;

import com.apolloclinic.model.Role;
import com.apolloclinic.util.SessionUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filter PHÂN QUYỀN (Authorization): trả lời câu hỏi "vai trò này có được vào khu vực này không?".
 * Chạy SAU {@link AuthenticationFilter} (thứ tự khai báo trong web.xml).
 *
 * <p>Khu vực của từng vai trò được khai báo DUY NHẤT trong {@link Role#getAreaPrefix()}:</p>
 * <pre>
 * Đường dẫn    PATIENT  DOCTOR  ADMIN
 * /patient/*   Có       Không   theo ADMIN_CAN_ACCESS_ALL_AREAS
 * /doctor/*    Không    Có      theo ADMIN_CAN_ACCESS_ALL_AREAS
 * /admin/*     Không    Không   Có
 * </pre>
 * Lưu ý: ẩn nút trên giao diện KHÔNG đủ — quyền phải được kiểm tra tại backend như filter này.
 */
public class AuthorizationFilter implements Filter {

    /** Tách biệt nghiêm ngặt khu vực từng vai trò: Admin không hiển thị lẫn vào khu vực Patient/Doctor. */
    private static final boolean ADMIN_CAN_ACCESS_ALL_AREAS = false;

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        Role requiredRole = Role.findAreaOwner(path);
        Role userRole = SessionUtil.getRole(req.getSession(false));

        if (requiredRole == null || isAllowed(userRole, requiredRole)) {
            chain.doFilter(request, response);
            return;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Bạn không có quyền truy cập khu vực " + requiredRole.getDescription() + ".");
    }

    private boolean isAllowed(Role userRole, Role requiredRole) {
        if (userRole == null) {
            return false;
        }
        if (userRole == requiredRole) {
            return true;
        }
        return userRole == Role.ADMIN && ADMIN_CAN_ACCESS_ALL_AREAS;
    }

    @Override
    public void destroy() {
    }
}
