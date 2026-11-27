<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!-- Top Navbar -->
<nav class="navbar navbar-top sticky-top px-2 px-md-3">
    <div class="container-fluid">
        <div class="d-flex align-items-center gap-2">
            <!-- Nút mở Menu Sidebar trên điện thoại -->
            <button class="btn btn-light d-md-none border-0 p-2 text-primary bg-transparent" type="button" 
                    data-bs-toggle="offcanvas" data-bs-target="#appSidebar" aria-label="Mở menu">
                <i class="bi bi-list fs-4"></i>
            </button>
            <a class="navbar-brand m-0 py-0 apollo-logo apollo-logo-sm" href="${pageContext.request.contextPath}/home">
                <span class="apollo-logo-title">APOLLO CLINIC</span>
                <span class="apollo-logo-tagline">HEALTH-CARE-TRUST</span>
            </a>
        </div>
        
        <div class="d-flex align-items-center gap-2 gap-md-3">
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a href="${pageContext.request.contextPath}/notifications"
                       class="btn btn-light border border-primary-subtle bg-white bg-opacity-75 text-primary position-relative px-2 py-1 shadow-sm"
                       title="Thông báo">
                        <i class="bi bi-bell fs-5"></i>
                        <c:if test="${not empty requestScope.unreadNotifCount and requestScope.unreadNotifCount > 0}">
                            <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger" style="font-size: 0.65rem;">
                                ${requestScope.unreadNotifCount > 9 ? '9+' : requestScope.unreadNotifCount}
                            </span>
                        </c:if>
                    </a>
                    <div class="dropdown">
                        <button class="btn btn-light border border-primary-subtle bg-white bg-opacity-75 text-dark dropdown-toggle d-flex align-items-center gap-2 shadow-sm" type="button" data-bs-toggle="dropdown">
                            <i class="bi bi-person-circle fs-5 text-primary"></i>
                            <span class="d-none d-sm-inline fw-medium">${sessionScope.currentUser.tenDangNhap != null ? sessionScope.currentUser.tenDangNhap : 'Người dùng'}</span>
                            <span class="badge navbar-user-role">${sessionScope.userRole}</span>
                        </button>
                        <ul class="dropdown-menu dropdown-menu-end shadow-sm">
                            <li>
                                <c:choose>
                                    <c:when test="${sessionScope.userRole == 'ADMIN'}">
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/dashboard"><i class="bi bi-speedometer2 me-2"></i>Dashboard</a>
                                    </c:when>
                                    <c:when test="${sessionScope.userRole == 'DOCTOR'}">
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/doctor/dashboard"><i class="bi bi-speedometer2 me-2"></i>Bảng điều khiển</a>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/patient/profile"><i class="bi bi-person me-2"></i>Hồ sơ cá nhân</a>
                                    </c:otherwise>
                                </c:choose>
                            </li>
                            <li><a class="dropdown-item" href="${pageContext.request.contextPath}/notifications"><i class="bi bi-bell me-2"></i>Thông báo</a></li>
                            <li><a class="dropdown-item" href="${pageContext.request.contextPath}/auth/change-password"><i class="bi bi-shield-lock me-2"></i>Đổi mật khẩu</a></li>
                            <li><hr class="dropdown-divider"></li>
                            <li><a class="dropdown-item text-danger" href="${pageContext.request.contextPath}/auth/logout"><i class="bi bi-box-arrow-right me-2"></i>Đăng xuất</a></li>
                            <li>
                                <form action="${pageContext.request.contextPath}/auth/change-password" method="POST"
                                      data-confirm-title="Đăng xuất mọi thiết bị"
                                      data-confirm="Bạn có chắc chắn muốn thu hồi phiên đăng nhập trên TẤT CẢ các thiết bị đang mở?">
                                    <input type="hidden" name="action" value="logoutAllDevices" />
                                    <button type="submit" class="dropdown-item text-danger">
                                        <i class="bi bi-laptop me-2"></i>Đăng xuất tất cả thiết bị
                                    </button>
                                </form>
                            </li>
                        </ul>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/auth/login" class="btn btn-outline-primary btn-sm">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/auth/register" class="btn btn-primary btn-sm">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</nav>
