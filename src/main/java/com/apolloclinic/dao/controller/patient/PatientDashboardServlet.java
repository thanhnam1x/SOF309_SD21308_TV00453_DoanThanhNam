package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.ChuyenKhoa;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Servlet trang chủ Bệnh nhân (/patient/dashboard).
 */
@WebServlet("/patient/dashboard")
public class PatientDashboardServlet extends HttpServlet {

    private final SchedulingDAO schedulingDAO = new SchedulingDAO();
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
        BenhNhan patient = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (patient != null) {
            session.setAttribute("currentPatient", patient);
        }

        String keyword = req.getParameter("keyword");
        if (keyword != null) {
            keyword = keyword.trim();
        }

        List<ChuyenKhoa> specialties = schedulingDAO.findAllChuyenKhoa();
        List<Map<String, Object>> doctors = schedulingDAO.findDoctorsByFilter(
                null, ValidationUtil.isNotBlank(keyword) ? keyword : null);

        List<Map<String, Object>> upcomingAppointments = new ArrayList<>();
        int upcomingCount = 0;
        int completedCount = 0;
        int unpaidInvoiceCount = 0;

        if (patient != null) {
            List<Map<String, Object>> allAppointments =
                    schedulingDAO.findAppointmentsByPatient(patient.getBenhNhanId());
            if (allAppointments != null) {
                for (Map<String, Object> appt : allAppointments) {
                    String status = String.valueOf(appt.get("trangThai"));
                    if ("CHO_XAC_NHAN".equals(status)
                            || "DA_XAC_NHAN".equals(status)
                            || "DA_TIEP_NHAN".equals(status)) {
                        upcomingAppointments.add(appt);
                        upcomingCount++;
                    } else if ("HOAN_THANH".equals(status) || "DA_KHAM".equals(status)) {
                        completedCount++;
                    }

                    Object payStatusObj = appt.get("trangThaiHoaDon");
                    if (payStatusObj != null && !"DA_THANH_TOAN".equals(String.valueOf(payStatusObj))
                            && !"DA_HUY".equals(status) && !"TU_CHOI".equals(status)) {
                        unpaidInvoiceCount++;
                    }
                }
            }
        }

        consumeFlash(session, req);
        req.setAttribute("patient", patient);
        req.setAttribute("keyword", keyword);
        req.setAttribute("specialties", specialties != null ? specialties : Collections.emptyList());
        req.setAttribute("doctors", doctors != null ? doctors : Collections.emptyList());
        req.setAttribute("upcomingAppointments", upcomingAppointments);
        req.setAttribute("upcomingCount", upcomingCount);
        req.setAttribute("completedCount", completedCount);
        req.setAttribute("unpaidInvoiceCount", unpaidInvoiceCount);

        req.getRequestDispatcher("/WEB-INF/views/patient/dashboard.jsp").forward(req, resp);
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
