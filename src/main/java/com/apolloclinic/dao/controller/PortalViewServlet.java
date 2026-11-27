package com.apolloclinic.dao.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet điều hướng các trang giao diện cổng thông tin (Admin, Doctor, Patient)
 * tới các JSP tương ứng trong {@code /WEB-INF/views/}, đảm bảo sau khi đăng nhập
 * và điều hướng qua Sidebar hoạt động ngay mà không gặp lỗi 404.
 */
@WebServlet(urlPatterns = {
        "/admin/dashboard"
})
public class PortalViewServlet extends HttpServlet {

    private static final Map<String, String> ROUTE_TO_VIEW = new HashMap<>();

    static {
        // Admin views
        ROUTE_TO_VIEW.put("/admin/dashboard", "/WEB-INF/views/admin/dashboard.jsp");
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String servletPath = req.getServletPath();

        String directJsp = "/WEB-INF/views" + servletPath + ".jsp";
        if (getServletContext().getResource(directJsp) != null) {
            req.getRequestDispatcher(directJsp).forward(req, resp);
            return;
        }

        String mappedView = ROUTE_TO_VIEW.get(servletPath);
        if (mappedView != null) {
            req.getRequestDispatcher(mappedView).forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
