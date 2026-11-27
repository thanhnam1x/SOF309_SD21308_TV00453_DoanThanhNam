package com.apolloclinic.dao.controller;

import com.apolloclinic.model.Role;
import com.apolloclinic.util.SessionUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet điều hướng trang chủ (/home) dựa theo trạng thái đăng nhập và vai trò.
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        Role role = SessionUtil.getRole(session);
        if (role != null) {
            resp.sendRedirect(req.getContextPath() + role.getAreaPrefix() + "dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard");
        }
    }
}
