package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.Role;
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
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Servlet quản lý Bác sĩ cho Quản trị viên (/admin/doctors).
 */
@WebServlet("/admin/doctors")
public class AdminDoctorServlet extends HttpServlet {

    private final BacSiDAO bacSiDAO = new BacSiDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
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

        req.setAttribute("doctors", bacSiDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/doctors.jsp").forward(req, resp);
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

        String tenDangNhap = req.getParameter("tenDangNhap");
        String email = req.getParameter("email");
        String soDienThoai = req.getParameter("soDienThoai");
        String matKhau = req.getParameter("matKhau");
        String hoTen = req.getParameter("hoTen");
        String hocVi = req.getParameter("hocVi");
        String soChungChiHanhNghe = req.getParameter("soChungChiHanhNghe");
        String kinhNghiemNamStr = req.getParameter("kinhNghiemNam");
        String giaKhamMacDinhStr = req.getParameter("giaKhamMacDinh");
        String gioiThieu = req.getParameter("gioiThieu");

        if (ValidationUtil.isBlank(tenDangNhap)
                || ValidationUtil.isBlank(matKhau)
                || ValidationUtil.isBlank(hoTen)) {
            session.setAttribute("flashError", "Vui lòng nhập đầy đủ Tên đăng nhập, Mật khẩu và Họ tên bác sĩ.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        if (matKhau.length() < 6) {
            session.setAttribute("flashError", "Mật khẩu bác sĩ phải có ít nhất 6 ký tự.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        if (ValidationUtil.isNotBlank(email) && !ValidationUtil.isEmail(email)) {
            session.setAttribute("flashError", "Email bác sĩ không đúng định dạng.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        if (taiKhoanDAO.existsByUsername(tenDangNhap.trim())) {
            session.setAttribute("flashError", "Tên đăng nhập '" + tenDangNhap.trim() + "' đã tồn tại.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        if (ValidationUtil.isNotBlank(email) && taiKhoanDAO.existsByEmail(email.trim())) {
            session.setAttribute("flashError", "Email '" + email.trim() + "' đã được sử dụng.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        if (ValidationUtil.isNotBlank(soDienThoai) && taiKhoanDAO.existsByPhone(soDienThoai.trim())) {
            session.setAttribute("flashError", "Số điện thoại '" + soDienThoai.trim() + "' đã được sử dụng.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        BigDecimal kinhNghiemNam = parseNonNegativeDecimal(kinhNghiemNamStr, BigDecimal.ZERO);
        BigDecimal giaKhamMacDinh = parseNonNegativeDecimal(giaKhamMacDinhStr, new BigDecimal("200000"));
        Long doctorRoleId = taiKhoanDAO.findVaiTroIdByRole(Role.DOCTOR);

        Long createdBacSiId = null;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                TaiKhoan tk = new TaiKhoan();
                tk.setVaiTroId(doctorRoleId);
                tk.setTenDangNhap(tenDangNhap.trim());
                tk.setEmail(trimToNull(email));
                tk.setSoDienThoai(trimToNull(soDienThoai));
                tk.setMatKhauHash(matKhau);
                tk.setTrangThai("HOAT_DONG");
                tk.setEmailDaXacThuc(false);
                tk.setSoDienThoaiDaXacThuc(false);
                tk.setSoLanDangNhapSai(0);

                Long taiKhoanId = taiKhoanDAO.insert(conn, tk);
                if (taiKhoanId == null) {
                    throw new SQLException("Không thể tạo tài khoản cho bác sĩ.");
                }

                BacSi bs = new BacSi();
                bs.setTaiKhoanId(taiKhoanId);
                bs.setMaBacSi(bacSiDAO.generateNextMaBacSi(conn));
                bs.setHoTen(hoTen.trim());
                bs.setEmailCongViec(trimToNull(email));
                bs.setSoDienThoai(trimToNull(soDienThoai));
                bs.setHocVi(trimToNull(hocVi));
                bs.setSoChungChiHanhNghe(trimToNull(soChungChiHanhNghe));
                bs.setKinhNghiemNam(kinhNghiemNam);
                bs.setGiaKhamMacDinh(giaKhamMacDinh);
                bs.setGioiThieu(trimToNull(gioiThieu));
                bs.setTrangThai("HOAT_DONG");

                createdBacSiId = bacSiDAO.insert(conn, bs);
                if (createdBacSiId == null) {
                    throw new SQLException("Không thể tạo hồ sơ bác sĩ.");
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("flashError", "Đã xảy ra lỗi khi thêm bác sĩ mới. Vui lòng thử lại.");
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
            return;
        }

        module1SystemDAO.insertNhatKy(
                currentUser.getTaiKhoanId(),
                "THEM_BAC_SI",
                "bac_si",
                createdBacSiId,
                "Thêm bác sĩ mới: " + hoTen.trim() + " (" + tenDangNhap.trim() + ")",
                req.getRemoteAddr()
        );
        session.setAttribute("flashMessage", "Thêm bác sĩ " + hoTen.trim() + " thành công!");
        resp.sendRedirect(req.getContextPath() + "/admin/doctors");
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
