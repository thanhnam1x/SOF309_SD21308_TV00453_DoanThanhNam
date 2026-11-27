package com.apolloclinic.dao.controller.doctor;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.ClinicalService;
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
 * Phòng khám bệnh chuyên sâu (/doctor/examination):
 * Sinh hiệu, bệnh án, chẩn đoán ICD-10, kê đơn thuốc, chỉ định & trả kết quả xét nghiệm, chốt lượt khám.
 */
@WebServlet("/doctor/examination")
public class DoctorExaminationServlet extends HttpServlet {

    private final BacSiDAO bacSiDAO = new BacSiDAO();
    private final ClinicalService clinicalService = new ClinicalService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (!SessionUtil.isLoggedIn(session)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        consumeFlash(session, req);

        TaiKhoan currentUser = (TaiKhoan) session.getAttribute(SessionUtil.CURRENT_USER);
        BacSi doctor = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        req.setAttribute("doctor", doctor);

        List<Map<String, Object>> recentEncounters = (doctor != null)
                ? clinicalService.findRecentEncountersByDoctor(doctor.getBacSiId())
                : Collections.emptyList();
        req.setAttribute("recentEncounters", recentEncounters);

        Long benhAnId = parseLong(req.getParameter("benhAnId"));
        if (benhAnId == null && !recentEncounters.isEmpty()) {
            benhAnId = (Long) recentEncounters.get(0).get("benhAnId");
        }

        if (benhAnId != null) {
            Map<String, Object> record = clinicalService.findMedicalRecordDetail(benhAnId);
            req.setAttribute("record", record);
        }

        req.setAttribute("allDiagnoses", clinicalService.findAllDiagnoses());
        req.setAttribute("activeMedicines", clinicalService.findAllMedicines(null, true));

        req.getRequestDispatcher("/WEB-INF/views/doctor/examination.jsp").forward(req, resp);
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
        BacSi doctor = bacSiDAO.findByTaiKhoanId(currentUser.getTaiKhoanId());
        if (doctor == null) {
            session.setAttribute("error", "Không tìm thấy hồ sơ bác sĩ.");
            resp.sendRedirect(req.getContextPath() + "/doctor/examination");
            return;
        }

        String action = req.getParameter("action");
        Long benhAnId = parseLong(req.getParameter("benhAnId"));
        String redirectUrl = req.getContextPath() + "/doctor/examination"
                + (benhAnId != null ? ("?benhAnId=" + benhAnId) : "");

        if ("saveRecord".equals(action)) {
            boolean ok = clinicalService.saveMedicalRecord(
                    benhAnId,
                    req.getParameter("tienSuBenh"),
                    req.getParameter("tienSuDiUng"),
                    parseInt(req.getParameter("mach")),
                    parseDecimal(req.getParameter("nhietDo")),
                    req.getParameter("huyetAp"),
                    parseInt(req.getParameter("nhipTho")),
                    parseDecimal(req.getParameter("canNang")),
                    parseDecimal(req.getParameter("chieuCao")),
                    req.getParameter("trieuChung"),
                    req.getParameter("ketQuaKham"),
                    req.getParameter("huongDieuTri"),
                    req.getParameter("ghiChu"),
                    currentUser.getTaiKhoanId(),
                    req.getRemoteAddr()
            );
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã lưu thông tin sinh hiệu & bệnh án thành công." : "Lưu bệnh án thất bại.");
            resp.sendRedirect(redirectUrl);
            return;
        }

        if ("addDiagnosis".equals(action)) {
            Long chanDoanId = parseLong(req.getParameter("chanDoanId"));
            String loai = req.getParameter("loaiChanDoan");
            String ghiChu = req.getParameter("ghiChuChanDoan");
            boolean ok = clinicalService.addDiagnosisToRecord(benhAnId, chanDoanId, loai, ghiChu);
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã thêm chẩn đoán ICD-10 vào bệnh án." : "Vui lòng chọn mã chẩn đoán hợp lệ.");
            resp.sendRedirect(redirectUrl + "#diagnosisSection");
            return;
        }

        if ("removeDiagnosis".equals(action)) {
            Long chanDoanId = parseLong(req.getParameter("chanDoanId"));
            clinicalService.removeDiagnosisFromRecord(benhAnId, chanDoanId);
            session.setAttribute("message", "Đã xóa chẩn đoán khỏi bệnh án.");
            resp.sendRedirect(redirectUrl + "#diagnosisSection");
            return;
        }

        if ("addMedicine".equals(action)) {
            Long thuocId = parseLong(req.getParameter("thuocId"));
            BigDecimal soLuong = parseDecimal(req.getParameter("soLuong"));
            String lieuDung = req.getParameter("lieuDung");
            String tanSuat = req.getParameter("tanSuat");
            String duongDung = req.getParameter("duongDung");
            Integer soNgayDung = parseInt(req.getParameter("soNgayDung"));
            String huongDan = req.getParameter("huongDan");

            boolean ok = clinicalService.addPrescriptionItem(
                    benhAnId, doctor.getBacSiId(), thuocId, soLuong, lieuDung, tanSuat, duongDung, soNgayDung, huongDan);
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã thêm thuốc vào đơn thuốc." : "Vui lòng nhập đầy đủ thuốc, số lượng và liều dùng.");
            resp.sendRedirect(redirectUrl + "#prescriptionSection");
            return;
        }

        if ("removeMedicine".equals(action)) {
            Long itemId = parseLong(req.getParameter("chiTietDonThuocId"));
            clinicalService.removePrescriptionItem(itemId);
            session.setAttribute("message", "Đã xóa thuốc khỏi đơn.");
            resp.sendRedirect(redirectUrl + "#prescriptionSection");
            return;
        }

        if ("publishPrescription".equals(action)) {
            Long donThuocId = parseLong(req.getParameter("donThuocId"));
            String loiDan = req.getParameter("loiDan");
            boolean ok = clinicalService.updateAndPublishPrescription(donThuocId, loiDan, true);
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã phát hành đơn thuốc thành công." : "Không thể phát hành đơn thuốc.");
            resp.sendRedirect(redirectUrl + "#prescriptionSection");
            return;
        }

        if ("createLabOrder".equals(action)) {
            String tenXetNghiem = req.getParameter("tenXetNghiem");
            String moTa = req.getParameter("moTaXetNghiem");
            boolean ok = clinicalService.createLabOrder(benhAnId, doctor.getBacSiId(), tenXetNghiem, moTa);
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã tạo chỉ định xét nghiệm thành công." : "Vui lòng nhập tên xét nghiệm.");
            resp.sendRedirect(redirectUrl + "#labSection");
            return;
        }

        if ("cancelLabOrder".equals(action)) {
            Long chiDinhId = parseLong(req.getParameter("chiDinhId"));
            clinicalService.cancelLabOrder(chiDinhId);
            session.setAttribute("message", "Đã hủy chỉ định xét nghiệm.");
            resp.sendRedirect(redirectUrl + "#labSection");
            return;
        }

        if ("saveLabResult".equals(action)) {
            Long chiDinhId = parseLong(req.getParameter("chiDinhId"));
            String giaTri = req.getParameter("giaTri");
            String donVi = req.getParameter("donVi");
            String khoangThamChieu = req.getParameter("khoangThamChieu");
            String ketLuan = req.getParameter("ketLuan");
            String tepUrl = req.getParameter("tepDinhKemUrl");

            boolean ok = clinicalService.saveLabResult(
                    chiDinhId, giaTri, donVi, khoangThamChieu, ketLuan, tepUrl, currentUser.getTaiKhoanId());
            session.setAttribute(ok ? "message" : "error",
                    ok ? "Đã cập nhật kết quả xét nghiệm." : "Vui lòng nhập giá trị kết quả xét nghiệm.");
            resp.sendRedirect(redirectUrl + "#labSection");
            return;
        }

        if ("completeExam".equals(action)) {
            boolean ok = clinicalService.completeExamination(benhAnId, currentUser.getTaiKhoanId(), req.getRemoteAddr());
            if (ok) {
                session.setAttribute("message", "Đã hoàn tất lượt khám và chốt hồ sơ bệnh án!");
                resp.sendRedirect(req.getContextPath() + "/doctor/queue");
                return;
            }
            session.setAttribute("error", "Không thể hoàn tất lượt khám.");
            resp.sendRedirect(redirectUrl);
            return;
        }

        resp.sendRedirect(redirectUrl);
    }

    private Long parseLong(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseDecimal(String val) {
        if (ValidationUtil.isBlank(val)) return null;
        try {
            return new BigDecimal(val.trim());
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
