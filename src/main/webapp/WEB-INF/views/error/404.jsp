<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="404 - Không tìm thấy trang | Apollo Clinic" />
    <jsp:param name="authCss" value="true" />
</jsp:include>
<body class="auth-page">
<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-12 col-sm-10 col-md-8 col-lg-6 col-xl-5">
            <div class="card border-0 shadow-lg rounded-4 p-4 p-md-5 text-center bg-white">
                <!-- Brand Header -->
                <div class="mb-4">
                    <div class="d-inline-block px-3 py-2 rounded-3 auth-logo-pill">
                        <div class="apollo-logo apollo-logo-sm">
                            <span class="apollo-logo-title">APOLLO CLINIC</span>
                            <span class="apollo-logo-tagline">HEALTH-CARE-TRUST</span>
                        </div>
                    </div>
                </div>

                <!-- Error Icon & Code -->
                <div class="my-3">
                    <div class="d-inline-flex align-items-center justify-content-center rounded-circle bg-warning bg-opacity-10 p-4 mb-3" style="width: 100px; height: 100px;">
                        <i class="bi bi-compass text-warning" style="font-size: 3rem;"></i>
                    </div>
                    <h1 class="display-3 fw-bold text-dark mb-1">404</h1>
                    <h4 class="fw-semibold text-secondary">Không tìm thấy trang</h4>
                </div>

                <!-- Friendly Message -->
                <p class="text-muted px-md-2 mb-4">
                    Rất tiếc, liên kết bạn vừa truy cập không tồn tại, đã bị đổi đường dẫn hoặc tạm thời không khả dụng trên hệ thống Apollo Clinic.
                </p>

                <!-- Actions -->
                <div class="d-flex flex-column flex-sm-row justify-content-center gap-2 mb-3">
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-primary px-4 py-2 fw-medium">
                        <i class="bi bi-house-door me-2"></i>Về trang chủ
                    </a>
                    <button type="button" onclick="window.history.back()" class="btn btn-outline-secondary px-4 py-2 fw-medium">
                        <i class="bi bi-arrow-left me-2"></i>Quay lại
                    </button>
                </div>

                <div class="pt-3 border-top text-muted small">
                    Hỗ trợ y tế khẩn cấp: <span class="fw-bold text-primary">1900 6868</span>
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
