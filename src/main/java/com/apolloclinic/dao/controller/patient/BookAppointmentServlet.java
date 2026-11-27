package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.ChuyenKhoa;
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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Servlet đặt lịch khám bệnh nhân (/patient/book-appointment).
 */
@WebServlet("/patient/book-appointment")
public class BookAppointmentServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();
    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BenhNhan patient = resolvePatient(session, currentUser);

        consumeFlash(session, req);
        loadBookingFormData(req, patient);
        req.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(req, resp);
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
        BenhNhan patient = resolvePatient(session, currentUser);
        if (patient == null) {
            req.setAttribute("error", "Không tìm thấy hồ sơ bệnh nhân cho tài khoản hiện tại.");
            loadBookingFormData(req, null);
            req.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(req, resp);
            return;
        }

        Long bacSiId = parseLong(req.getParameter("bacSiId"));
        Long khungGioId = parseLong(req.getParameter("khungGioId"));
        String[] dichVuParams = req.getParameterValues("dichVuIds");
        String lyDoKham = req.getParameter("lyDoKham");
        String trieuChung = req.getParameter("trieuChung");

        if (bacSiId == null || khungGioId == null) {
            req.setAttribute("error", "Vui lòng chọn bác sĩ và khung giờ khám.");
            loadBookingFormData(req, patient);
            req.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(req, resp);
            return;
        }

        List<Long> dichVuIds = new ArrayList<>();
        if (dichVuParams != null) {
            for (String dv : dichVuParams) {
                Long id = parseLong(dv);
                if (id != null) {
                    dichVuIds.add(id);
                }
            }
        }

        if (dichVuIds.isEmpty()) {
            req.setAttribute("error", "Vui lòng chọn ít nhất một dịch vụ khám.");
            loadBookingFormData(req, patient);
            req.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(req, resp);
            return;
        }

        Map<String, Object> result = appointmentService.createAppointmentBooking(
                patient.getBenhNhanId(),
                bacSiId,
                khungGioId,
                dichVuIds,
                lyDoKham,
                trieuChung,
                currentUser.getTaiKhoanId()
        );

        if (result != null && Boolean.TRUE.equals(result.get("success"))) {
            String maLichHen = String.valueOf(result.get("maLichHen"));
            resp.sendRedirect(req.getContextPath() + "/patient/payment-qr?ma="
                    + URLEncoder.encode(maLichHen, StandardCharsets.UTF_8));
            return;
        }

        String errorMsg = (result != null && result.get("error") != null)
                ? String.valueOf(result.get("error"))
                : "Đặt lịch khám thất bại. Vui lòng thử lại.";
        req.setAttribute("error", errorMsg);
        loadBookingFormData(req, patient);
        req.getRequestDispatcher("/WEB-INF/views/patient/book-appointment.jsp").forward(req, resp);
    }

    private BenhNhan resolvePatient(HttpSession session, TaiKhoan currentUser) {
        BenhNhan patient = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (patient != null) {
            session.setAttribute("currentPatient", patient);
        }
        return patient;
    }

    private void loadBookingFormData(HttpServletRequest req, BenhNhan patient) {
        Long chuyenKhoaId = parseLong(req.getParameter("chuyenKhoaId"));
        Long bacSiId = parseLong(req.getParameter("bacSiId"));
        String keyword = req.getParameter("keyword");
        LocalDate ngayKham = parseDateOrDefault(req.getParameter("ngayKham"), LocalDate.now());

        List<ChuyenKhoa> specialties = appointmentService.findAllChuyenKhoa();
        List<Map<String, Object>> services = (chuyenKhoaId != null)
                ? appointmentService.findDichVuByChuyenKhoa(chuyenKhoaId)
                : appointmentService.findAllDichVuWithPrice();
        List<Map<String, Object>> doctors = appointmentService.findDoctorsByFilter(
                chuyenKhoaId, ValidationUtil.isNotBlank(keyword) ? keyword.trim() : null);

        List<Map<String, Object>> timeSlots = (bacSiId != null)
                ? appointmentService.findAvailableSlots(bacSiId, ngayKham)
                : Collections.emptyList();

        req.setAttribute("patient", patient);
        req.setAttribute("specialties", specialties != null ? specialties : Collections.emptyList());
        req.setAttribute("services", services != null ? services : Collections.emptyList());
        req.setAttribute("doctors", doctors != null ? doctors : Collections.emptyList());
        req.setAttribute("timeSlots", timeSlots != null ? timeSlots : Collections.emptyList());
        req.setAttribute("selectedChuyenKhoaId", chuyenKhoaId);
        req.setAttribute("selectedBacSiId", bacSiId);
        req.setAttribute("selectedNgayKham", ngayKham.toString());
        req.setAttribute("keyword", keyword);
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
