<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Lịch làm việc Bác sĩ | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-schedule" />
</jsp:include>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h3 class="fw-bold mb-1">Đăng ký &amp; Lịch làm việc</h3>
        <p class="text-muted mb-0">Quản lý ca làm việc và các khung giờ mở khám.</p>
    </div>
    <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#registerScheduleModal">
        <i class="bi bi-plus-lg me-2"></i>Đăng ký ca làm mới
    </button>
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

<div class="card card-custom mb-4">
    <div class="card-header bg-white py-3">
        <h5 class="fw-bold mb-0"><i class="bi bi-calendar3 text-primary me-2"></i>Danh sách Ca trực &amp; Đăng ký nghỉ</h5>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Ngày làm</th>
                        <th>Giờ bắt đầu</th>
                        <th>Giờ kết thúc</th>
                        <th>Ghi chú</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty schedules}">
                            <c:forEach var="llv" items="${schedules}">
                                <tr>
                                    <td class="fw-semibold">${llv.ngayLam}</td>
                                    <td>${llv.gioBatDau}</td>
                                    <td>${llv.gioKetThuc}</td>
                                    <td>${llv.ghiChu}</td>
                                    <td>
                                        <span class="badge ${llv.trangThai == 'DA_DUYET' ? 'bg-success' : (llv.trangThai == 'TU_CHOI' || llv.trangThai == 'HUY' ? 'bg-danger' : 'bg-warning text-dark')}">
                                            ${llv.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/doctor/schedule?ngayKham=${llv.ngayLam}"
                                           class="btn btn-sm btn-outline-primary py-0 px-2">Xem giờ</a>
                                        <c:if test="${llv.trangThai == 'DA_DUYET' || llv.trangThai == 'CHO_DUYET'}">
                                            <form action="${pageContext.request.contextPath}/doctor/schedule" method="POST" class="d-inline"
                                                  onsubmit="return confirm('Xác nhận đăng ký nghỉ ca trực ngày ${llv.ngayLam}? Các khung giờ còn trống sẽ bị khóa.');">
                                                <input type="hidden" name="action" value="requestLeave" />
                                                <input type="hidden" name="lichLamViecId" value="${llv.lichLamViecId}" />
                                                <input type="hidden" name="ngayKham" value="${selectedNgayKham}" />
                                                <input type="hidden" name="lyDo" value="Bác sĩ đăng ký nghỉ phép đột xuất" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger py-0 px-2">Xin nghỉ</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="6" class="text-center text-muted py-4">Chưa có lịch làm việc nào được đăng ký.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Quản lý Mở / Khóa từng khung giờ khám -->
<div class="card card-custom">
    <div class="card-header bg-white py-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
        <h5 class="fw-bold mb-0"><i class="bi bi-clock text-info me-2"></i>Quản lý Khung giờ khám (Mở / Khóa thủ công)</h5>
        <form action="${pageContext.request.contextPath}/doctor/schedule" method="GET" class="d-flex gap-2">
            <input type="date" class="form-control form-control-sm" name="ngayKham" value="${selectedNgayKham}" onchange="this.form.submit()" />
            <button type="submit" class="btn btn-sm btn-outline-primary">Xem</button>
        </form>
    </div>
    <div class="card-body">
        <c:choose>
            <c:when test="${not empty availableSlots}">
                <div class="row g-2">
                    <c:forEach var="slot" items="${availableSlots}">
                        <div class="col-6 col-md-4 col-lg-3">
                            <div class="border rounded p-2 d-flex justify-content-between align-items-center ${slot.trangThai == 'KHOA' ? 'bg-light opacity-75' : 'bg-white'}">
                                <div>
                                    <div class="fw-bold small">${slot.thoiGianBatDau} - ${slot.thoiGianKetThuc}</div>
                                    <small class="text-muted">Đã đặt: ${slot.daDat}/${slot.sucChua} • 
                                        <span class="${slot.trangThai == 'MO' ? 'text-success' : (slot.trangThai == 'KHOA' ? 'text-danger' : 'text-secondary')} fw-semibold">${slot.trangThai}</span>
                                    </small>
                                </div>
                                <c:if test="${slot.trangThai == 'MO' || slot.trangThai == 'KHOA'}">
                                    <form action="${pageContext.request.contextPath}/doctor/schedule" method="POST">
                                        <input type="hidden" name="action" value="toggleSlot" />
                                        <input type="hidden" name="khungGioId" value="${slot.khungGioId}" />
                                        <input type="hidden" name="ngayKham" value="${selectedNgayKham}" />
                                        <input type="hidden" name="trangThai" value="${slot.trangThai == 'MO' ? 'KHOA' : 'MO'}" />
                                        <button type="submit" class="btn btn-sm ${slot.trangThai == 'MO' ? 'btn-outline-danger' : 'btn-outline-success'} py-0 px-2"
                                                title="${slot.trangThai == 'MO' ? 'Khóa khung giờ này' : 'Mở lại khung giờ này'}">
                                            <i class="bi ${slot.trangThai == 'MO' ? 'bi-lock' : 'bi-unlock'}"></i>
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="text-center text-muted py-4 small">
                    Chưa có khung giờ khám nào được tạo cho ngày <strong>${selectedNgayKham}</strong>.
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- Modal Đăng ký ca làm -->
<div class="modal fade" id="registerScheduleModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/doctor/schedule" method="POST">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Đăng ký ca làm việc mới</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label fw-medium">Ngày làm việc <span class="text-danger">*</span></label>
                        <input type="date" class="form-control" name="ngayLam" required>
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-6">
                            <label class="form-label fw-medium">Giờ bắt đầu</label>
                            <input type="time" class="form-control" name="gioBatDau" value="08:00" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label fw-medium">Giờ kết thúc</label>
                            <input type="time" class="form-control" name="gioKetThuc" value="17:00" required>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-medium">Ghi chú</label>
                        <input type="text" class="form-control" name="ghiChu" placeholder="Ví dụ: Ca sáng / Ca chiều...">
                    </div>
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" name="autoApprove" value="true" id="autoApproveCheck">
                        <label class="form-check-label" for="autoApproveCheck">Tự động duyệt &amp; mở khung giờ 30 phút</label>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary">Gửi đăng ký</button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
