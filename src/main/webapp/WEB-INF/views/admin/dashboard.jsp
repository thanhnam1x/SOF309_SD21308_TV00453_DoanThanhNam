<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Bảng điều khiển Quản trị | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-dashboard" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Tổng quan hệ thống</h3>
    <p class="text-muted">Báo cáo số liệu hoạt động phòng khám Apollo Clinic.</p>
</div>

<div class="row g-3 mb-4">
    <div class="col-sm-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/admin/users" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-medium mb-1">Tổng bệnh nhân</div>
                    <h3 class="fw-bold text-dark mb-0">${totalPatients != null ? totalPatients : 0}</h3>
                </div>
                <div class="rounded-3 bg-primary bg-opacity-10 text-primary d-inline-flex align-items-center justify-content-center" style="width:46px;height:46px;">
                    <i class="bi bi-people fs-4"></i>
                </div>
            </div>
        </a>
    </div>
    <div class="col-sm-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/admin/doctors" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-medium mb-1">Bác sĩ hoạt động</div>
                    <h3 class="fw-bold text-dark mb-0">${totalDoctors != null ? totalDoctors : 0}</h3>
                </div>
                <div class="rounded-3 bg-success bg-opacity-10 text-success d-inline-flex align-items-center justify-content-center" style="width:46px;height:46px;">
                    <i class="bi bi-person-badge fs-4"></i>
                </div>
            </div>
        </a>
    </div>
    <div class="col-sm-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/admin/appointments" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-medium mb-1">Lịch hẹn hôm nay</div>
                    <h3 class="fw-bold text-dark mb-0">${todayAppointments != null ? todayAppointments : 0}</h3>
                </div>
                <div class="rounded-3 bg-info bg-opacity-10 text-primary d-inline-flex align-items-center justify-content-center" style="width:46px;height:46px;">
                    <i class="bi bi-calendar-check fs-4"></i>
                </div>
            </div>
        </a>
    </div>
    <div class="col-sm-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/admin/reports" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <div class="text-muted small fw-medium mb-1">Doanh thu tháng</div>
                    <h3 class="fw-bold text-primary mb-0">
                        <fmt:formatNumber value="${monthlyRevenue != null ? monthlyRevenue : 0}" type="currency" currencySymbol="₫" />
                    </h3>
                </div>
                <div class="rounded-3 bg-warning bg-opacity-10 text-warning d-inline-flex align-items-center justify-content-center" style="width:46px;height:46px;">
                    <i class="bi bi-cash-coin fs-4"></i>
                </div>
            </div>
        </a>
    </div>
</div>

<div class="card card-custom">
    <div class="card-header bg-white py-3">
        <h5 class="fw-bold mb-0">Lịch hẹn mới nhất cần duyệt</h5>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Mã lịch</th>
                        <th>Bệnh nhân</th>
                        <th>Bác sĩ</th>
                        <th>Ngày đặt</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty recentAppointments}">
                            <c:forEach var="lh" items="${recentAppointments}">
                                <tr>
                                    <td class="fw-semibold">${lh.maLichHen}</td>
                                    <td>#${lh.benhNhanId}</td>
                                    <td>#${lh.bacSiId}</td>
                                    <td>${lh.ngayDat}</td>
                                    <td><span class="badge bg-warning text-dark">${lh.trangThai}</span></td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/admin/appointments" class="btn btn-sm btn-outline-primary">Xử lý</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="6" class="text-center text-muted py-4">Không có lịch hẹn mới nào.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
