package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.model.ChuyenKhoa;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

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
 * Servlet quản lý Chuyên khoa, Dịch vụ & Bảng giá, Phân công Bác sĩ - Chuyên khoa (/admin/specialties, /admin/services).
 */
@WebServlet(urlPatterns = {"/admin/specialties", "/admin/services"})
public class AdminCatalogServlet extends HttpServlet {

    private final SchedulingDAO schedulingDAO = new SchedulingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        List<ChuyenKhoa> specialties = schedulingDAO.findAllChuyenKhoa();
        List<Map<String, Object>> services = schedulingDAO.findAllDichVuWithPrice();
        List<Map<String, Object>> doctors = schedulingDAO.findDoctorsByFilter(null, null);
        List<Map<String, Object>> doctorSpecialties = schedulingDAO.findAllDoctorSpecialtyMappings();

        consumeFlash(session, req);
        req.setAttribute("specialties", specialties != null ? specialties : Collections.emptyList());
        req.setAttribute("services", services != null ? services : Collections.emptyList());
        req.setAttribute("doctors", doctors != null ? doctors : Collections.emptyList());
        req.setAttribute("doctorSpecialties", doctorSpecialties != null ? doctorSpecialties : Collections.emptyList());

        req.getRequestDispatcher("/WEB-INF/views/admin/specialties.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String action = req.getParameter("action");
        if ("addSpecialty".equals(action)) {
            String ma = req.getParameter("maChuyenKhoa");
            String ten = req.getParameter("tenChuyenKhoa");
            String moTa = req.getParameter("moTa");
            if (ValidationUtil.isBlank(ma) || ValidationUtil.isBlank(ten)) {
                session.setAttribute("error", "Mã chuyên khoa và tên chuyên khoa không được để trống.");
            } else if (schedulingDAO.insertChuyenKhoa(ma.trim(), ten.trim(), moTa)) {
                session.setAttribute("message", "Đã thêm chuyên khoa thành công.");
            } else {
                session.setAttribute("error", "Không thể thêm chuyên khoa (có thể mã đã tồn tại).");
            }
        } else if ("addService".equals(action)) {
            String ma = req.getParameter("maDichVu");
            String ten = req.getParameter("tenDichVu");
            String moTa = req.getParameter("moTa");
            Integer thoiLuong = parseInt(req.getParameter("thoiLuongPhut"));
            BigDecimal donGia = parseBigDecimal(req.getParameter("donGia"));
            Long chuyenKhoaId = parseLong(req.getParameter("chuyenKhoaId"));

            if (ValidationUtil.isBlank(ma) || ValidationUtil.isBlank(ten)
                    || donGia == null || donGia.compareTo(BigDecimal.ZERO) < 0) {
                session.setAttribute("error", "Vui lòng nhập đầy đủ mã, tên dịch vụ và đơn giá hợp lệ.");
            } else {
                int duration = (thoiLuong != null && thoiLuong > 0) ? thoiLuong : 30;
                if (schedulingDAO.insertDichVuWithPrice(ma.trim(), ten.trim(), moTa, duration, donGia, chuyenKhoaId)) {
                    session.setAttribute("message", "Đã thêm dịch vụ và bảng giá thành công.");
                } else {
                    session.setAttribute("error", "Không thể thêm dịch vụ.");
                }
            }
        } else if ("updatePrice".equals(action)) {
            Long dichVuId = parseLong(req.getParameter("dichVuId"));
            BigDecimal newPrice = parseBigDecimal(req.getParameter("donGia"));
            if (newPrice == null) {
                newPrice = parseBigDecimal(req.getParameter("newPrice"));
            }
            if (dichVuId == null || newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
                session.setAttribute("error", "Dữ liệu cập nhật giá dịch vụ không hợp lệ.");
            } else if (schedulingDAO.updateDichVuPrice(dichVuId, newPrice)) {
                session.setAttribute("message", "Đã cập nhật giá dịch vụ thành công.");
            } else {
                session.setAttribute("error", "Không thể cập nhật giá dịch vụ.");
            }
        } else if ("assignDoctorSpecialty".equals(action)) {
            Long bacSiId = parseLong(req.getParameter("bacSiId"));
            Long chuyenKhoaId = parseLong(req.getParameter("chuyenKhoaId"));
            boolean laChuyenKhoaChinh = "true".equalsIgnoreCase(req.getParameter("laChuyenKhoaChinh"))
                    || "on".equalsIgnoreCase(req.getParameter("laChuyenKhoaChinh"));
            if (bacSiId == null || chuyenKhoaId == null) {
                session.setAttribute("error", "Vui lòng chọn bác sĩ và chuyên khoa.");
            } else if (schedulingDAO.assignDoctorSpecialty(bacSiId, chuyenKhoaId, laChuyenKhoaChinh)) {
                session.setAttribute("message", "Đã phân công chuyên khoa cho bác sĩ thành công.");
            } else {
                session.setAttribute("error", "Không thể phân công chuyên khoa cho bác sĩ.");
            }
        } else {
            session.setAttribute("error", "Hành động không hợp lệ.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/specialties");
    }

    private Long parseLong(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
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
