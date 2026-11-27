package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.dao.ClinicalDAO;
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
 * Quản lý Danh mục Thuốc (thuoc) & Danh mục Chẩn đoán ICD-10 (chan_doan) cho Admin (/admin/medicines).
 */
@WebServlet("/admin/medicines")
public class AdminMedicineServlet extends HttpServlet {

    private final ClinicalDAO clinicalDAO = new ClinicalDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        consumeFlash(session, req);

        String keyword = req.getParameter("keyword");
        req.setAttribute("keyword", keyword);
        req.setAttribute("medicines", clinicalDAO.findAllMedicines(keyword, false));
        req.setAttribute("diagnoses", clinicalDAO.findAllDiagnoses());
        req.getRequestDispatcher("/WEB-INF/views/admin/medicines.jsp").forward(req, resp);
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
        if ("saveMedicine".equals(action)) {
            Long thuocId = parseLong(req.getParameter("thuocId"));
            boolean ok = clinicalDAO.saveMedicine(
                    thuocId,
                    req.getParameter("maThuoc"),
                    req.getParameter("tenThuoc"),
                    req.getParameter("hoatChat"),
                    req.getParameter("hamLuong"),
                    req.getParameter("donViTinh"),
                    req.getParameter("dangBaoChe"),
                    req.getParameter("huongDanBaoQuan"),
                    req.getParameter("trangThai")
            );
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã lưu thông tin thuốc thành công." : "Lưu thuốc thất bại (mã thuốc có thể đã tồn tại).");
            resp.sendRedirect(req.getContextPath() + "/admin/medicines");
            return;
        }

        if ("toggleMedicine".equals(action)) {
            Long thuocId = parseLong(req.getParameter("thuocId"));
            String newStatus = req.getParameter("trangThai");
            clinicalDAO.toggleMedicineStatus(thuocId, newStatus);
            session.setAttribute("message", "Đã cập nhật trạng thái thuốc.");
            resp.sendRedirect(req.getContextPath() + "/admin/medicines");
            return;
        }

        if ("saveDiagnosis".equals(action)) {
            Long chanDoanId = parseLong(req.getParameter("chanDoanId"));
            boolean ok = clinicalDAO.saveDiagnosisCatalog(
                    chanDoanId,
                    req.getParameter("maChanDoan"),
                    req.getParameter("tenChanDoan"),
                    req.getParameter("moTa")
            );
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã lưu mã chẩn đoán ICD-10 thành công." : "Lưu chẩn đoán thất bại.");
            resp.sendRedirect(req.getContextPath() + "/admin/medicines#tab-icd");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/admin/medicines");
    }

    private Long parseLong(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        if (session == null) return;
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
