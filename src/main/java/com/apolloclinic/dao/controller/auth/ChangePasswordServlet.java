package com.apolloclinic.dao.controller.auth;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet xử lý Đổi mật khẩu (/auth/change-password) cho người dùng đã đăng nhập.
 */
@WebServlet("/auth/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        String action = req.getParameter("action");

        if ("logoutAllDevices".equals(action)) {
            int revoked = module1SystemDAO.revokeAllPhienDangNhapByTaiKhoan(currentUser.getTaiKhoanId());
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    "DANG_XUAT_TAT_CA",
                    "phien_dang_nhap",
                    currentUser.getTaiKhoanId(),
                    "Thu hồi " + revoked + " phiên đăng nhập trên tất cả thiết bị",
                    req.getRemoteAddr()
            );
            session.invalidate();
            Cookie clearCookie = new Cookie(SessionUtil.REMEMBER_ME_COOKIE, "");
            clearCookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            clearCookie.setHttpOnly(true);
            clearCookie.setMaxAge(0);
            resp.addCookie(clearCookie);
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("flashMessage", "Đã đăng xuất khỏi tất cả thiết bị thành công. Vui lòng đăng nhập lại.");
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(currentPassword)
                || ValidationUtil.isBlank(newPassword)
                || ValidationUtil.isBlank(confirmPassword)) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ mật khẩu hiện tại, mật khẩu mới và xác nhận mật khẩu.");
            req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
            return;
        }

        if (newPassword.length() < 6) {
            req.setAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            req.setAttribute("error", "Mật khẩu mới và mật khẩu xác nhận không khớp.");
            req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
            return;
        }

        if (!currentPassword.equals(currentUser.getMatKhauHash())) {
            req.setAttribute("error", "Mật khẩu hiện tại không chính xác.");
            req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
            return;
        }

        boolean updated = taiKhoanDAO.updatePassword(currentUser.getTaiKhoanId(), newPassword);
        if (updated) {
            currentUser.setMatKhauHash(newPassword);
            session.setAttribute(SessionUtil.CURRENT_USER, currentUser);
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    "DOI_MAT_KHAU",
                    "tai_khoan",
                    currentUser.getTaiKhoanId(),
                    "Đổi mật khẩu tài khoản thành công",
                    req.getRemoteAddr()
            );
            req.setAttribute("message", "Đổi mật khẩu thành công!");
        } else {
            req.setAttribute("error", "Không thể cập nhật mật khẩu. Vui lòng thử lại sau.");
        }

        req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
    }
}
