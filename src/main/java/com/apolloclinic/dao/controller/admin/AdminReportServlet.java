package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.dao.ClinicalDAO;
import com.apolloclinic.dao.PaymentDAO;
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
import java.util.Map;

/**
 * Servlet Báo cáo Thống kê Doanh thu Viện phí cho Quản trị viên (/admin/reports).
 */
@WebServlet(urlPatterns = {"/admin/reports"})
public class AdminReportServlet extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ClinicalDAO clinicalDAO = new ClinicalDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate defaultFrom = today.withDayOfMonth(1);
        LocalDate defaultTo = today;

        String fromParam = req.getParameter("fromDate");
        String toParam = req.getParameter("toDate");

        LocalDate fromDate = parseDateOrDefault(fromParam, defaultFrom);
        LocalDate toDate = parseDateOrDefault(toParam, defaultTo);

        if (fromDate.isAfter(toDate)) {
            LocalDate temp = fromDate;
            fromDate = toDate;
            toDate = temp;
        }

        Map<String, Object> revenueSummary = paymentDAO.getRevenueSummary(fromDate, toDate);
        Map<String, Object> appointmentAnalytics = clinicalDAO.getAppointmentAnalytics(fromDate, toDate);

        consumeFlash(session, req);

        String format = req.getParameter("format");
        String accept = req.getHeader("Accept");
        if ("json".equalsIgnoreCase(format) || (accept != null && accept.contains("application/json"))) {
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write(gson.toJson(revenueSummary));
            return;
        }

        req.setAttribute("revenueSummary", revenueSummary);
        req.setAttribute("appointmentAnalytics", appointmentAnalytics);
        req.setAttribute("fromDate", fromDate.toString());
        req.setAttribute("toDate", toDate.toString());

        req.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(req, resp);
    }

    private LocalDate parseDateOrDefault(String val, LocalDate defaultDate) {
        if (ValidationUtil.isBlank(val)) {
            return defaultDate;
        }
        try {
            return LocalDate.parse(val.trim());
        } catch (DateTimeParseException e) {
            return defaultDate;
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
