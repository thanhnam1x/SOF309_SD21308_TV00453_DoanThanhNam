package com.apolloclinic.dao.controller.auth;

import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.AuthService;
import com.apolloclinic.util.SessionUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet xử lý Đăng xuất (/auth/logout): ủy quyền thu hồi phiên, ghi nhật ký và xóa cookie cho {@link AuthService}.
 */
@WebServlet("/auth/logout")
public class LogoutServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object tokenObj = session.getAttribute(SessionUtil.SESSION_TOKEN);
            String token = tokenObj instanceof String ? (String) tokenObj : null;

            Object userObj = session.getAttribute(SessionUtil.CURRENT_USER);
            Long taiKhoanId = userObj instanceof TaiKhoan ? ((TaiKhoan) userObj).getTaiKhoanId() : null;

            authService.logout(token, taiKhoanId, req.getRemoteAddr());
            session.invalidate();
        }
        authService.clearRememberMeCookie(req, resp);
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }
}
