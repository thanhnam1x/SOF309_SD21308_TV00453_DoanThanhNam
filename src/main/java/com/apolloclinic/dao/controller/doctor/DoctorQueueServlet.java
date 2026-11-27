package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.ClinicalService;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Quản lý hàng đợi khám bệnh & check-in (/doctor/queue).
 */
@WebServlet("/doctor/queue")
public class DoctorQueueServlet extends HttpServlet {

    private final BacSiDAO bacSiDAO = new BacSiDAO();
    private final ClinicalService clinicalService = new ClinicalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        consumeFlash(session, req);

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BacSi doctor = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        req.setAttribute("doctor", doctor);

        String dateParam = req.getParameter("ngayKham");
        LocalDate filterDate = parseDate(dateParam);
        req.setAttribute("selectedDate", filterDate != null ? filterDate.toString() : "");

        if (doctor != null) {
            List<Map<String, Object>> queueItems = clinicalService.findQueueByDoctorAndDate(doctor.getBacSiId(), filterDate);
            List<Map<String, Object>> eligibleAppointments = clinicalService.findAppointmentsEligibleForCheckIn(doctor.getBacSiId());
            req.setAttribute("queueItems", queueItems);
            req.setAttribute("eligibleAppointments", eligibleAppointments);
        } else {
            req.setAttribute("queueItems", Collections.emptyList());
            req.setAttribute("eligibleAppointments", Collections.emptyList());
        }

        req.getRequestDispatcher("/WEB-INF/views/doctor/queue.jsp").forward(req, resp);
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
        BacSi doctor = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (doctor == null) {
            session.setAttribute("error", "Không tìm thấy hồ sơ bác sĩ.");
            resp.sendRedirect(req.getContextPath() + "/doctor/queue");
            return;
        }

        String action = req.getParameter("action");
        String redirectDate = req.getParameter("ngayKham");
        String querySuffix = ValidationUtil.isNotBlank(redirectDate) ? ("?ngayKham=" + redirectDate.trim()) : "";

        if ("checkin".equals(action)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            LocalDate targetDate = parseDate(redirectDate);
            if (clinicalService.checkInAppointment(lichHenId, targetDate != null ? targetDate : LocalDate.now())) {
                session.setAttribute("message", "Đã tiếp nhận bệnh nhân vào hàng đợi thành công.");
            } else {
                session.setAttribute("error", "Không thể tiếp nhận bệnh nhân vào hàng đợi.");
            }
            resp.sendRedirect(req.getContextPath() + "/doctor/queue" + querySuffix);
            return;
        }

        if ("call".equals(action) || "skip".equals(action) || "requeue".equals(action) || "cancel".equals(action)) {
            Long hangDoiId = parseLong(req.getParameter("hangDoiId"));
            String newStatus = "call".equals(action) ? "DANG_GOI"
                    : "skip".equals(action) ? "BO_QUA"
                    : "requeue".equals(action) ? "DANG_CHO" : "HUY";
            if (clinicalService.updateQueueStatus(hangDoiId, newStatus)) {
                session.setAttribute("message", "Đã cập nhật trạng thái hàng đợi.");
            } else {
                session.setAttribute("error", "Cập nhật trạng thái hàng đợi thất bại.");
            }
            resp.sendRedirect(req.getContextPath() + "/doctor/queue" + querySuffix);
            return;
        }

        if ("startExam".equals(action)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            Long benhAnId = clinicalService.startOrResumeExamination(
                    lichHenId, doctor.getBacSiId(), currentUser.getTaiKhoanId(), req.getRemoteAddr());
            if (benhAnId != null) {
                resp.sendRedirect(req.getContextPath() + "/doctor/examination?benhAnId=" + benhAnId);
                return;
            }
            session.setAttribute("error", "Không thể khởi tạo phiên khám bệnh cho lịch hẹn này.");
            resp.sendRedirect(req.getContextPath() + "/doctor/queue" + querySuffix);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/doctor/queue" + querySuffix);
    }

    private Long parseLong(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return LocalDate.parse(val.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        if (session == null) return;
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
