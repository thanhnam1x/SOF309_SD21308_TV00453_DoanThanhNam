package com.apolloclinic.filter;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.AuthService;
import com.apolloclinic.util.SessionUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filter XÁC THỰC (Authentication):
 * Ủy quyền kiểm tra phiên hoạt động và khôi phục Remember-Me cookie cho {@link AuthService}.
 */
public class AuthenticationFilter implements Filter {

    private static final String DEFAULT_LOGIN_PATH = "/auth/login";
    private String loginPath = DEFAULT_LOGIN_PATH;

    private final AuthService authService = new AuthService();
    private final Module1SystemDAO systemDAO = new Module1SystemDAO();

    @Override
    public void init(FilterConfig filterConfig) {
        String configured = filterConfig.getInitParameter("loginPath");
        if (configured != null && !configured.isBlank()) {
            loginPath = configured.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Ngăn trình duyệt cache các trang đã đăng nhập để khi F5 luôn lấy đúng trạng thái mới nhất
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        if (SessionUtil.isLoggedIn(session)) {
            Object tokenObj = session.getAttribute(SessionUtil.SESSION_TOKEN);
            if (tokenObj instanceof String && !authService.isSessionActive((String) tokenObj)) {
                // Phiên đã bị thu hồi (ví dụ: Đăng xuất tất cả thiết bị từ trình duyệt khác)
                session.invalidate();
                authService.clearRememberMeCookie(req, resp);
                HttpSession fresh = req.getSession(true);
                fresh.setAttribute("flashMessage", "Phiên đăng nhập đã kết thúc do đăng xuất từ thiết bị khác.");
                resp.sendRedirect(req.getContextPath() + loginPath);
                return;
            }
            Object userObj = session.getAttribute(SessionUtil.CURRENT_USER);
            if (userObj instanceof TaiKhoan) {
                int unread = systemDAO.countUnreadThongBao(((TaiKhoan) userObj).getTaiKhoanId());
                req.setAttribute("unreadNotifCount", unread);
            }
            chain.doFilter(request, response);
            return;
        }

        // Thử khôi phục phiên từ Cookie Ghi nhớ đăng nhập (nếu có và còn hiệu lực trong CSDL)
        if (authService.tryRestoreSessionFromCookie(req, resp)) {
            Object userObj = session.getAttribute(SessionUtil.CURRENT_USER);
            if (userObj instanceof TaiKhoan) {
                int unread = systemDAO.countUnreadThongBao(((TaiKhoan) userObj).getTaiKhoanId());
                req.setAttribute("unreadNotifCount", unread);
            }
            chain.doFilter(request, response);
            return;
        }

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            String target = req.getRequestURI();
            if (req.getQueryString() != null) {
                target += "?" + req.getQueryString();
            }
            req.getSession(true).setAttribute(SessionUtil.REDIRECT_AFTER_LOGIN, target);
        }
        resp.sendRedirect(req.getContextPath() + loginPath);
    }

    @Override
    public void destroy() {
    }
}
