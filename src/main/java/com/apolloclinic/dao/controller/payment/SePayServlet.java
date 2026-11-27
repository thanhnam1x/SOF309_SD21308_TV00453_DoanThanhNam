package com.apolloclinic.dao.controller.payment;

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
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet xử lý thanh toán SePay VietQR và Webhook (/patient/payment-qr, /api/sepay/webhook).
 * Ủy quyền xử lý thanh toán và đối soát webhook cho {@link PaymentService}.
 */
@WebServlet(urlPatterns = {"/patient/payment-qr", "/api/sepay/webhook"})
public class SePayServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/api/sepay/webhook".equals(req.getServletPath())) {
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write("{\"status\":\"ok\",\"endpoint\":\"sepay-webhook\"}");
            return;
        }

        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String maLichHen = req.getParameter("ma");
        Map<String, Object> paymentInfo = ValidationUtil.isNotBlank(maLichHen)
                ? paymentService.findPaymentInfoByMaLichHen(maLichHen.trim())
                : null;

        consumeFlash(session, req);
        req.setAttribute("maLichHen", maLichHen);
        req.setAttribute("paymentInfo", paymentInfo);
        req.setAttribute("bankBrand", paymentService.getBankBrand());
        req.setAttribute("bankAccountNumber", paymentService.getBankAccountNumber());
        req.setAttribute("bankAccountHolder", paymentService.getBankAccountHolder());
        if (paymentInfo != null) {
            BigDecimal amount = parseBigDecimal(String.valueOf(paymentInfo.get("phaiThanhToan")));
            String ma = String.valueOf(paymentInfo.get("maLichHen"));
            req.setAttribute("vietQrUrl", paymentService.buildVietQrUrl(amount, ma));
        }

        req.getRequestDispatcher("/WEB-INF/views/patient/payment-qr.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/api/sepay/webhook".equals(path)) {
            handleWebhook(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String action = req.getParameter("action");
        String maLichHen = req.getParameter("maLichHen");
        if (ValidationUtil.isBlank(maLichHen)) {
            maLichHen = req.getParameter("ma");
        }

        if ("simulateWebhook".equals(action) && ValidationUtil.isNotBlank(maLichHen)) {
            String trimmedMa = maLichHen.trim();
            BigDecimal amount = parseBigDecimal(req.getParameter("amount"));
            if (amount == null) {
                Map<String, Object> info = paymentService.findPaymentInfoByMaLichHen(trimmedMa);
                if (info != null && info.get("phaiThanhToan") instanceof BigDecimal) {
                    amount = (BigDecimal) info.get("phaiThanhToan");
                } else if (info != null && info.get("phaiThanhToan") != null) {
                    amount = parseBigDecimal(String.valueOf(info.get("phaiThanhToan")));
                }
            }
            if (amount == null) {
                amount = BigDecimal.ZERO;
            }

            String txRef = "SEPAY-DEMO-" + System.currentTimeMillis();
            Map<String, Object> res = paymentService.processSePayWebhook(trimmedMa, amount, txRef);
            if (res != null && Boolean.TRUE.equals(res.get("success"))) {
                session.setAttribute("message", "Xác nhận thanh toán SePay thành công! Lịch hẹn đã được xác nhận.");
            } else {
                String errMsg = (res != null && res.get("error") != null)
                        ? String.valueOf(res.get("error"))
                        : "Không thể xác nhận thanh toán.";
                session.setAttribute("error", errMsg);
            }
            resp.sendRedirect(req.getContextPath() + "/patient/payment-qr?ma="
                    + URLEncoder.encode(trimmedMa, StandardCharsets.UTF_8));
            return;
        }

        session.setAttribute("error", "Yêu cầu thanh toán không hợp lệ.");
        resp.sendRedirect(req.getContextPath() + "/patient/appointments");
    }

    private void handleWebhook(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        Map<String, Object> responseBody = new HashMap<>();

        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = req.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            if (sb.length() == 0) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                responseBody.put("success", false);
                responseBody.put("error", "Empty payload");
                resp.getWriter().write(gson.toJson(responseBody));
                return;
            }

            Map<String, Object> result = paymentService.processSePayWebhookPayload(sb.toString());
            boolean ok = result != null && Boolean.TRUE.equals(result.get("success"));
            resp.setStatus(HttpServletResponse.SC_OK);
            responseBody.put("success", ok);
            if (!ok && result != null && result.get("error") != null) {
                responseBody.put("message", result.get("error"));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_OK);
            responseBody.put("success", false);
            responseBody.put("error", e.getMessage());
        }

        resp.getWriter().write(gson.toJson(responseBody));
    }

    private BigDecimal parseBigDecimal(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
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
