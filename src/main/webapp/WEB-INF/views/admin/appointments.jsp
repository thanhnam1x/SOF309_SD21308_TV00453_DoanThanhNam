<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Lịch hẹn | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-appointments" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Điều phối Lịch hẹn &amp; Duyệt lịch Bác sĩ</h3>
    <p class="text-muted mb-0">Xác nhận lịch hẹn trực tuyến, tiếp nhận bệnh nhân và phê duyệt ca làm việc của bác sĩ.</p>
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

<!-- Card 1: Điều phối Lịch hẹn -->
<div class="card card-custom mb-4">
    <div class="card-header bg-white py-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
        <h5 class="fw-bold mb-0"><i class="bi bi-calendar-check text-primary me-2"></i>Danh sách Lịch hẹn toàn viện</h5>
        <div class="input-group input-group-sm live-search-box">
            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
            <input type="text" class="form-control border-start-0" placeholder="Lọc mã lịch, bệnh nhân, bác sĩ..."
                   data-table-search="#adminAppointmentsTable">
        </div>
    </div>
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="adminAppointmentsTable">
                <thead class="table-light">
                    <tr>
                        <th>Mã lịch</th>
                        <th>Bệnh nhân</th>
                        <th>Bác sĩ</th>
                        <th>Thời gian khám</th>
                        <th>Kênh đặt</th>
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
                                    <td>${not empty lh.tenBenhNhan ? lh.tenBenhNhan : '#' += lh.benhNhanId}</td>
                                    <td>${not empty lh.tenBacSi ? lh.tenBacSi : '#' += lh.bacSiId}</td>
                                    <td>${lh.thoiGianBatDau != null ? lh.thoiGianBatDau : lh.ngayDat}</td>
                                    <td><span class="badge bg-light text-dark border">${lh.kenhDat}</span></td>
                                    <td>
                                        <span class="badge ${lh.trangThai == 'DA_XAC_NHAN' || lh.trangThai == 'HOAN_THANH' ? 'bg-success' : lh.trangThai == 'DA_TIEP_NHAN' ? 'bg-primary' : lh.trangThai == 'TU_CHOI' || lh.trangThai == 'DA_HUY' ? 'bg-danger' : 'bg-warning text-dark'}">
                                            ${lh.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <form action="${pageContext.request.contextPath}/admin/appointments/update-status" method="POST" class="d-inline">
                                            <input type="hidden" name="lichHenId" value="${lh.lichHenId}">
                                            <button type="submit" name="trangThai" value="DA_XAC_NHAN" class="btn btn-sm btn-success">Duyệt</button>
                                            <button type="submit" name="trangThai" value="DA_TIEP_NHAN" class="btn btn-sm btn-primary">Tiếp nhận</button>
                                            <button type="submit" name="trangThai" value="TU_CHOI" class="btn btn-sm btn-outline-danger"
                                                    data-confirm-title="Từ chối lịch hẹn"
                                                    data-confirm="Bạn chắc chắn muốn từ chối lịch hẹn ${lh.maLichHen}?">Từ chối</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">Không có lịch hẹn nào cần điều phối.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Card 2: Duyệt lịch làm việc Bác sĩ -->
<div class="card card-custom">
    <div class="card-header bg-white py-3">
        <h5 class="fw-bold mb-0"><i class="bi bi-clock-history text-info me-2"></i>Duyệt lịch làm việc Bác sĩ</h5>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Bác sĩ</th>
                        <th>Ngày làm</th>
                        <th>Giờ bắt đầu</th>
                        <th>Giờ kết thúc</th>
                        <th>Số khung giờ</th>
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
                                    <td class="fw-semibold">${llv.tenBacSi}</td>
                                    <td>${llv.ngayLam}</td>
                                    <td>${llv.gioBatDau}</td>
                                    <td>${llv.gioKetThuc}</td>
                                    <td>${llv.soKhungGio != null ? llv.soKhungGio : 0}</td>
                                    <td>${llv.ghiChu}</td>
                                    <td>
                                        <span class="badge ${llv.trangThai == 'DA_DUYET' ? 'bg-success' : llv.trangThai == 'TU_CHOI' ? 'bg-danger' : 'bg-warning text-dark'}">
                                            ${llv.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <c:if test="${llv.trangThai == 'CHO_DUYET'}">
                                            <form action="${pageContext.request.contextPath}/admin/schedules/approve" method="POST" class="d-inline">
                                                <input type="hidden" name="lichLamViecId" value="${llv.lichLamViecId}">
                                                <button type="submit" class="btn btn-sm btn-success">
                                                    <i class="bi bi-check2-circle me-1"></i>Duyệt &amp; Sinh slot
                                                </button>
                                            </form>
                                        </c:if>
                                        <c:if test="${llv.trangThai == 'DA_DUYET'}">
                                            <span class="text-success small fw-semibold"><i class="bi bi-check-all me-1"></i>Đã mở slot</span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="8" class="text-center text-muted py-4">Chưa có lịch làm việc nào được đăng ký.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
