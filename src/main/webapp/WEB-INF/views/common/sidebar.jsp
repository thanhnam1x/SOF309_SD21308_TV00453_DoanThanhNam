<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Sidebar điều hướng: Tự động hiển thị cố định trên PC/Tablet và dạng Offcanvas trượt trên Điện thoại --%>
<aside class="sidebar offcanvas-md offcanvas-start" tabindex="-1" id="appSidebar" aria-labelledby="appSidebarLabel">
    <div class="offcanvas-header d-md-none border-bottom mb-3 pb-2">
        <div class="offcanvas-title apollo-logo apollo-logo-sm align-items-start" id="appSidebarLabel">
            <span class="apollo-logo-title">APOLLO CLINIC</span>
            <span class="apollo-logo-tagline">HEALTH-CARE-TRUST</span>
        </div>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" data-bs-target="#appSidebar" aria-label="Đóng"></button>
    </div>

    <div class="mb-3 px-2">
        <small class="text-uppercase text-muted fw-bold" style="font-size: 0.75rem;">Menu chức năng</small>
    </div>

    <nav class="nav flex-column">
        <%-- Phân hệ ADMIN --%>
        <c:if test="${sessionScope.userRole == 'ADMIN'}">
            <a class="sidebar-link ${param.active == 'admin-dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-speedometer2"></i> Tổng quan
            </a>
            <a class="sidebar-link ${param.active == 'admin-appointments' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments">
                <i class="bi bi-calendar-check"></i> Quản lý lịch hẹn
            </a>
            <a class="sidebar-link ${param.active == 'admin-invoices' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/invoices">
                <i class="bi bi-receipt"></i> Quản lý hóa đơn
            </a>
            <a class="sidebar-link ${param.active == 'admin-reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/reports">
                <i class="bi bi-bar-chart-line"></i> Báo cáo doanh thu
            </a>
            <a class="sidebar-link ${param.active == 'admin-users' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/users">
                <i class="bi bi-people"></i> Quản lý tài khoản
            </a>
            <a class="sidebar-link ${param.active == 'admin-doctors' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/doctors">
                <i class="bi bi-person-badge"></i> Quản lý bác sĩ
            </a>
            <a class="sidebar-link ${param.active == 'admin-specialties' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/specialties">
                <i class="bi bi-grid"></i> Chuyên khoa &amp; Dịch vụ
            </a>
            <a class="sidebar-link ${param.active == 'admin-medicines' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/medicines">
                <i class="bi bi-capsule"></i> Danh mục thuốc
            </a>
            <a class="sidebar-link ${param.active == 'admin-system' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/system">
                <i class="bi bi-gear"></i> Quản trị hệ thống
            </a>
        </c:if>

        <%-- Phân hệ DOCTOR --%>
        <c:if test="${sessionScope.userRole == 'DOCTOR'}">
            <a class="sidebar-link ${param.active == 'doctor-dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/dashboard">
                <i class="bi bi-speedometer2"></i> Bảng điều khiển
            </a>
            <a class="sidebar-link ${param.active == 'doctor-queue' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/queue">
                <i class="bi bi-list-ol"></i> Hàng đợi khám bệnh
            </a>
            <a class="sidebar-link ${param.active == 'doctor-examination' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/examination">
                <i class="bi bi-clipboard2-pulse"></i> Phòng khám bệnh
            </a>
            <a class="sidebar-link ${param.active == 'doctor-schedule' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/schedule">
                <i class="bi bi-calendar3"></i> Lịch làm việc
            </a>
            <a class="sidebar-link ${param.active == 'doctor-patient-history' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/patient-history">
                <i class="bi bi-file-earmark-medical"></i> Tra cứu bệnh án
            </a>
            <a class="sidebar-link ${param.active == 'doctor-profile' ? 'active' : ''}" href="${pageContext.request.contextPath}/doctor/profile">
                <i class="bi bi-person-vcard"></i> Hồ sơ bác sĩ
            </a>
        </c:if>

        <%-- Phân hệ PATIENT --%>
        <c:if test="${sessionScope.userRole == 'PATIENT' or empty sessionScope.userRole}">
            <a class="sidebar-link ${param.active == 'patient-dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/dashboard">
                <i class="bi bi-house-door"></i> Trang chủ
            </a>
            <a class="sidebar-link ${param.active == 'patient-book' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/book-appointment">
                <i class="bi bi-calendar-plus"></i> Đặt lịch khám
            </a>
            <a class="sidebar-link ${param.active == 'patient-appointments' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/appointments">
                <i class="bi bi-calendar-event"></i> Lịch hẹn của tôi
            </a>
            <a class="sidebar-link text-nowrap ${param.active == 'patient-invoices' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/invoices">
                <i class="bi bi-receipt"></i> Hóa đơn viện phí
            </a>
            <a class="sidebar-link ${param.active == 'patient-records' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/medical-records">
                <i class="bi bi-journal-medical"></i> Hồ sơ bệnh án
            </a>
            <a class="sidebar-link ${param.active == 'patient-profile' ? 'active' : ''}" href="${pageContext.request.contextPath}/patient/profile">
                <i class="bi bi-person"></i> Thông tin cá nhân
            </a>
        </c:if>

        <%-- Tiện ích chung cho tài khoản đã đăng nhập --%>
        <c:if test="${not empty sessionScope.currentUser}">
            <hr class="my-2 opacity-25">
            <a class="sidebar-link ${param.active == 'notifications' ? 'active' : ''}" href="${pageContext.request.contextPath}/notifications">
                <i class="bi bi-bell"></i> Thông báo
                <c:if test="${not empty requestScope.unreadNotifCount and requestScope.unreadNotifCount > 0}">
                    <span class="badge bg-danger rounded-pill ms-auto">${requestScope.unreadNotifCount}</span>
                </c:if>
            </a>
            <a class="sidebar-link ${param.active == 'change-password' ? 'active' : ''}" href="${pageContext.request.contextPath}/auth/change-password">
                <i class="bi bi-shield-lock"></i> Đổi mật khẩu
            </a>
        </c:if>
    </nav>
</aside>
<main class="main-content">
