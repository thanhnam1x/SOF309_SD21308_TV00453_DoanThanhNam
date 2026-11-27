package com.apolloclinic.dao.controller.admin;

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
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Servlet quản lý Hóa đơn, Thu tiền mặt tại quầy và Hoàn tiền cho Quản trị viên & Thu ngân
 * (/admin/invoices, /admin/invoices/pay-cash, /admin/invoices/refund).
 */
@WebServlet(urlPatterns = {
        "/admin/invoices",
        "/admin/invoices/pay-cash",
        "/admin/invoices/refund"
})
public class AdminInvoiceServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String path = req.getServletPath();
        String format = req.getParameter("format");
        String accept = req.getHeader("Accept");

        // Hỗ trợ API xem chi tiết hóa đơn qua modal AJAX nếu cần
        if ("/admin/invoices/detail".equals(path) || "detail".equals(req.getParameter("action"))) {
            Long hoaDonId = parseLong(req.getParameter("id") != null ? req.getParameter("id") : req.getParameter("hoaDonId"));
            Map<String, Object> detail = hoaDonId != null ? paymentService.findInvoiceDetailById(hoaDonId) : null;
            if ("json".equalsIgnoreCase(format) || (accept != null && accept.contains("application/json"))) {
                resp.setContentType("application/json; charset=UTF-8");
                resp.getWriter().write(gson.toJson(detail != null ? detail : Collections.emptyMap()));
                return;
            }
            req.setAttribute("invoice", detail);
            req.getRequestDispatcher("/WEB-INF/views/admin/invoice-detail.jsp").forward(req, resp);
            return;
        }

        String keyword = req.getParameter("keyword");
        String status = req.getParameter("status");

        List<Map<String, Object>> invoices = paymentService.findAllInvoices(keyword, status);
        List<Map<String, Object>> transactions = paymentService.findAllTransactions(keyword, null, null);
        List<Map<String, Object>> refunds = paymentService.findAllRefunds();

        consumeFlash(session, req);
        req.setAttribute("invoices", invoices != null ? invoices : Collections.emptyList());
        req.setAttribute("transactions", transactions != null ? transactions : Collections.emptyList());
        req.setAttribute("refunds", refunds != null ? refunds : Collections.emptyList());
        req.setAttribute("keyword", keyword != null ? keyword.trim() : "");
        req.setAttribute("status", status != null ? status.trim() : "");

        req.getRequestDispatcher("/WEB-INF/views/admin/invoices.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        Long currentUserId = currentUser != null ? currentUser.getTaiKhoanId() : null;

        String path = req.getServletPath();
        String action = req.getParameter("action");

        if ("/admin/invoices/pay-cash".equals(path) || "payCash".equalsIgnoreCase(action)) {
            handlePayCash(req, resp, session, currentUserId);
            return;
        }

        if ("/admin/invoices/refund".equals(path) || "refund".equalsIgnoreCase(action)) {
            handleRefund(req, resp, session, currentUserId);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/admin/invoices");
    }

    private void handlePayCash(HttpServletRequest req, HttpServletResponse resp,
                               HttpSession session, Long currentUserId)
            throws IOException {
        Long hoaDonId = parseLong(req.getParameter("hoaDonId"));
        BigDecimal soTien = parseBigDecimal(req.getParameter("soTien"));
        String ghiChu = req.getParameter("ghiChu");

        if (hoaDonId == null || soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            setFlashError(session, "Vui lòng chọn hóa đơn hợp lệ và nhập số tiền thanh toán lớn hơn 0.");
            resp.sendRedirect(req.getContextPath() + "/admin/invoices");
            return;
        }

        Map<String, Object> result = paymentService.payWithCash(hoaDonId, soTien, ghiChu, currentUserId);
        if (Boolean.TRUE.equals(result.get("success"))) {
            String msg = (String) result.getOrDefault("message", "Thu tiền mặt tại quầy thành công.");
            setFlashSuccess(session, msg);
        } else {
            String err = (String) result.getOrDefault("error", "Thu tiền mặt thất bại.");
            setFlashError(session, err);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/invoices");
    }

    private void handleRefund(HttpServletRequest req, HttpServletResponse resp,
                              HttpSession session, Long currentUserId)
            throws IOException {
        Long giaoDichId = parseLong(req.getParameter("giaoDichId"));
        BigDecimal soTien = parseBigDecimal(req.getParameter("soTien"));
        String lyDo = req.getParameter("lyDo");

        if (giaoDichId == null || soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            setFlashError(session, "Vui lòng chọn giao dịch hợp lệ và nhập số tiền hoàn lớn hơn 0.");
            resp.sendRedirect(req.getContextPath() + "/admin/invoices");
            return;
        }

        Map<String, Object> result = paymentService.requestRefund(giaoDichId, soTien, lyDo, currentUserId);
        if (Boolean.TRUE.equals(result.get("success"))) {
            String msg = (String) result.getOrDefault("message", "Xử lý hoàn tiền thành công.");
            setFlashSuccess(session, msg);
        } else {
            String err = (String) result.getOrDefault("error", "Xử lý hoàn tiền thất bại.");
            setFlashError(session, err);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/invoices");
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

    private BigDecimal parseBigDecimal(String val) {
        if (ValidationUtil.isBlank(val)) {
            return null;
        }
        try {
            String clean = val.trim().replaceAll("[,\\s]", "");
            return new BigDecimal(clean);
        } catch (Exception e) {
            return null;
        }
    }

    private void setFlashSuccess(HttpSession session, String message) {
        if (session != null) {
            session.setAttribute("flashMessage", message);
            session.setAttribute("message", message);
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
