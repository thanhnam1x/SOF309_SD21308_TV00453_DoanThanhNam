package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.AppointmentService;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;
import com.google.gson.Gson;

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
 * Servlet quản lý lịch hẹn của Bệnh nhân (/patient/appointments, /cancel, /reschedule, /history).
 */
@WebServlet(urlPatterns = {
        "/patient/appointments",
        "/patient/appointments/cancel",
        "/patient/appointments/reschedule",
        "/patient/appointments/history"
})
public class PatientAppointmentServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();
    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BenhNhan patient = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (patient != null) {
            session.setAttribute("currentPatient", patient);
        }

        String path = req.getServletPath();
        if ("/patient/appointments/history".equals(path)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            List<Map<String, Object>> history = (lichHenId != null)
                    ? appointmentService.findAppointmentHistory(lichHenId)
                    : Collections.emptyList();

            String accept = req.getHeader("Accept");
            if ((accept != null && accept.contains("application/json"))
                    || "json".equalsIgnoreCase(req.getParameter("format"))) {
                resp.setContentType("application/json; charset=UTF-8");
                resp.getWriter().write(gson.toJson(history));
                return;
            }
            req.setAttribute("history", history);
            req.setAttribute("selectedLichHenId", lichHenId);
        }

        List<Map<String, Object>> appointments = (patient != null)
                ? appointmentService.findAppointmentsByPatient(patient.getBenhNhanId())
                : Collections.emptyList();

        Long bacSiId = parseLong(req.getParameter("bacSiId"));
        LocalDate ngayKham = parseDateOrDefault(req.getParameter("ngayKham"), LocalDate.now());
        List<Map<String, Object>> availableSlots = appointmentService.findAvailableSlots(bacSiId, ngayKham);

        consumeFlash(session, req);
        req.setAttribute("patient", patient);
        req.setAttribute("appointments", appointments != null ? appointments : Collections.emptyList());
        req.setAttribute("availableSlots", availableSlots != null ? availableSlots : Collections.emptyList());
        req.setAttribute("selectedNgayKham", ngayKham.toString());

        req.getRequestDispatcher("/WEB-INF/views/patient/appointments.jsp").forward(req, resp);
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

        if ("/patient/appointments/cancel".equals(path)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            String lyDo = req.getParameter("lyDo");
            if (ValidationUtil.isBlank(lyDo)) {
                lyDo = req.getParameter("ghiChu");
            }

            if (lichHenId != null && appointmentService.cancelAppointment(
                    lichHenId, lyDo, currentUser.getTaiKhoanId())) {
                session.setAttribute("message", "Đã hủy lịch hẹn thành công.");
            } else {
                session.setAttribute("error", "Không thể hủy lịch hẹn. Vui lòng thử lại.");
            }
        } else if ("/patient/appointments/reschedule".equals(path)) {
            Long lichHenId = parseLong(req.getParameter("lichHenId"));
            Long newKhungGioId = parseLong(req.getParameter("newKhungGioId"));
            if (newKhungGioId == null) {
                newKhungGioId = parseLong(req.getParameter("khungGioId"));
            }
            String lyDo = req.getParameter("lyDo");

            if (lichHenId == null || newKhungGioId == null) {
                session.setAttribute("error", "Vui lòng chọn lịch hẹn và khung giờ mới.");
            } else {
                Map<String, Object> result = appointmentService.rescheduleAppointment(
                        lichHenId, newKhungGioId, lyDo, currentUser.getTaiKhoanId());
                if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                    session.setAttribute("message", "Đổi lịch hẹn thành công.");
                } else {
                    String errMsg = (result != null && result.get("error") != null)
                            ? String.valueOf(result.get("error"))
                            : "Không thể đổi lịch hẹn.";
                    session.setAttribute("error", errMsg);
                }
            }
        }

        resp.sendRedirect(req.getContextPath() + "/patient/appointments");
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

    private LocalDate parseDateOrDefault(String value, LocalDate defaultDate) {
        if (ValidationUtil.isBlank(value)) {
            return defaultDate;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return defaultDate;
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
