package com.apolloclinic.dao.controller;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.model.ThongBao;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Trung tâm Thông báo (/notifications) dành cho Bệnh nhân, Bác sĩ và Quản trị viên.
 */
@WebServlet("/notifications")
public class NotificationServlet extends HttpServlet {

    private final Module1SystemDAO systemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        List<ThongBao> notifications = systemDAO.findThongBaoByTaiKhoan(currentUser.getTaiKhoanId());
        int unreadCount = systemDAO.countUnreadThongBao(currentUser.getTaiKhoanId());

        Object msg = session.getAttribute("message");
        if (msg != null) {
            req.setAttribute("message", msg);
            session.removeAttribute("message");
        }

        req.setAttribute("notifications", notifications);
        req.setAttribute("unreadCount", unreadCount);
        req.getRequestDispatcher("/WEB-INF/views/common/notifications.jsp").forward(req, resp);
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

        if ("markRead".equals(action)) {
            String idStr = req.getParameter("thongBaoId");
            if (ValidationUtil.isNotBlank(idStr)) {
                try {
                    long id = Long.parseLong(idStr.trim());
                    systemDAO.markThongBaoRead(id, currentUser.getTaiKhoanId());
                } catch (NumberFormatException ignored) {
                }
            }
        } else if ("markAllRead".equals(action)) {
            int updated = systemDAO.markAllThongBaoRead(currentUser.getTaiKhoanId());
            session.setAttribute("message", "Đã đánh dấu đã đọc " + updated + " thông báo.");
        }

        resp.sendRedirect(req.getContextPath() + "/notifications");
    }
}
