package com.apolloclinic.dao.controller.patient;

import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Servlet quản lý Hồ sơ cá nhân Bệnh nhân (/patient/profile).
 */
@WebServlet("/patient/profile")
public class PatientProfileServlet extends HttpServlet {

    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BenhNhan bn = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (bn != null) {
            session.setAttribute("currentPatient", bn);
        }

        consumeFlash(session, req);
        loadViewData(req, bn);
        req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BenhNhan bn = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (bn == null) {
            req.setAttribute("error", "Không tìm thấy hồ sơ bệnh nhân của tài khoản hiện tại.");
            loadViewData(req, null);
            req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
            return;
        }

        String hoTen = req.getParameter("hoTen");
        String ngaySinhStr = req.getParameter("ngaySinh");
        String gioiTinh = req.getParameter("gioiTinh");
        String danTocIdStr = req.getParameter("danTocId");
        String ngheNghiep = req.getParameter("ngheNghiep");
        String tinhThanhIdStr = req.getParameter("tinhThanhId");
        String xaPhuongIdStr = req.getParameter("xaPhuongId");
        String diaChiChiTiet = req.getParameter("diaChiChiTiet");
        String nguoiLienHeKhanCap = req.getParameter("nguoiLienHeKhanCap");
        String sdtNguoiLienHe = req.getParameter("sdtNguoiLienHe");
        String moiQuanHeNguoiLienHe = req.getParameter("moiQuanHeNguoiLienHe");

        if (ValidationUtil.isBlank(hoTen)) {
            req.setAttribute("error", "Họ và tên không được để trống.");
            loadViewData(req, bn);
            req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
            return;
        }

        LocalDate ngaySinh = bn.getNgaySinh();
        if (ValidationUtil.isNotBlank(ngaySinhStr)) {
            try {
                ngaySinh = LocalDate.parse(ngaySinhStr.trim());
                if (ngaySinh.isAfter(LocalDate.now())) {
                    req.setAttribute("error", "Ngày sinh không được lớn hơn ngày hiện tại.");
                    loadViewData(req, bn);
                    req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
                    return;
                }
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "Ngày sinh không hợp lệ.");
                loadViewData(req, bn);
                req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
                return;
            }
        }

        String normalizedGender = ValidationUtil.isNotBlank(gioiTinh)
                ? gioiTinh.trim().toUpperCase()
                : bn.getGioiTinh();
        if (!"NAM".equals(normalizedGender)
                && !"NU".equals(normalizedGender)
                && !"KHAC".equals(normalizedGender)
                && !"KHONG_TIET_LO".equals(normalizedGender)) {
            req.setAttribute("error", "Giới tính không hợp lệ.");
            loadViewData(req, bn);
            req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
            return;
        }

        if (ValidationUtil.isNotBlank(sdtNguoiLienHe) && !ValidationUtil.isPhoneNumber(sdtNguoiLienHe)) {
            req.setAttribute("error", "Số điện thoại người liên hệ không hợp lệ (10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09).");
            loadViewData(req, bn);
            req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
            return;
        }

        bn.setHoTen(hoTen.trim());
        bn.setNgaySinh(ngaySinh);
        bn.setGioiTinh(normalizedGender);
        bn.setDanTocId(parseInteger(danTocIdStr));
        bn.setNgheNghiep(trimToNull(ngheNghiep));
        bn.setTinhThanhId(parseLong(tinhThanhIdStr));
        bn.setXaPhuongId(parseLong(xaPhuongIdStr));
        bn.setDiaChiChiTiet(trimToNull(diaChiChiTiet));
        bn.setNguoiLienHeKhanCap(trimToNull(nguoiLienHeKhanCap));
        bn.setSdtNguoiLienHe(trimToNull(sdtNguoiLienHe));
        bn.setMoiQuanHeNguoiLienHe(trimToNull(moiQuanHeNguoiLienHe));

        boolean updated = benhNhanDAO.updateProfile(bn);
        if (updated) {
            BenhNhan refreshed = benhNhanDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
            session.setAttribute("currentPatient", refreshed != null ? refreshed : bn);
            session.setAttribute("displayName", bn.getHoTen());
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    "CAP_NHAT_HO_SO",
                    "benh_nhan",
                    bn.getBenhNhanId(),
                    "Cập nhật hồ sơ bệnh nhân: " + bn.getHoTen(),
                    req.getRemoteAddr()
            );
            session.setAttribute("flashMessage", "Cập nhật hồ sơ cá nhân thành công!");
            resp.sendRedirect(req.getContextPath() + "/patient/profile");
            return;
        }

        req.setAttribute("error", "Không thể cập nhật hồ sơ cá nhân. Vui lòng thử lại sau.");
        loadViewData(req, bn);
        req.getRequestDispatcher("/WEB-INF/views/patient/profile.jsp").forward(req, resp);
    }

    private void loadViewData(HttpServletRequest req, BenhNhan bn) {
        req.setAttribute("benhNhan", bn);
        req.setAttribute("danTocList", module1SystemDAO.findAllDanToc());
        req.setAttribute("tinhThanhList", module1SystemDAO.findAllTinhThanh());
        req.setAttribute("xaPhuongList", module1SystemDAO.findAllXaPhuong());
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        Object msg = session.getAttribute("flashMessage");
        if (msg != null) {
            req.setAttribute("message", msg);
            session.removeAttribute("flashMessage");
        }
        Object err = session.getAttribute("flashError");
        if (err != null) {
            req.setAttribute("error", err);
            session.removeAttribute("flashError");
        }
    }

    private Integer parseInteger(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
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

    private String trimToNull(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        return value.trim();
    }
}
