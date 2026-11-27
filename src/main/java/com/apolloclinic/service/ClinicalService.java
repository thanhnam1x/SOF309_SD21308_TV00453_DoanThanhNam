package com.apolloclinic.service;

import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.dao.ClinicalDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service quản lý Lâm sàng & Khám bệnh:
 * - Chốt lượt khám (Transaction nguyên tử cho: lich_hen + benh_an + luot_kham + don_thuoc + hang_doi).
 * - Tiếp nhận hàng đợi, bắt đầu phiên khám, cập nhật bệnh án, chẩn đoán ICD-10, kê đơn và xét nghiệm.
 */
public class ClinicalService {

    private final ClinicalDAO clinicalDAO;

    public ClinicalService() {
        this(new ClinicalDAO());
    }

    public ClinicalService(ClinicalDAO clinicalDAO) {
        this.clinicalDAO = clinicalDAO;
    }

    /**
     * Hoàn tất lượt khám và chốt hồ sơ bệnh án trong một Transaction nguyên tử.
     * Cập nhật đồng thời:
     * 1) benh_an (ngay_cap_nhat = NOW())
     * 2) luot_kham (trang_thai = 'HOAN_THANH', thoi_gian_ket_thuc = NOW())
     * 3) hang_doi (trang_thai = 'DA_KHAM')
     * 4) lich_hen (trang_thai = 'HOAN_THANH') + ghi lich_su_lich_hen
     * 5) don_thuoc (phát hành đơn thuốc NHAP -> DA_PHAT_HANH)
     * 6) lich_su_benh_an (audit KHOA)
     */
    public boolean finishExamination(Long benhAnId, Long taiKhoanId, String clientIp) {
        if (benhAnId == null) {
            return false;
        }
        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Long luotKhamId;
                Long lichHenId;
                String oldAppointmentStatus;

                String findSql = "SELECT lk.luot_kham_id, lk.lich_hen_id, lh.trang_thai AS lh_trang_thai "
                        + "FROM benh_an ba "
                        + "JOIN luot_kham lk ON ba.luot_kham_id = lk.luot_kham_id "
                        + "JOIN lich_hen lh ON lk.lich_hen_id = lh.lich_hen_id "
                        + "WHERE ba.benh_an_id = ? FOR UPDATE";

                try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                    ps.setLong(1, benhAnId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        luotKhamId = rs.getLong("luot_kham_id");
                        lichHenId = rs.getLong("lich_hen_id");
                        oldAppointmentStatus = rs.getString("lh_trang_thai");
                    }
                }

                // 1. Touch benh_an timestamp within transaction
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE benh_an SET ngay_cap_nhat = NOW() WHERE benh_an_id = ?")) {
                    ps.setLong(1, benhAnId);
                    ps.executeUpdate();
                }

                // 2. Complete encounter (luot_kham)
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE luot_kham SET trang_thai = 'HOAN_THANH', thoi_gian_ket_thuc = NOW() WHERE luot_kham_id = ?")) {
                    ps.setLong(1, luotKhamId);
                    ps.executeUpdate();
                }

                // 3. Complete queue status (hang_doi)
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE hang_doi SET trang_thai = 'DA_KHAM' WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                // 4. Complete appointment status (lich_hen) & record appointment history
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE lich_hen SET trang_thai = 'HOAN_THANH' WHERE lich_hen_id = ?")) {
                    ps.setLong(1, lichHenId);
                    ps.executeUpdate();
                }

                if (!"HOAN_THANH".equals(oldAppointmentStatus)) {
                    String historySql = "INSERT INTO lich_su_lich_hen "
                            + "(lich_hen_id, trang_thai_cu, trang_thai_moi, hanh_dong, ly_do, nguoi_thuc_hien_id) "
                            + "VALUES (?, ?, 'HOAN_THANH', 'HOAN_THANH_KHAM', ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                        ps.setLong(1, lichHenId);
                        ps.setString(2, oldAppointmentStatus);
                        ps.setString(3, "Bác sĩ hoàn tất lượt khám và chốt hồ sơ bệnh án");
                        if (taiKhoanId != null) {
                            ps.setLong(4, taiKhoanId);
                        } else {
                            ps.setNull(4, Types.BIGINT);
                        }
                        ps.executeUpdate();
                    }
                }

                // 5. Publish any draft prescriptions (don_thuoc)
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE don_thuoc SET trang_thai = 'DA_PHAT_HANH' WHERE benh_an_id = ? AND trang_thai = 'NHAP'")) {
                    ps.setLong(1, benhAnId);
                    ps.executeUpdate();
                }

                // 6. Audit record lock (lich_su_benh_an)
                if (taiKhoanId != null) {
                    String auditSql = "INSERT INTO lich_su_benh_an "
                            + "(benh_an_id, tai_khoan_id, hanh_dong, noi_dung_thay_doi, dia_chi_ip) "
                            + "VALUES (?, ?, 'KHOA', ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(auditSql)) {
                        ps.setLong(1, benhAnId);
                        ps.setLong(2, taiKhoanId);
                        ps.setString(3, "{\"su_kien\":\"Hoan thanh luot kham va chot benh an\"}");
                        ps.setString(4, clientIp);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                e.printStackTrace();
                return false;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean completeExamination(Long benhAnId, Long taiKhoanId, String clientIp) {
        return finishExamination(benhAnId, taiKhoanId, clientIp);
    }

    public boolean checkInAppointment(Long lichHenId, LocalDate ngayKham) {
        return clinicalDAO.checkInAppointment(lichHenId, ngayKham != null ? ngayKham : LocalDate.now());
    }

    public boolean updateQueueStatus(Long hangDoiId, String newStatus) {
        return clinicalDAO.updateQueueStatus(hangDoiId, newStatus);
    }

    public Long startOrResumeExamination(Long lichHenId, Long bacSiId, Long taiKhoanId, String clientIp) {
        return clinicalDAO.startOrResumeExamination(lichHenId, bacSiId, taiKhoanId, clientIp);
    }

    public List<Map<String, Object>> findQueueByDoctorAndDate(Long bacSiId, LocalDate ngayKham) {
        return clinicalDAO.findQueueByDoctorAndDate(bacSiId, ngayKham);
    }

    public List<Map<String, Object>> findAppointmentsEligibleForCheckIn(Long bacSiId) {
        return clinicalDAO.findAppointmentsEligibleForCheckIn(bacSiId);
    }

    public List<Map<String, Object>> findRecentEncountersByDoctor(Long bacSiId) {
        return clinicalDAO.findRecentEncountersByDoctor(bacSiId);
    }

    public Map<String, Object> findMedicalRecordDetail(Long benhAnId) {
        return clinicalDAO.findMedicalRecordDetail(benhAnId);
    }

    public List<Map<String, Object>> findAllDiagnoses() {
        return clinicalDAO.findAllDiagnoses();
    }

    public List<Map<String, Object>> findAllMedicines(String keyword, boolean activeOnly) {
        return clinicalDAO.findAllMedicines(keyword, activeOnly);
    }

    public boolean saveMedicalRecord(Long benhAnId, String tienSuBenh, String tienSuDiUng,
                                     Integer mach, BigDecimal nhietDo, String huyetAp,
                                     Integer nhipTho, BigDecimal canNang, BigDecimal chieuCao,
                                     String trieuChung, String ketQuaKham, String huongDieuTri,
                                     String ghiChu, Long taiKhoanId, String clientIp) {
        return clinicalDAO.saveMedicalRecord(benhAnId, tienSuBenh, tienSuDiUng,
                mach, nhietDo, huyetAp, nhipTho, canNang, chieuCao,
                trieuChung, ketQuaKham, huongDieuTri, ghiChu, taiKhoanId, clientIp);
    }

    public boolean addDiagnosisToRecord(Long benhAnId, Long chanDoanId, String loaiChanDoan, String ghiChu) {
        return clinicalDAO.addDiagnosisToRecord(benhAnId, chanDoanId, loaiChanDoan, ghiChu);
    }

    public boolean removeDiagnosisFromRecord(Long benhAnId, Long chanDoanId) {
        return clinicalDAO.removeDiagnosisFromRecord(benhAnId, chanDoanId);
    }

    public boolean addPrescriptionItem(Long benhAnId, Long bacSiId, Long thuocId, BigDecimal soLuong,
                                       String lieuDung, String tanSuat, String duongDung,
                                       Integer soNgayDung, String huongDan) {
        return clinicalDAO.addPrescriptionItem(benhAnId, bacSiId, thuocId, soLuong,
                lieuDung, tanSuat, duongDung, soNgayDung, huongDan);
    }

    public boolean removePrescriptionItem(Long chiTietDonThuocId) {
        return clinicalDAO.removePrescriptionItem(chiTietDonThuocId);
    }

    public boolean updateAndPublishPrescription(Long donThuocId, String loiDan, boolean publish) {
        return clinicalDAO.updateAndPublishPrescription(donThuocId, loiDan, publish);
    }

    public boolean createLabOrder(Long benhAnId, Long bacSiId, String tenXetNghiem, String moTa) {
        return clinicalDAO.createLabOrder(benhAnId, bacSiId, tenXetNghiem, moTa);
    }

    public boolean cancelLabOrder(Long chiDinhId) {
        return clinicalDAO.cancelLabOrder(chiDinhId);
    }

    public boolean saveLabResult(Long chiDinhId, String giaTri, String donVi, String khoangThamChieu,
                                 String ketLuan, String tepDinhKemUrl, Long taiKhoanId) {
        return clinicalDAO.saveLabResult(chiDinhId, giaTri, donVi, khoangThamChieu,
                ketLuan, tepDinhKemUrl, taiKhoanId);
    }
}
