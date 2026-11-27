package com.apolloclinic.dao.controller.auth;

import com.apolloclinic.model.Role;
import com.apolloclinic.service.AuthService;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet xử lý Đăng nhập (/auth/login).
 * Ủy quyền nghiệp vụ xác thực, tạo phiên và Remember-Me cho {@link AuthService}.
 */
@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (SessionUtil.isLoggedIn(session)) {
            Object tokenObj = session.getAttribute(SessionUtil.SESSION_TOKEN);
            if (!(tokenObj instanceof String) || authService.isSessionActive((String) tokenObj)) {
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }
            session.invalidate();
            session = null;
        }

        // Nếu chưa có HttpSession nhưng có Cookie Ghi nhớ đăng nhập hợp lệ -> tự động khôi phục phiên
        if (authService.tryRestoreSessionFromCookie(req, resp)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        String savedUsername = authService.getSavedUsernameFromCookie(req);
        if (ValidationUtil.isNotBlank(savedUsername)) {
            req.setAttribute("savedUsername", savedUsername);
            req.setAttribute("rememberChecked", true);
        }

        if (session != null) {
            Object flashMessage = session.getAttribute("flashMessage");
            if (flashMessage == null) {
                flashMessage = session.getAttribute("message");
            }
            if (flashMessage != null) {
                req.setAttribute("message", flashMessage);
                session.removeAttribute("flashMessage");
                session.removeAttribute("message");
            }
        }

        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String remember = req.getParameter("remember");
        boolean rememberMe = "on".equalsIgnoreCase(remember) || "true".equalsIgnoreCase(remember);

        AuthService.AuthResult result = authService.login(
                username, password, req.getRemoteAddr(), req.getHeader("User-Agent"));

        if (!result.isSuccess()) {
            req.setAttribute("error", result.getError());
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        authService.populateSession(session, result);
        authService.writeRememberMeCookies(req, resp, result.getSessionToken(), username, rememberMe);

        Role role = result.getRole();
        Object redirectObj = session.getAttribute(SessionUtil.REDIRECT_AFTER_LOGIN);
        if (redirectObj instanceof String) {
            session.removeAttribute(SessionUtil.REDIRECT_AFTER_LOGIN);
            String targetUrl = (String) redirectObj;
            String contextPath = req.getContextPath();
            String relativePath = targetUrl.startsWith(contextPath)
                    ? targetUrl.substring(contextPath.length())
                    : targetUrl;
            if (relativePath.startsWith(role.getAreaPrefix())) {
                resp.sendRedirect(targetUrl);
                return;
            }
        }

        switch (role) {
            case ADMIN:
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                break;
            case DOCTOR:
                resp.sendRedirect(req.getContextPath() + "/doctor/dashboard");
                break;
            case PATIENT:
            default:
                resp.sendRedirect(req.getContextPath() + "/patient/dashboard");
                break;
        }
    }
}
