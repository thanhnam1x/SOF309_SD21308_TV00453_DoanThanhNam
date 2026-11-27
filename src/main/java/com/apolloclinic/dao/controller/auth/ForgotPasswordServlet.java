package com.apolloclinic.dao.controller.auth;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * Servlet xử lý Quên mật khẩu (/auth/forgot-password) theo quy trình 2 bước (OTP demo).
 */
@WebServlet("/auth/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("step", "request");
        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("requestOtp".equals(action)) {
            handleRequestOtp(req, resp);
        } else if ("resetPassword".equals(action)) {
            handleResetPassword(req, resp);
        } else {
            req.setAttribute("step", "request");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
        }
    }

    private void handleRequestOtp(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String identifier = req.getParameter("identifier");
        if (ValidationUtil.isBlank(identifier)) {
            req.setAttribute("error", "Vui lòng nhập tên đăng nhập, email hoặc số điện thoại.");
            req.setAttribute("step", "request");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        TaiKhoan tk = taiKhoanDAO.findByIdentifier(identifier.trim());
        if (tk == null) {
            req.setAttribute("error", "Không tìm thấy tài khoản phù hợp với thông tin đã nhập.");
            req.setAttribute("step", "request");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        module1SystemDAO.createDatLaiMatKhau(tk.getTaiKhoanId(), otp, "RESET_PASSWORD");

        req.setAttribute("demoOtp", otp);
        req.setAttribute("message", "Mã OTP đặt lại mật khẩu đã được tạo (Demo OTP: " + otp + "). Mã có hiệu lực trong 15 phút.");
        req.setAttribute("step", "reset");
        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
    }

    private void handleResetPassword(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String otp = req.getParameter("otp");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(otp)
                || ValidationUtil.isBlank(newPassword)
                || ValidationUtil.isBlank(confirmPassword)) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ mã OTP, mật khẩu mới và xác nhận mật khẩu.");
            req.setAttribute("step", "reset");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        if (newPassword.length() < 6) {
            req.setAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            req.setAttribute("step", "reset");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            req.setAttribute("error", "Mật khẩu mới và mật khẩu xác nhận không khớp.");
            req.setAttribute("step", "reset");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        Long taiKhoanId = module1SystemDAO.findValidResetTaiKhoanId(otp.trim());
        if (taiKhoanId == null) {
            req.setAttribute("error", "Mã OTP không hợp lệ, đã được sử dụng hoặc đã hết hạn.");
            req.setAttribute("step", "reset");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        boolean updated = taiKhoanDAO.updatePassword(taiKhoanId, newPassword);
        if (!updated) {
            req.setAttribute("error", "Không thể đặt lại mật khẩu. Vui lòng thử lại sau.");
            req.setAttribute("step", "reset");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        module1SystemDAO.markResetTokenUsed(otp.trim());
        module1SystemDAO.insertNhatKy(
                taiKhoanId,
                "DAT_LAI_MAT_KHAU",
                "tai_khoan",
                taiKhoanId,
                "Đặt lại mật khẩu qua mã OTP",
                req.getRemoteAddr()
        );

        HttpSession session = req.getSession(true);
        session.setAttribute("flashMessage", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập bằng mật khẩu mới.");
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }
}
