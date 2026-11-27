package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.model.BacSi;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Servlet quản lý Hồ sơ cá nhân Bác sĩ (/doctor/profile).
 */
@WebServlet("/doctor/profile")
public class DoctorProfileServlet extends HttpServlet {

    private final BacSiDAO bacSiDAO = new BacSiDAO();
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
        BacSi bs = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (bs != null) {
            session.setAttribute("currentDoctor", bs);
        }

        consumeFlash(session, req);
        req.setAttribute("bacSi", bs);
        req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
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
        BacSi bs = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (bs == null) {
            req.setAttribute("error", "Không tìm thấy hồ sơ bác sĩ cho tài khoản hiện tại.");
            req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
            return;
        }

        String hoTen = req.getParameter("hoTen");
        String ngaySinhStr = req.getParameter("ngaySinh");
        String gioiTinh = req.getParameter("gioiTinh");
        String emailCongViec = req.getParameter("emailCongViec");
        String soDienThoai = req.getParameter("soDienThoai");
        String soChungChiHanhNghe = req.getParameter("soChungChiHanhNghe");
        String hocVi = req.getParameter("hocVi");
        String kinhNghiemNamStr = req.getParameter("kinhNghiemNam");
        String gioiThieu = req.getParameter("gioiThieu");
        String giaKhamMacDinhStr = req.getParameter("giaKhamMacDinh");

        if (ValidationUtil.isBlank(hoTen)) {
            req.setAttribute("error", "Họ và tên bác sĩ không được để trống.");
            req.setAttribute("bacSi", bs);
            req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
            return;
        }

        LocalDate ngaySinh = null;
        if (ValidationUtil.isNotBlank(ngaySinhStr)) {
            try {
                ngaySinh = LocalDate.parse(ngaySinhStr.trim());
                if (ngaySinh.isAfter(LocalDate.now())) {
                    req.setAttribute("error", "Ngày sinh không được lớn hơn ngày hiện tại.");
                    req.setAttribute("bacSi", bs);
                    req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
                    return;
                }
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "Ngày sinh không hợp lệ.");
                req.setAttribute("bacSi", bs);
                req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
                return;
            }
        }

        String normalizedGender = null;
        if (ValidationUtil.isNotBlank(gioiTinh)) {
            normalizedGender = gioiTinh.trim().toUpperCase();
            if (!"NAM".equals(normalizedGender)
                    && !"NU".equals(normalizedGender)
                    && !"KHAC".equals(normalizedGender)
                    && !"KHONG_TIET_LO".equals(normalizedGender)) {
                req.setAttribute("error", "Giới tính không hợp lệ.");
                req.setAttribute("bacSi", bs);
                req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
                return;
            }
        }

        if (ValidationUtil.isNotBlank(emailCongViec) && !ValidationUtil.isEmail(emailCongViec)) {
            req.setAttribute("error", "Email công việc không đúng định dạng.");
            req.setAttribute("bacSi", bs);
            req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
            return;
        }

        BigDecimal kinhNghiemNam = parseNonNegativeDecimal(kinhNghiemNamStr,
                bs.getKinhNghiemNam() != null ? bs.getKinhNghiemNam() : BigDecimal.ZERO);
        BigDecimal giaKhamMacDinh = parseNonNegativeDecimal(giaKhamMacDinhStr,
                bs.getGiaKhamMacDinh() != null ? bs.getGiaKhamMacDinh() : BigDecimal.ZERO);

        bs.setHoTen(hoTen.trim());
        bs.setNgaySinh(ngaySinh);
        bs.setGioiTinh(normalizedGender);
        bs.setEmailCongViec(trimToNull(emailCongViec));
        bs.setSoDienThoai(trimToNull(soDienThoai));
        bs.setSoChungChiHanhNghe(trimToNull(soChungChiHanhNghe));
        bs.setHocVi(trimToNull(hocVi));
        bs.setKinhNghiemNam(kinhNghiemNam);
        bs.setGioiThieu(trimToNull(gioiThieu));
        bs.setGiaKhamMacDinh(giaKhamMacDinh);

        boolean updated = bacSiDAO.updateProfile(bs);
        if (updated) {
            BacSi refreshed = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
            session.setAttribute("currentDoctor", refreshed != null ? refreshed : bs);
            session.setAttribute("displayName", "BS. " + bs.getHoTen());
            module1SystemDAO.insertNhatKy(
                    currentUser.getTaiKhoanId(),
                    "CAP_NHAT_HO_SO_BAC_SI",
                    "bac_si",
                    bs.getBacSiId(),
                    "Cập nhật hồ sơ bác sĩ: " + bs.getHoTen(),
                    req.getRemoteAddr()
            );
            session.setAttribute("flashMessage", "Cập nhật hồ sơ bác sĩ thành công!");
            resp.sendRedirect(req.getContextPath() + "/doctor/profile");
            return;
        }

        req.setAttribute("error", "Không thể cập nhật hồ sơ bác sĩ. Vui lòng thử lại sau.");
        req.setAttribute("bacSi", bs);
        req.getRequestDispatcher("/WEB-INF/views/doctor/profile.jsp").forward(req, resp);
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

    private BigDecimal parseNonNegativeDecimal(String value, BigDecimal fallback) {
        if (ValidationUtil.isBlank(value)) {
            return fallback;
        }
        try {
            BigDecimal parsed = new BigDecimal(value.trim());
            return parsed.compareTo(BigDecimal.ZERO) >= 0 ? parsed : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String trimToNull(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        return value.trim();
    }
}
