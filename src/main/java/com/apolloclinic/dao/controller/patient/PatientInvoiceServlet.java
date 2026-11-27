package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.PaymentService;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Servlet quản lý Hóa đơn & Biên lai viện phí cho Bệnh nhân
 * (/patient/invoices, /patient/invoices/detail).
 */
@WebServlet(urlPatterns = {
        "/patient/invoices",
        "/patient/invoices/detail"
})
public class PatientInvoiceServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();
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
        BenhNhan patient = (BenhNhan) session.getAttribute("currentPatient");
        if (patient == null && currentUser != null) {
            patient = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
            if (patient != null) {
                session.setAttribute("currentPatient", patient);
            }
        }

        String path = req.getServletPath();
        if ("/patient/invoices/detail".equals(path)) {
            handleInvoiceDetail(req, resp, session, patient);
            return;
        }

        handleInvoiceList(req, resp, session, patient);
    }

    private void handleInvoiceList(HttpServletRequest req, HttpServletResponse resp,
                                   HttpSession session, BenhNhan patient)
            throws ServletException, IOException {
        consumeFlash(session, req);

        List<Map<String, Object>> invoices = (patient != null)
                ? paymentService.findInvoicesByPatient(patient.getBenhNhanId())
                : Collections.emptyList();

        req.setAttribute("invoices", invoices != null ? invoices : Collections.emptyList());
        req.getRequestDispatcher("/WEB-INF/views/patient/invoices.jsp").forward(req, resp);
    }

    private void handleInvoiceDetail(HttpServletRequest req, HttpServletResponse resp,
                                     HttpSession session, BenhNhan patient)
            throws ServletException, IOException {
        consumeFlash(session, req);

        String idParam = req.getParameter("id");
        if (ValidationUtil.isBlank(idParam)) {
            idParam = req.getParameter("hoaDonId");
        }

        Long hoaDonId = parseLong(idParam);
        if (hoaDonId == null) {
            setFlashError(session, "Không tìm thấy mã hóa đơn hợp lệ.");
            resp.sendRedirect(req.getContextPath() + "/patient/invoices");
            return;
        }

        Map<String, Object> invoice = paymentService.findInvoiceDetailById(hoaDonId);
        if (invoice == null || invoice.isEmpty()) {
            setFlashError(session, "Hóa đơn #" + hoaDonId + " không tồn tại hoặc đã bị hủy.");
            resp.sendRedirect(req.getContextPath() + "/patient/invoices");
            return;
        }

        // Kiểm tra quyền sở hữu hóa đơn nếu là bệnh nhân
        if (patient != null && invoice.get("benhNhanId") != null) {
            Long invPatientId = parseLong(String.valueOf(invoice.get("benhNhanId")));
            if (invPatientId != null && !invPatientId.equals(patient.getBenhNhanId())) {
                setFlashError(session, "Bạn không có quyền truy cập vào hóa đơn này.");
                resp.sendRedirect(req.getContextPath() + "/patient/invoices");
                return;
            }
        }

        String format = req.getParameter("format");
        String accept = req.getHeader("Accept");
        if ("json".equalsIgnoreCase(format) || (accept != null && accept.contains("application/json"))) {
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write(gson.toJson(invoice));
            return;
        }

        req.setAttribute("invoice", invoice);
        req.getRequestDispatcher("/WEB-INF/views/patient/invoice-detail.jsp").forward(req, resp);
    }

    private Long parseLong(String val) {
        if (ValidationUtil.isBlank(val)) {
            return null;
        }
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setFlashError(HttpSession session, String message) {
        if (session != null) {
            session.setAttribute("flashError", message);
            session.setAttribute("error", message);
        }
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        if (session == null) {
            return;
        }
        Object msg = session.getAttribute("flashMessage");
        if (msg == null) {
            msg = session.getAttribute("message");
        }
        if (msg != null) {
            req.setAttribute("message", msg);
            session.removeAttribute("flashMessage");
            session.removeAttribute("message");
        }

        Object err = session.getAttribute("flashError");
        if (err == null) {
            err = session.getAttribute("error");
        }
        if (err != null) {
            req.setAttribute("error", err);
            session.removeAttribute("flashError");
            session.removeAttribute("error");
        }
    }
}
