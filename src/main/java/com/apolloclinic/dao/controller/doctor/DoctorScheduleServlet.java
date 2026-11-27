package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.LichLamViec;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Servlet quản lý Lịch làm việc của Bác sĩ (/doctor/schedule).
 */
@WebServlet("/doctor/schedule")
public class DoctorScheduleServlet extends HttpServlet {

    private final SchedulingDAO schedulingDAO = new SchedulingDAO();
    private final BacSiDAO bacSiDAO = new BacSiDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BacSi doctor = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (doctor != null) {
            session.setAttribute("currentDoctor", doctor);
        }

        LocalDate ngayKham = parseDateOrDefault(req.getParameter("ngayKham"), LocalDate.now());
        List<LichLamViec> schedules = Collections.emptyList();
        List<Map<String, Object>> availableSlots = Collections.emptyList();

        if (doctor != null) {
            schedules = schedulingDAO.findSchedulesByDoctor(doctor.getBacSiId());
            availableSlots = schedulingDAO.findAllSlotsByDoctorAndDate(doctor.getBacSiId(), ngayKham);
        }

        consumeFlash(session, req);
        req.setAttribute("doctor", doctor);
        req.setAttribute("schedules", schedules != null ? schedules : Collections.emptyList());
        req.setAttribute("availableSlots", availableSlots != null ? availableSlots : Collections.emptyList());
        req.setAttribute("selectedNgayKham", ngayKham.toString());

        req.getRequestDispatcher("/WEB-INF/views/doctor/schedule.jsp").forward(req, resp);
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
            session.setAttribute("error", "Không tìm thấy hồ sơ bác sĩ cho tài khoản hiện tại.");
            resp.sendRedirect(req.getContextPath() + "/doctor/schedule");
            return;
        }

        String action = req.getParameter("action");
        String selectedDate = req.getParameter("ngayKham");
        String redirectUrl = req.getContextPath() + "/doctor/schedule"
                + (ValidationUtil.isNotBlank(selectedDate) ? ("?ngayKham=" + selectedDate.trim()) : "");

        if ("toggleSlot".equals(action)) {
            try {
                Long khungGioId = Long.parseLong(req.getParameter("khungGioId"));
                String newStatus = req.getParameter("trangThai");
                boolean ok = schedulingDAO.toggleSlotStatus(khungGioId, doctor.getBacSiId(), newStatus);
                session.setAttribute(ok ? "message" : "error",
                        ok ? ("KHOA".equals(newStatus) ? "Đã khóa khung giờ khám." : "Đã mở lại khung giờ khám.")
                           : "Không thể cập nhật trạng thái khung giờ.");
            } catch (NumberFormatException e) {
                session.setAttribute("error", "Mã khung giờ không hợp lệ.");
            }
            resp.sendRedirect(redirectUrl);
            return;
        }

        if ("requestLeave".equals(action)) {
            try {
                Long lichLamViecId = Long.parseLong(req.getParameter("lichLamViecId"));
                String lyDo = req.getParameter("lyDo");
                boolean ok = schedulingDAO.requestLeaveForSchedule(lichLamViecId, doctor.getBacSiId(), lyDo);
                session.setAttribute(ok ? "message" : "error",
                        ok ? "Đã đăng ký nghỉ phép và tạm khóa các khung giờ trống của ca trực."
                           : "Không thể đăng ký nghỉ phép cho ca trực này.");
            } catch (NumberFormatException e) {
                session.setAttribute("error", "Mã lịch làm việc không hợp lệ.");
            }
            resp.sendRedirect(redirectUrl);
            return;
        }

        String ngayLamStr = req.getParameter("ngayLam");
        String gioBatDauStr = req.getParameter("gioBatDau");
        String gioKetThucStr = req.getParameter("gioKetThuc");
        String ghiChu = req.getParameter("ghiChu");
        boolean autoApprove = "true".equalsIgnoreCase(req.getParameter("autoApprove"))
                || "on".equalsIgnoreCase(req.getParameter("autoApprove"));

        if (ValidationUtil.isBlank(ngayLamStr)
                || ValidationUtil.isBlank(gioBatDauStr)
                || ValidationUtil.isBlank(gioKetThucStr)) {
            session.setAttribute("error", "Vui lòng nhập đầy đủ ngày làm việc, giờ bắt đầu và giờ kết thúc.");
            resp.sendRedirect(req.getContextPath() + "/doctor/schedule");
            return;
        }

        try {
            LocalDate ngayLam = LocalDate.parse(ngayLamStr.trim());
            LocalTime gioBatDau = LocalTime.parse(gioBatDauStr.trim());
            LocalTime gioKetThuc = LocalTime.parse(gioKetThucStr.trim());

            if (!gioBatDau.isBefore(gioKetThuc)) {
                session.setAttribute("error", "Giờ bắt đầu phải trước giờ kết thúc.");
                resp.sendRedirect(req.getContextPath() + "/doctor/schedule");
                return;
            }

            boolean ok = schedulingDAO.insertSchedule(
                    doctor.getBacSiId(),
                    ngayLam,
                    gioBatDau,
                    gioKetThuc,
                    ghiChu,
                    currentUser.getTaiKhoanId(),
                    autoApprove
            );

            if (ok) {
                session.setAttribute("message", autoApprove
                        ? "Đã đăng ký và tự động duyệt lịch làm việc thành công."
                        : "Đã gửi đăng ký lịch làm việc thành công (chờ Admin duyệt).");
            } else {
                session.setAttribute("error", "Không thể đăng ký lịch làm việc. Vui lòng thử lại.");
            }
        } catch (DateTimeParseException e) {
            session.setAttribute("error", "Định dạng ngày hoặc giờ không hợp lệ.");
        }

        resp.sendRedirect(req.getContextPath() + "/doctor/schedule");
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
