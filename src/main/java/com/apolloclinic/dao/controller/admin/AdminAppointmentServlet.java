package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.AppointmentService;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servlet quản lý Lịch hẹn & Duyệt lịch làm việc Bác sĩ cho Admin
 * (/admin/appointments, /admin/appointments/update-status, /admin/schedules/approve).
 */
@WebServlet(urlPatterns = {
        "/admin/appointments",
        "/admin/appointments/update-status",
        "/admin/schedules/approve"
})
public class AdminAppointmentServlet extends HttpServlet {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "DA_XAC_NHAN", "DA_TIEP_NHAN", "TU_CHOI", "DA_HUY", "HOAN_THANH"
    );

    private final AppointmentService appointmentService = new AppointmentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        List<Map<String, Object>> appointments = appointmentService.findAllAppointmentsForAdmin();
        List<Map<String, Object>> schedules = appointmentService.findAllSchedulesWithDoctor();

        consumeFlash(session, req);
        req.setAttribute("appointments", appointments != null ? appointments : Collections.emptyList());
        req.setAttribute("schedules", schedules != null ? schedules : Collections.emptyList());

        req.getRequestDispatcher("/WEB-INF/views/admin/appointments.jsp").forward(req, resp);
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
        String action = req.getParameter("action");

        if ("/admin/appointments/update-status".equals(path) || "updateStatus".equals(action)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            String newStatus = req.getParameter("trangThai");
            if (ValidationUtil.isBlank(newStatus)) {
                newStatus = req.getParameter("newStatus");
            }
            String ghiChu = req.getParameter("ghiChu");

            if (lichHenId == null || ValidationUtil.isBlank(newStatus)
                    || !ALLOWED_STATUSES.contains(newStatus.trim())) {
                session.setAttribute("error", "Thông tin cập nhật trạng thái lịch hẹn không hợp lệ.");
            } else if (appointmentService.updateAppointmentStatus(
                    lichHenId, newStatus.trim(), ghiChu, currentUser.getTaiKhoanId())) {
                session.setAttribute("message", "Đã cập nhật trạng thái lịch hẹn thành " + newStatus.trim() + ".");
            } else {
                session.setAttribute("error", "Không thể cập nhật trạng thái lịch hẹn.");
            }
        } else if ("/admin/schedules/approve".equals(path) || "approveSchedule".equals(action)) {
            Long lichLamViecId = parseLong(req.getParameter("lichLamViecId"));
            if (lichLamViecId == null) {
                session.setAttribute("error", "Thiếu mã lịch làm việc cần duyệt.");
            } else if (appointmentService.approveScheduleAndGenerateSlots(lichLamViecId)) {
                session.setAttribute("message", "Đã duyệt lịch làm việc và sinh khung giờ khám thành công.");
            } else {
                session.setAttribute("error", "Không thể duyệt lịch làm việc.");
            }
        } else {
            session.setAttribute("error", "Yêu cầu không hợp lệ.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/appointments");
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

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        if (session == null) {
            return;
        }
        Object msg = session.getAttribute("message");
        if (msg != null) {
            req.setAttribute("message", msg);
            session.removeAttribute("message");
        }
        Object err = session.getAttribute("error");
        if (err != null) {
            req.setAttribute("error", err);
            session.removeAttribute("error");
        }
    }
}
