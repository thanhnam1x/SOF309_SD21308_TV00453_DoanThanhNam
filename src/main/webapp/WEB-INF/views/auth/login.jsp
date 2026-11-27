<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="Đăng nhập | Apollo Clinic" />
    <jsp:param name="authCss" value="true" />
</jsp:include>
<body class="auth-page">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-12 col-md-10 col-lg-9 col-xl-8">
            <div class="card login-card">
                <div class="row g-0">
                    <!-- Left Brand Panel (UMC Care Soft Sky Style) -->
                    <div class="col-md-5 brand-panel p-4 p-md-5 d-flex flex-column justify-content-between">
                        <div>
                            <div class="apollo-logo apollo-logo-lg align-items-start mb-3 mb-md-4">
                                <span class="apollo-logo-title">APOLLO CLINIC</span>
                                <span class="apollo-logo-tagline">HEALTH-CARE-TRUST</span>
                            </div>
                            <p class="text-secondary fw-normal mb-4" style="line-height: 1.6;">
                                Hệ thống quản lý phòng khám đa khoa hiện đại, đặt lịch nhanh chóng &amp; chăm sóc tận tâm.
                            </p>
                            <div class="vstack gap-2 small text-primary fw-medium d-none d-md-flex">
                                <div><i class="bi bi-check-circle-fill me-2"></i>Đặt lịch khám nhanh 24/7</div>
                                <div><i class="bi bi-check-circle-fill me-2"></i>Thanh toán VietQR tự động</div>
                                <div><i class="bi bi-check-circle-fill me-2"></i>Bệnh án &amp; Đơn thuốc điện tử</div>
                            </div>
                        </div>
                        <div class="small text-muted d-none d-md-block">
                            &copy; 2026 Apollo Clinic
                        </div>
                    </div>

                    <!-- Right Login Form -->
                    <div class="col-md-7 p-4 p-md-5 bg-white">
                        <h3 class="fw-bold text-primary mb-1">Đăng nhập</h3>
                        <p class="text-muted mb-4">Vui lòng nhập thông tin tài khoản để tiếp tục</p>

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

                        <form action="${pageContext.request.contextPath}/auth/login" method="POST">
                            <div class="mb-3">
                                <label for="username" class="form-label fw-medium">Tên đăng nhập / Email / SĐT</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-person"></i></span>
                                    <input type="text" class="form-control" id="username" name="username" 
                                           value="${not empty param.username ? param.username : savedUsername}" placeholder="Nhập tên đăng nhập" required autofocus>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="password" class="form-label fw-medium">Mật khẩu</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-lock"></i></span>
                                    <input type="password" class="form-control" id="password" name="password" 
                                           placeholder="Nhập mật khẩu" required>
                                </div>
                            </div>

                            <div class="d-flex justify-content-between align-items-center mb-4">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" id="remember" name="remember" ${rememberChecked ? 'checked' : ''}>
                                    <label class="form-check-label small" for="remember">Ghi nhớ đăng nhập</label>
                                </div>
                                <a href="${pageContext.request.contextPath}/auth/forgot-password" class="small text-decoration-none">Quên mật khẩu?</a>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                                <i class="bi bi-box-arrow-in-right me-2"></i>Đăng nhập
                            </button>
                        </form>

                        <hr class="my-4">
                        <div class="text-center small">
                            Chưa có tài khoản bệnh nhân? 
                            <a href="${pageContext.request.contextPath}/auth/register" class="fw-semibold text-decoration-none">Đăng ký ngay</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp">
    <jsp:param name="hideFooter" value="true" />
</jsp:include>
</body>
</html>
