package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.ClinicalDAO;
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
import java.util.List;
import java.util.Map;

/**
 * Tra cứu lịch sử bệnh án bệnh nhân dành cho Bác sĩ (/doctor/patient-history, /doctor/patients).
 */
@WebServlet(urlPatterns = {"/doctor/patient-history", "/doctor/patients"})
public class DoctorPatientHistoryServlet extends HttpServlet {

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

        String keyword = req.getParameter("keyword");
        List<Map<String, Object>> records = clinicalDAO.searchMedicalRecords(keyword);
        req.setAttribute("keyword", keyword);
        req.setAttribute("records", records);

        Long selectedId = parseLong(req.getParameter("benhAnId"));
        if (selectedId == null && !records.isEmpty()) {
            selectedId = (Long) records.get(0).get("benhAnId");
        }
        if (selectedId != null) {
            clinicalDAO.logRecordView(selectedId, currentUser.getTaiKhoanId(), req.getRemoteAddr());
            req.setAttribute("selectedRecord", clinicalDAO.findMedicalRecordDetail(selectedId));
        }

        req.getRequestDispatcher("/WEB-INF/views/doctor/patient-history.jsp").forward(req, resp);
    }

    private Long parseLong(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
