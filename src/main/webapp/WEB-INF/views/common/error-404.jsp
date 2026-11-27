<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="404 - Không tìm thấy trang | Apollo Clinic" />
    <jsp:param name="authCss" value="true" />
</jsp:include>
<body class="bg-light d-flex align-items-center justify-content-center min-vh-100 p-3">
    <div class="text-center p-4 p-md-5 bg-white rounded-4 shadow-sm w-100" style="max-width: 480px;">
        <i class="bi bi-exclamation-triangle text-warning" style="font-size: 4rem;"></i>
        <h1 class="display-4 fw-bold text-dark mt-3">404</h1>
        <h4 class="mb-3">Không tìm thấy trang</h4>
        <p class="text-muted mb-4">Đường dẫn bạn truy cập không tồn tại hoặc đã được di chuyển.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary px-4">
            <i class="bi bi-house-door me-2"></i>Quay về trang chủ
        </a>
    </div>
    <jsp:include page="/WEB-INF/views/layout/footer.jsp">
        <jsp:param name="hideFooter" value="true" />
    </jsp:include>
</body>
</html>
