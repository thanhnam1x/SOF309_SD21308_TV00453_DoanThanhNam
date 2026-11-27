package com.apolloclinic.dao.controller.auth;

import com.apolloclinic.service.AuthService;
import com.apolloclinic.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet xử lý Đăng ký tài khoản bệnh nhân (/auth/register).
 * Ủy quyền kiểm tra dữ liệu và transaction nguyên tử (tai_khoan + benh_nhan) cho {@link AuthService}.
 */
@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        AuthService.AuthResult result = authService.registerPatient(
                req.getParameter("hoTen"),
                req.getParameter("tenDangNhap"),
                req.getParameter("soDienThoai"),
                req.getParameter("email"),
                req.getParameter("ngaySinh"),
                req.getParameter("gioiTinh"),
                req.getParameter("password"),
                req.getParameter("confirmPassword")
        );

        if (!result.isSuccess()) {
            req.setAttribute("error", result.getError());
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("flashMessage", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }
}
