package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.dao.ClinicalDAO;
import com.apolloclinic.model.BenhNhan;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Hồ sơ bệnh án điện tử & đơn thuốc dành cho Bệnh nhân (/patient/medical-records, /patient/prescriptions).
 */
@WebServlet(urlPatterns = {"/patient/medical-records", "/patient/prescriptions"})
public class PatientMedicalRecordServlet extends HttpServlet {

    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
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
        BenhNhan patient = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        req.setAttribute("patient", patient);

        if (patient == null) {
            req.setAttribute("records", Collections.emptyList());
            req.getRequestDispatcher("/WEB-INF/views/patient/medical-records.jsp").forward(req, resp);
            return;
        }

        List<Map<String, Object>> records = clinicalDAO.findMedicalRecordsByPatient(patient.getBenhNhanId());
        req.setAttribute("records", records);

        Long selectedId = parseLong(req.getParameter("benhAnId"));
        if (selectedId == null && !records.isEmpty()) {
            selectedId = (Long) records.get(0).get("benhAnId");
        }

        if (selectedId != null) {
            Map<String, Object> detail = clinicalDAO.findMedicalRecordDetail(selectedId);
            // Security check: only allow patient to view their own medical record
            if (detail != null && patient.getBenhNhanId().equals(detail.get("benhNhanId"))) {
                clinicalDAO.logRecordView(selectedId, currentUser.getTaiKhoanId(), req.getRemoteAddr());
                req.setAttribute("selectedRecord", detail);
            }
        }

        req.getRequestDispatcher("/WEB-INF/views/patient/medical-records.jsp").forward(req, resp);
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
