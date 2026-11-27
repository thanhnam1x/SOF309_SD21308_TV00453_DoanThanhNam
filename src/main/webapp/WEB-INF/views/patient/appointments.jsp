<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Lịch hẹn của tôi | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-appointments" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Lịch hẹn của tôi</h3>
        <p class="text-muted mb-0">Theo dõi trạng thái khám, thanh toán VietQR, đổi lịch hoặc hủy lịch hẹn.</p>
    </div>
    <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary">
        <i class="bi bi-calendar-plus me-2"></i>Đặt lịch mới
    </a>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
        <i class="bi bi-exclamation-circle me-2"></i>${error}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>
<c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle me-2"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="card card-custom">
    <div class="card-header bg-white py-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
        <span class="fw-bold text-dark"><i class="bi bi-calendar2-check text-primary me-2"></i>Danh sách lịch khám</span>
        <div class="input-group input-group-sm live-search-box">
            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
            <input type="text" class="form-control border-start-0" placeholder="Lọc theo mã lịch, bác sĩ, trạng thái..."
                   data-table-search="#patientAppointmentsTable">
        </div>
    </div>
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="patientAppointmentsTable">
                <thead class="table-light">
                    <tr>
                        <th>Mã lịch hẹn</th>
                        <th>Bác sĩ</th>
                        <th>Thời gian khám</th>
                        <th>Dịch vụ</th>
                        <th>Tổng tiền</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty appointments}">
                            <c:forEach var="lh" items="${appointments}">
                                <tr>
                                    <td class="fw-semibold text-primary">${lh.maLichHen}</td>
                                    <td>${not empty lh.tenBacSi ? lh.tenBacSi : 'BS. #' += lh.bacSiId}</td>
                                    <td>${lh.thoiGianBatDau != null ? lh.thoiGianBatDau : lh.ngayDat}</td>
                                    <td>
                                        <span class="small">${not empty lh.dichVuList ? lh.dichVuList : (not empty lh.danhSachDichVu ? lh.danhSachDichVu : (not empty lh.lyDoKham ? lh.lyDoKham : '-'))}</span>
                                    </td>
                                    <td class="fw-semibold text-nowrap">
                                        <fmt:formatNumber value="${lh.tongTien != null ? lh.tongTien : 0}" type="number" groupingUsed="true" /> đ
                                    </td>
                                    <td>
                                        <span class="badge ${lh.trangThai == 'HOAN_THANH' || lh.trangThai == 'DA_XAC_NHAN' ? 'bg-success' : lh.trangThai == 'DA_HUY' || lh.trangThai == 'TU_CHOI' ? 'bg-danger' : 'bg-warning text-dark'}">
                                            ${lh.trangThai}
                                        </span>
                                        <c:if test="${not empty lh.trangThaiHoaDon}">
                                            <div class="mt-1">
                                                <span class="badge ${lh.trangThaiHoaDon == 'DA_THANH_TOAN' ? 'bg-primary' : 'bg-secondary'} bg-opacity-75">
                                                    ${lh.trangThaiHoaDon == 'DA_THANH_TOAN' ? 'Đã thanh toán' : 'Chưa thanh toán'}
                                                </span>
                                            </div>
                                        </c:if>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <a href="${pageContext.request.contextPath}/patient/payment-qr?ma=${lh.maLichHen}"
                                           class="btn btn-sm btn-outline-primary me-1" title="Thanh toán / Chi tiết QR">
                                            <i class="bi bi-qr-code me-1"></i>QR
                                        </a>
                                        <c:if test="${lh.trangThai == 'CHO_XAC_NHAN' or lh.trangThai == 'DA_XAC_NHAN'}">
                                            <button type="button" class="btn btn-sm btn-outline-warning me-1"
                                                    data-bs-toggle="modal" data-bs-target="#rescheduleModal"
                                                    data-id="${lh.lichHenId}" data-code="${lh.maLichHen}">
                                                <i class="bi bi-calendar2-week me-1"></i>Đổi lịch
                                            </button>
                                            <form action="${pageContext.request.contextPath}/patient/appointments/cancel" method="POST" class="d-inline"
                                                  data-confirm-title="Xác nhận hủy lịch hẹn"
                                                  data-confirm="Bạn chắc chắn muốn hủy lịch hẹn ${lh.maLichHen}? Khung giờ sẽ được hoàn trả cho bệnh nhân khác.">
                                                <input type="hidden" name="lichHenId" value="${lh.lichHenId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger">
                                                    <i class="bi bi-x-circle me-1"></i>Hủy
                                                </button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="7">
                                    <div class="empty-state-box">
                                        <div class="empty-state-icon"><i class="bi bi-calendar-plus"></i></div>
                                        <h6 class="fw-bold text-dark mb-1">Bạn chưa có lịch hẹn nào</h6>
                                        <p class="small text-muted mb-3">Hãy đặt lịch khám trực tuyến để chủ động chọn bác sĩ và khung giờ mong muốn.</p>
                                        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary btn-sm px-3">
                                            <i class="bi bi-plus-lg me-1"></i>Đặt lịch khám ngay
                                        </a>
                                    </div>
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Modal Đổi lịch khám -->
<div class="modal fade" id="rescheduleModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/patient/appointments/reschedule" method="POST">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Đổi khung giờ lịch hẹn <span id="rescheduleMaLich" class="text-primary"></span></h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="lichHenId" id="rescheduleLichHenId">
                    <div class="mb-3">
                        <label for="newKhungGioId" class="form-label fw-medium">Chọn khung giờ mới <span class="text-danger">*</span></label>
                        <select class="form-select" id="newKhungGioId" name="newKhungGioId" required>
                            <option value="">-- Chọn khung giờ trống --</option>
                            <c:forEach var="slot" items="${availableSlots}">
                                <option value="${slot.khungGioId}">
                                    ${slot.tenBacSi} | ${slot.thoiGianBatDau} - ${slot.thoiGianKetThuc} (Còn ${slot.conTrong != null ? slot.conTrong : 1} chỗ)
                                </option>
                            </c:forEach>
                        </select>
                        <c:if test="${empty availableSlots}">
                            <small class="text-muted">Hiện chưa có khung giờ trống khả dụng để đổi.</small>
                        </c:if>
                    </div>
                    <div class="mb-3">
                        <label for="rescheduleLyDo" class="form-label fw-medium">Lý do đổi lịch</label>
                        <input type="text" class="form-control" id="rescheduleLyDo" name="lyDo"
                               placeholder="Ví dụ: Bận công tác đột xuất...">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary">Xác nhận đổi lịch</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    const rescheduleModal = document.getElementById('rescheduleModal');
    if (rescheduleModal) {
        rescheduleModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            document.getElementById('rescheduleLichHenId').value = button.getAttribute('data-id');
            document.getElementById('rescheduleMaLich').textContent = button.getAttribute('data-code');
        });
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
