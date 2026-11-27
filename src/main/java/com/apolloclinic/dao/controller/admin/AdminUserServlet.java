package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet quản lý Tài khoản người dùng cho Quản trị viên
 * (/admin/users, /admin/users/toggle-status, /admin/users/update-role).
 */
@WebServlet(urlPatterns = {
        "/admin/users",
        "/admin/users/toggle-status",
        "/admin/users/update-role"
})
public class AdminUserServlet extends HttpServlet {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object msg = session.getAttribute("flashMessage");
            if (msg != null) {
                req.setAttribute("message", msg);
                session.removeAttribute("flashMessage");
            }
            Object err = session.getAttribute("flashError");
            if (err != null) {
                req.setAttribute("error", err);
                session.removeAttribute("flashError");
            }
        }

        req.setAttribute("users", taiKhoanDAO.findAll());
        req.setAttribute("roleNames", taiKhoanDAO.findAllRoleNamesMap());
        req.setAttribute("roles", module1SystemDAO.findAllVaiTro());
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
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
        String path = req.getServletPath();

        if ("/admin/users/toggle-status".equals(path)) {
            handleToggleStatus(req, session, currentUser);
        } else if ("/admin/users/update-role".equals(path)) {
            handleUpdateRole(req, session, currentUser);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }

    private void handleToggleStatus(HttpServletRequest req, HttpSession session, TaiKhoan currentUser) {
        Long taiKhoanId = parseLong(req.getParameter("taiKhoanId"));
        if (taiKhoanId == null) {
            session.setAttribute("flashError", "Thiếu mã tài khoản cần cập nhật trạng thái.");
            return;
        }

        if (taiKhoanId.equals(currentUser.getTaiKhoanId())) {
            session.setAttribute("flashError", "Không thể tự khóa tài khoản quản trị viên đang đăng nhập.");
            return;
        }

        TaiKhoan target = taiKhoanDAO.findById(taiKhoanId);
        if (target == null) {
            session.setAttribute("flashError", "Không tìm thấy tài khoản #" + taiKhoanId + ".");
            return;
        }

        String newStatus = "HOAT_DONG".equalsIgnoreCase(target.getTrangThai()) ? "KHOA" : "HOAT_DONG";
        boolean updated = taiKhoanDAO.updateStatus(taiKhoanId, newStatus);
        if (updated) {
            String actionCode = "KHOA".equals(newStatus) ? "KHOA_TAI_KHOAN" : "MO_KHOA_TAI_KHOAN";
            String detail = ("KHOA".equals(newStatus) ? "Khóa" : "Mở khóa") + " tài khoản: " + target.getTenDangNhap();
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    actionCode,
                    "tai_khoan",
                    taiKhoanId,
                    detail,
                    req.getRemoteAddr()
            );

            String notiTitle = "Cập nhật trạng thái tài khoản";
            String notiBody = "KHOA".equals(newStatus)
                    ? "Tài khoản của bạn đã bị khóa bởi quản trị viên."
                    : "Tài khoản của bạn đã được mở khóa và có thể hoạt động trở lại.";
            module1SystemDAO.insertThongBao(taiKhoanId, notiTitle, notiBody, "HE_THONG");

            session.setAttribute("flashMessage",
                    ("KHOA".equals(newStatus) ? "Đã khóa" : "Đã mở khóa") + " tài khoản " + target.getTenDangNhap() + ".");
        } else {
            session.setAttribute("flashError", "Không thể cập nhật trạng thái tài khoản.");
        }
    }

    private void handleUpdateRole(HttpServletRequest req, HttpSession session, TaiKhoan currentUser) {
        Long taiKhoanId = parseLong(req.getParameter("taiKhoanId"));
        Long vaiTroId = parseLong(req.getParameter("vaiTroId"));
        if (taiKhoanId == null || vaiTroId == null) {
            session.setAttribute("flashError", "Thiếu thông tin tài khoản hoặc vai trò.");
            return;
        }

        TaiKhoan target = taiKhoanDAO.findById(taiKhoanId);
        if (target == null) {
            session.setAttribute("flashError", "Không tìm thấy tài khoản #" + taiKhoanId + ".");
            return;
        }

        boolean updated = taiKhoanDAO.updateRole(taiKhoanId, vaiTroId);
        if (updated) {
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    "CAP_NHAT_VAI_TRO",
                    "tai_khoan",
                    taiKhoanId,
                    "Cập nhật vai trò cho tài khoản " + target.getTenDangNhap() + " -> vai_tro_id=" + vaiTroId,
                    req.getRemoteAddr()
            );
            session.setAttribute("flashMessage", "Đã cập nhật vai trò cho tài khoản " + target.getTenDangNhap() + ".");
        } else {
            session.setAttribute("flashError", "Không thể cập nhật vai trò tài khoản.");
        }
    }

    private Long parseLong(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
