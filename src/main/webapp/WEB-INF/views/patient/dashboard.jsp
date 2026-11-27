<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="Trang chủ Bệnh nhân | Apollo Clinic" />
</jsp:include>
<body>
    <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />
    <div class="app-wrapper">
        <jsp:include page="/WEB-INF/views/common/sidebar.jsp">
            <jsp:param name="active" value="patient-dashboard" />
        </jsp:include>

<style>
    .hero-banner {
        background: linear-gradient(135deg, #dcebff 0%, #edf5ff 55%, #ffffff 100%);
        border: 1px solid #c7dfff;
        border-radius: var(--border-radius-xl, 1.15rem);
        color: #1e293b;
    }
    .quick-action-card {
        border: 1px solid var(--border-color, #e2e8f0);
        border-radius: var(--border-radius-lg, 0.75rem);
        background: #ffffff;
        transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
        text-decoration: none;
        color: var(--text-main, #1e293b);
    }
    .quick-action-card:hover {
        transform: translateY(-3px);
        box-shadow: var(--shadow-md);
        border-color: var(--primary-color, #0ea5e9);
        color: var(--primary-dark, #0284c7);
    }
    .quick-action-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: 1.35rem;
    }
    .doctor-card {
        border: 1px solid var(--border-color, #e2e8f0);
        border-radius: var(--border-radius-lg, 0.75rem);
        background: #ffffff;
        transition: box-shadow 0.2s ease, transform 0.2s ease;
    }
    .doctor-card:hover {
        box-shadow: var(--shadow-md);
        transform: translateY(-2px);
    }
    .doctor-avatar {
        width: 52px;
        height: 52px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 1.05rem;
        font-weight: 700;
        flex-shrink: 0;
        letter-spacing: 0.03em;
    }
    .doctor-avatar-0 { background: #e0f2fe; color: #0284c7; }
    .doctor-avatar-1 { background: #dcfce7; color: #15803d; }
    .doctor-avatar-2 { background: #fef3c7; color: #b45309; }
</style>

<c:set var="patientDisplay" value="${not empty sessionScope.currentPatient && not empty sessionScope.currentPatient.hoTen ? sessionScope.currentPatient.hoTen : (not empty sessionScope.displayName ? sessionScope.displayName : (not empty sessionScope.currentUser.tenDangNhap ? sessionScope.currentUser.tenDangNhap : 'Quý khách'))}" />

<!-- Hero & Search Bar (UMC Care Soft Sky Style) -->
<div class="hero-banner p-4 p-md-4 mb-4 shadow-sm">
    <div class="row align-items-center g-4">
        <div class="col-lg-8">
            <span class="badge bg-primary bg-opacity-10 text-primary border border-primary border-opacity-25 mb-2 px-3 py-1 rounded-pill fw-semibold">
                <i class="bi bi-heart-pulse me-1"></i>Apollo Clinic Care Portal
            </span>
            <h2 class="fw-bold mb-2 text-primary">Xin chào, <c:out value="${patientDisplay}" />!</h2>
            <p class="mb-3 text-muted">Tìm kiếm bác sĩ, chuyên khoa và đặt lịch khám nhanh chóng chỉ trong vài bước.</p>

            <form action="${pageContext.request.contextPath}/patient/dashboard" method="GET" class="d-flex gap-2 bg-white p-2 rounded-3 shadow-sm border">
                <div class="input-group">
                    <span class="input-group-text bg-transparent border-0 text-primary">
                        <i class="bi bi-search"></i>
                    </span>
                    <input type="text" class="form-control border-0 shadow-none" name="keyword"
                           value="${param.keyword}" placeholder="Tìm bác sĩ theo tên, học vị hoặc chuyên khoa...">
                </div>
                <button type="submit" class="btn btn-primary px-4 fw-semibold flex-shrink-0">Tìm kiếm</button>
                <c:if test="${not empty param.keyword}">
                    <a href="${pageContext.request.contextPath}/patient/dashboard" class="btn btn-outline-secondary flex-shrink-0" title="Xóa bộ lọc">
                        <i class="bi bi-x-lg"></i>
                    </a>
                </c:if>
            </form>
        </div>
        <div class="col-lg-4 text-lg-end">
            <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary btn-lg fw-semibold shadow-sm px-4 mb-2">
                <i class="bi bi-calendar-plus me-2"></i>Đặt lịch khám ngay
            </a>
            <div class="small text-muted fw-medium">
                <i class="bi bi-clock text-primary me-1"></i>07:30 – 20:00 &nbsp;•&nbsp; <i class="bi bi-telephone text-primary me-1"></i>1900 1234
            </div>
        </div>
    </div>
</div>

<!-- 3 Clickable Quick Stats -->
<div class="row g-3 mb-4">
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/patient/appointments" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center">
                <div class="bg-primary bg-opacity-10 p-3 rounded-3 me-3">
                    <i class="bi bi-calendar-check fs-3 text-primary"></i>
                </div>
                <div>
                    <div class="text-muted small">Lịch hẹn sắp tới</div>
                    <h4 class="fw-bold mb-0">${upcomingCount != null ? upcomingCount : 0}</h4>
                </div>
                <i class="bi bi-chevron-right text-muted ms-auto"></i>
            </div>
        </a>
    </div>
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/patient/medical-records" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center">
                <div class="bg-success bg-opacity-10 p-3 rounded-3 me-3">
                    <i class="bi bi-file-medical fs-3 text-success"></i>
                </div>
                <div>
                    <div class="text-muted small">Lượt đã khám</div>
                    <h4 class="fw-bold mb-0">${completedCount != null ? completedCount : 0}</h4>
                </div>
                <i class="bi bi-chevron-right text-muted ms-auto"></i>
            </div>
        </a>
    </div>
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/patient/invoices" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center">
                <div class="bg-warning bg-opacity-10 p-3 rounded-3 me-3">
                    <i class="bi bi-receipt fs-3 text-warning"></i>
                </div>
                <div>
                    <div class="text-muted small">Hóa đơn chưa thanh toán</div>
                    <h4 class="fw-bold mb-0">${unpaidInvoiceCount != null ? unpaidInvoiceCount : 0}</h4>
                </div>
                <i class="bi bi-chevron-right text-muted ms-auto"></i>
            </div>
        </a>
    </div>
</div>

<!-- Compact 4-Shortcut Row (Nhường không gian cho Bác sĩ & Lịch hẹn) -->
<div class="row g-2 g-md-3 mb-4 row-cols-2 row-cols-md-4">
    <div class="col">
        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="quick-action-card d-flex align-items-center gap-2 p-2 px-3 h-100">
            <span class="quick-action-icon bg-primary bg-opacity-10 text-primary" style="width:36px;height:36px;font-size:1rem;"><i class="bi bi-calendar2-plus"></i></span>
            <span class="fw-semibold small text-truncate">Đặt lịch nhanh</span>
        </a>
    </div>
    <div class="col">
        <a href="${pageContext.request.contextPath}/patient/appointments" class="quick-action-card d-flex align-items-center gap-2 p-2 px-3 h-100">
            <span class="quick-action-icon bg-info bg-opacity-10 text-info" style="width:36px;height:36px;font-size:1rem;"><i class="bi bi-clock-history"></i></span>
            <span class="fw-semibold small text-truncate">Lịch hẹn của tôi</span>
        </a>
    </div>
    <div class="col">
        <a href="${pageContext.request.contextPath}/patient/medical-records" class="quick-action-card d-flex align-items-center gap-2 p-2 px-3 h-100">
            <span class="quick-action-icon bg-danger bg-opacity-10 text-danger" style="width:36px;height:36px;font-size:1rem;"><i class="bi bi-journal-medical"></i></span>
            <span class="fw-semibold small text-truncate">Hồ sơ bệnh án</span>
        </a>
    </div>
    <div class="col">
        <a href="${pageContext.request.contextPath}/patient/invoices" class="quick-action-card d-flex align-items-center gap-2 p-2 px-3 h-100">
            <span class="quick-action-icon bg-success bg-opacity-10 text-success" style="width:36px;height:36px;font-size:1rem;"><i class="bi bi-qr-code-scan"></i></span>
            <span class="fw-semibold small text-truncate">Thanh toán QR</span>
        </a>
    </div>
</div>

<!-- Bác sĩ tiêu biểu -->
<div class="mb-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h5 class="fw-bold mb-0">Bác sĩ tiêu biểu</h5>
            <c:if test="${not empty param.keyword}">
                <small class="text-muted">Kết quả tìm kiếm cho: "<strong>${param.keyword}</strong>"</small>
            </c:if>
        </div>
        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-sm btn-outline-primary">Xem tất cả</a>
    </div>

    <div class="row g-3">
        <c:choose>
            <c:when test="${not empty doctors}">
                <c:forEach var="bs" items="${doctors}" varStatus="st">
                    <c:set var="nameParts" value="${fn:split(fn:trim(bs.hoTen), ' ')}" />
                    <c:set var="lastNameInitial" value="${fn:length(nameParts) > 0 ? fn:substring(nameParts[fn:length(nameParts) - 1], 0, 1) : 'B'}" />
                    <c:set var="firstNameInitial" value="${fn:length(nameParts) > 1 ? fn:substring(nameParts[0], 0, 1) : 'S'}" />
                    <div class="col-md-6 col-xl-3">
                        <div class="doctor-card p-3 h-100 d-flex flex-column justify-content-between">
                            <div>
                                <div class="d-flex align-items-center gap-3 mb-3">
                                    <div class="doctor-avatar doctor-avatar-${st.index % 3}">
                                        ${fn:toUpperCase(firstNameInitial)}${fn:toUpperCase(lastNameInitial)}
                                    </div>
                                    <div class="min-w-0 flex-grow-1">
                                        <div class="d-flex align-items-center justify-content-between gap-1">
                                            <h6 class="fw-bold mb-0 text-truncate">${bs.hocVi} ${bs.hoTen}</h6>
                                        </div>
                                        <div class="text-primary small fw-medium text-truncate">
                                            ${not empty bs.danhSachChuyenKhoa ? bs.danhSachChuyenKhoa : 'Đa khoa'}
                                        </div>
                                        <span class="badge bg-success bg-opacity-10 text-success mt-1" style="font-size: 0.7rem;">
                                            <i class="bi bi-circle-fill me-1" style="font-size: 0.45rem;"></i>Sẵn sàng nhận lịch
                                        </span>
                                    </div>
                                </div>
                                <div class="d-flex justify-content-between text-muted small mb-3">
                                    <span><i class="bi bi-award me-1"></i>${bs.kinhNghiemNam != null ? bs.kinhNghiemNam : 0} năm KN</span>
                                    <span class="fw-semibold text-dark">
                                        <fmt:formatNumber value="${bs.giaKhamMacDinh != null ? bs.giaKhamMacDinh : 0}" type="number" groupingUsed="true" /> đ
                                    </span>
                                </div>
                            </div>
                            <a href="${pageContext.request.contextPath}/patient/book-appointment?bacSiId=${bs.bacSiId}"
                               class="btn btn-outline-primary btn-sm w-100 fw-semibold">
                                <i class="bi bi-calendar-plus me-1"></i>Đặt lịch
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="col-12">
                    <div class="card card-custom p-4 text-center text-muted">
                        Không tìm thấy bác sĩ phù hợp với từ khóa tìm kiếm.
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- Upcoming Appointments -->
<div class="card card-custom">
    <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <h5 class="fw-bold mb-0">Lịch hẹn sắp tới</h5>
        <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-sm btn-outline-primary">Xem tất cả</a>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Mã lịch</th>
                        <th>Bác sĩ</th>
                        <th>Chuyên khoa</th>
                        <th>Thời gian khám</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty upcomingAppointments}">
                            <c:forEach var="lh" items="${upcomingAppointments}">
                                <tr>
                                    <td class="fw-semibold text-primary">${lh.maLichHen}</td>
                                    <td>${lh.tenBacSi}</td>
                                    <td>${not empty lh.tenChuyenKhoa ? lh.tenChuyenKhoa : '-'}</td>
                                    <td>${lh.thoiGianBatDau != null ? lh.thoiGianBatDau : lh.ngayDat}</td>
                                    <td>
                                        <span class="badge ${lh.trangThai == 'DA_XAC_NHAN' ? 'bg-success' : lh.trangThai == 'CHO_XAC_NHAN' ? 'bg-warning text-dark' : 'bg-info text-dark'}">
                                            ${lh.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/patient/payment-qr?ma=${lh.maLichHen}"
                                           class="btn btn-sm btn-outline-primary">Chi tiết / QR</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="6">
                                    <div class="empty-state-box py-4">
                                        <div class="empty-state-icon"><i class="bi bi-calendar2-heart"></i></div>
                                        <div class="fw-semibold text-dark mb-1">Bạn chưa có lịch hẹn nào sắp tới</div>
                                        <p class="small text-muted mb-3">Đặt lịch khám trước giúp bạn tiết kiệm thời gian chờ đợi tại phòng khám.</p>
                                        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary btn-sm px-3">
                                            <i class="bi bi-calendar-plus me-1"></i>Đặt lịch khám ngay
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

        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
</body>
</html>
