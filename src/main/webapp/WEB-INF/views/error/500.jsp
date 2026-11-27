<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="500 - Lỗi máy chủ | Apollo Clinic" />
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
                    <div class="d-inline-flex align-items-center justify-content-center rounded-circle bg-danger bg-opacity-10 p-4 mb-3" style="width: 100px; height: 100px;">
                        <i class="bi bi-shield-exclamation text-danger" style="font-size: 3rem;"></i>
                    </div>
                    <h1 class="display-3 fw-bold text-dark mb-1">500</h1>
                    <h4 class="fw-semibold text-danger">Đã xảy ra sự cố hệ thống</h4>
                </div>

                <!-- Friendly Message -->
                <p class="text-muted px-md-2 mb-4">
                    Hệ thống đang gặp gián đoạn tạm thời khi xử lý yêu cầu của bạn. Đội ngũ kỹ thuật của Apollo Clinic đã được thông báo và đang tiến hành xử lý. Xin quý khách vui lòng thử lại sau ít phút.
                </p>

                <!-- Safe error reference (Safe display: status code & timestamp only, no stacktrace) -->
                <div class="alert alert-light border small text-muted text-start mb-4">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <i class="bi bi-info-circle text-primary"></i>
                        <span class="fw-semibold">Thông tin hỗ trợ kỹ thuật:</span>
                    </div>
                    <div>Mã trạng thái: <span class="badge bg-secondary">HTTP 500</span></div>
                    <div>Mã phiên: <span class="badge bg-light text-dark border"><%= session != null ? session.getId().substring(0, Math.min(8, session.getId().length())) : "N/A" %></span></div>
                    <div>Thời điểm: <span class="text-dark"><%= new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()) %></span></div>
                    <%
                        String serverName = request.getServerName();
                        boolean isLocal = "localhost".equalsIgnoreCase(serverName) || "127.0.0.1".equals(serverName);
                        if (isLocal && exception != null) {
                            Throwable root = exception;
                            while (root.getCause() != null) {
                                root = root.getCause();
                            }
                            String msg = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
                            msg = msg.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                    %>
                    <div class="mt-2 pt-2 border-top text-danger text-break">
                        <strong>Chi tiết (Local Dev):</strong> <%= msg %>
                    </div>
                    <% } %>
                </div>

                <!-- Actions -->
                <div class="d-flex flex-column flex-sm-row justify-content-center gap-2 mb-3">
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-primary px-4 py-2 fw-medium">
                        <i class="bi bi-house-door me-2"></i>Về trang chủ
                    </a>
                    <button type="button" onclick="window.location.reload()" class="btn btn-outline-secondary px-4 py-2 fw-medium">
                        <i class="bi bi-arrow-clockwise me-2"></i>Thử lại
                    </button>
                </div>

                <div class="pt-3 border-top text-muted small">
                    Tổng đài hỗ trợ 24/7: <span class="fw-bold text-primary">1900 6868</span>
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
