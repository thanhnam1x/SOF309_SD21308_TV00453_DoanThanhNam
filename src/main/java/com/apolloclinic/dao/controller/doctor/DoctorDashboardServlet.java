package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.ClinicalDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.SessionUtil;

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

/**
 * Bảng điều khiển Bác sĩ (/doctor/dashboard).
 */
@WebServlet("/doctor/dashboard")
public class DoctorDashboardServlet extends HttpServlet {

    private final BacSiDAO bacSiDAO = new BacSiDAO();
    private final ClinicalDAO clinicalDAO = new ClinicalDAO();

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
        req.setAttribute("doctor", doctor);

        if (doctor != null) {
            Map<String, Object> stats = clinicalDAO.getDoctorDashboardStats(doctor.getBacSiId());
            List<Map<String, Object>> queueItems = clinicalDAO.findQueueByDoctorAndDate(doctor.getBacSiId(), null);
            List<Map<String, Object>> recentEncounters = clinicalDAO.findRecentEncountersByDoctor(doctor.getBacSiId());
            req.setAttribute("stats", stats);
            req.setAttribute("queueItems", queueItems);
            req.setAttribute("recentEncounters", recentEncounters);
        } else {
            req.setAttribute("stats", Collections.emptyMap());
            req.setAttribute("queueItems", Collections.emptyList());
            req.setAttribute("recentEncounters", Collections.emptyList());
        }

        req.getRequestDispatcher("/WEB-INF/views/doctor/dashboard.jsp").forward(req, resp);
    }
}
