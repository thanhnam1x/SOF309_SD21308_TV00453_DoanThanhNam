package com.apolloclinic.dao.controller.admin;

import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.Role;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.model.ThongBao;
import com.apolloclinic.model.VaiTro;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servlet quản trị hệ thống (/admin/system) và trung tâm thông báo (/notifications).
 */
@WebServlet(urlPatterns = {"/admin/system"})
public class AdminSystemServlet extends HttpServlet {

    private final Module1SystemDAO module1SystemDAO = new Module1SystemDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        consumeFlash(session, req);
        String path = req.getServletPath();
        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);

        if ("/notifications".equals(path)) {
            List<ThongBao> thongBaoList = module1SystemDAO.findThongBaoByTaiKhoan(currentUser.getTaiKhoanId());
            int unreadCount = module1SystemDAO.countUnreadThongBao(currentUser.getTaiKhoanId());
            req.setAttribute("thongBaoList", thongBaoList);
            req.setAttribute("unreadCount", unreadCount);
            if (SessionUtil.getRole(session) == Role.ADMIN) {
                req.setAttribute("users", taiKhoanDAO.findAll());
            }
            req.getRequestDispatcher("/WEB-INF/views/common/notifications.jsp").forward(req, resp);
            return;
        }

        List<VaiTro> vaiTroList = module1SystemDAO.findAllVaiTro();
        Map<Long, Set<Long>> vaiTroQuyenMap = new HashMap<>();
        for (VaiTro vt : vaiTroList) {
            vaiTroQuyenMap.put(vt.getVaiTroId(), module1SystemDAO.findQuyenIdsByVaiTro(vt.getVaiTroId()));
        }

        req.setAttribute("vaiTroList", vaiTroList);
        req.setAttribute("quyenList", module1SystemDAO.findAllQuyen());
        req.setAttribute("vaiTroQuyenMap", vaiTroQuyenMap);
        req.setAttribute("danTocList", module1SystemDAO.findAllDanToc());
        req.setAttribute("tinhThanhList", module1SystemDAO.findAllTinhThanh());
        req.setAttribute("xaPhuongList", module1SystemDAO.findAllXaPhuong());
        req.setAttribute("cauHinhList", module1SystemDAO.findAllCauHinh());
        req.setAttribute("nhatKyList", module1SystemDAO.findRecentNhatKy(50));

        req.getRequestDispatcher("/WEB-INF/views/admin/system.jsp").forward(req, resp);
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
        String path = req.getServletPath();
        String action = req.getParameter("action");

        if ("/notifications".equals(path)) {
            handleNotificationsPost(req, resp, session, currentUser, action);
            return;
        }

        handleSystemPost(req, session, currentUser, action);
        resp.sendRedirect(req.getContextPath() + "/admin/system");
    }

    private void handleNotificationsPost(HttpServletRequest req, HttpServletResponse resp,
                                         HttpSession session, TaiKhoan currentUser, String action)
            throws IOException {
        if ("markRead".equals(action)) {
            Long thongBaoId = parseLong(req.getParameter("thongBaoId"));
            if (thongBaoId != null) {
                module1SystemDAO.markThongBaoRead(thongBaoId, currentUser.getTaiKhoanId());
            }
        } else if ("sendNotification".equals(action)) {
            if (SessionUtil.getRole(session) != Role.ADMIN) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ quản trị viên mới có quyền gửi thông báo.");
                return;
            }
            Long targetTaiKhoanId = parseLong(req.getParameter("taiKhoanId"));
            String tieuDe = req.getParameter("tieuDe");
            String noiDung = req.getParameter("noiDung");
            String loaiThongBao = req.getParameter("loaiThongBao");

            if (targetTaiKhoanId == null || ValidationUtil.isBlank(tieuDe) || ValidationUtil.isBlank(noiDung)) {
                session.setAttribute("flashError", "Vui lòng nhập đầy đủ người nhận, tiêu đề và nội dung thông báo.");
            } else {
                String loai = ValidationUtil.isNotBlank(loaiThongBao) ? loaiThongBao.trim() : "HE_THONG";
                boolean ok = module1SystemDAO.insertThongBao(targetTaiKhoanId, tieuDe.trim(), noiDung.trim(), loai);
                if (ok) {
                    module1SystemDAO.insertNhatKy(
                            currentUser.getTaiKhoanId(),
                            "GUI_THONG_BAO",
                            "thong_bao",
                            targetTaiKhoanId,
                            "Gửi thông báo '" + tieuDe.trim() + "' tới tài khoản #" + targetTaiKhoanId,
                            req.getRemoteAddr()
                    );
                    session.setAttribute("flashMessage", "Đã gửi thông báo thành công!");
                } else {
                    session.setAttribute("flashError", "Không thể gửi thông báo.");
                }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/notifications");
    }

    private void handleSystemPost(HttpServletRequest req, HttpSession session,
                                  TaiKhoan currentUser, String action) {
        if ("updateConfig".equals(action)) {
            String maCauHinh = req.getParameter("maCauHinh");
            String giaTri = req.getParameter("giaTri");
            if (ValidationUtil.isBlank(maCauHinh)) {
                session.setAttribute("flashError", "Thiếu mã cấu hình cần cập nhật.");
                return;
            }
            boolean ok = module1SystemDAO.updateCauHinh(maCauHinh.trim(), giaTri != null ? giaTri.trim() : "");
            if (ok) {
                module1SystemDAO.insertNhatKy(
                        currentUser.getTaiKhoanId(),
                        "CAP_NHAT_CAU_HINH",
                        "cau_hinh_he_thong",
                        parseLong(req.getParameter("cauHinhId")),
                        "Cập nhật cấu hình " + maCauHinh.trim(),
                        req.getRemoteAddr()
                );
                session.setAttribute("flashMessage", "Đã cập nhật cấu hình " + maCauHinh.trim() + ".");
            } else {
                session.setAttribute("flashError", "Không thể cập nhật cấu hình.");
            }
        } else if ("togglePermission".equals(action)) {
            Long vaiTroId = parseLong(req.getParameter("vaiTroId"));
            Long quyenId = parseLong(req.getParameter("quyenId"));
            if (vaiTroId == null || quyenId == null) {
                session.setAttribute("flashError", "Thiếu thông tin vai trò hoặc quyền.");
                return;
            }
            String grantParam = req.getParameter("grant");
            boolean grant = ValidationUtil.isNotBlank(grantParam)
                    ? Boolean.parseBoolean(grantParam.trim())
                    : !module1SystemDAO.findQuyenIdsByVaiTro(vaiTroId).contains(quyenId);

            boolean ok = module1SystemDAO.updateVaiTroQuyen(vaiTroId, quyenId, grant);
            if (ok) {
                module1SystemDAO.insertNhatKy(
                        currentUser.getTaiKhoanId(),
                        "CAP_NHAT_PHAN_QUYEN",
                        "vai_tro_quyen",
                        vaiTroId,
                        (grant ? "Cấp" : "Thu hồi") + " quyền #" + quyenId + " cho vai trò #" + vaiTroId,
                        req.getRemoteAddr()
                );
                session.setAttribute("flashMessage", "Đã cập nhật phân quyền thành công.");
            } else {
                session.setAttribute("flashError", "Không thể cập nhật phân quyền.");
            }
        } else if ("addDanToc".equals(action)) {
            String ma = req.getParameter("maDanToc");
            String ten = req.getParameter("tenDanToc");
            if (ValidationUtil.isBlank(ten)) {
                session.setAttribute("flashError", "Tên dân tộc không được để trống.");
                return;
            }
            boolean ok = module1SystemDAO.insertDanToc(
                    ValidationUtil.isNotBlank(ma) ? ma.trim() : null,
                    ten.trim()
            );
            if (ok) {
                module1SystemDAO.insertNhatKy(
                        currentUser.getTaiKhoanId(),
                        "THEM_DAN_TOC",
                        "dan_toc",
                        null,
                        "Thêm dân tộc: " + ten.trim(),
                        req.getRemoteAddr()
                );
                session.setAttribute("flashMessage", "Đã thêm dân tộc '" + ten.trim() + "'.");
            } else {
                session.setAttribute("flashError", "Không thể thêm dân tộc.");
            }
        } else if ("addTinhThanh".equals(action)) {
            String ma = req.getParameter("maDinhDanh");
            String ten = req.getParameter("tenTinhThanh");
            if (ValidationUtil.isBlank(ten)) {
                session.setAttribute("flashError", "Tên tỉnh/thành không được để trống.");
                return;
            }
            boolean ok = module1SystemDAO.insertTinhThanh(
                    ValidationUtil.isNotBlank(ma) ? ma.trim() : null,
                    ten.trim()
            );
            if (ok) {
                module1SystemDAO.insertNhatKy(
                        currentUser.getTaiKhoanId(),
                        "THEM_TINH_THANH",
                        "tinh_thanh",
                        null,
                        "Thêm tỉnh/thành: " + ten.trim(),
                        req.getRemoteAddr()
                );
                session.setAttribute("flashMessage", "Đã thêm tỉnh/thành '" + ten.trim() + "'.");
            } else {
                session.setAttribute("flashError", "Không thể thêm tỉnh/thành.");
            }
        } else if ("addXaPhuong".equals(action)) {
            Long tinhThanhId = parseLong(req.getParameter("tinhThanhId"));
            String ma = req.getParameter("maDinhDanh");
            String ten = req.getParameter("tenXaPhuong");
            if (tinhThanhId == null || ValidationUtil.isBlank(ten)) {
                session.setAttribute("flashError", "Vui lòng chọn tỉnh/thành và nhập tên xã/phường.");
                return;
            }
            boolean ok = module1SystemDAO.insertXaPhuong(
                    tinhThanhId,
                    ValidationUtil.isNotBlank(ma) ? ma.trim() : null,
                    ten.trim()
            );
            if (ok) {
                module1SystemDAO.insertNhatKy(
                        currentUser.getTaiKhoanId(),
                        "THEM_XA_PHUONG",
                        "xa_phuong",
                        tinhThanhId,
                        "Thêm xã/phường: " + ten.trim(),
                        req.getRemoteAddr()
                );
                session.setAttribute("flashMessage", "Đã thêm xã/phường '" + ten.trim() + "'.");
            } else {
                session.setAttribute("flashError", "Không thể thêm xã/phường.");
            }
        }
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
}
