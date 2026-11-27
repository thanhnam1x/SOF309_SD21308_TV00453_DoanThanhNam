<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Đổi mật khẩu | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="change-password" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Đổi mật khẩu</h3>
    <p class="text-muted mb-0">Cập nhật mật khẩu đăng nhập để bảo vệ tài khoản của bạn.</p>
</div>

<div class="card card-custom p-4" style="max-width: 600px;">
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

    <form action="${pageContext.request.contextPath}/auth/change-password" method="POST">
        <div class="mb-3">
            <label for="currentPassword" class="form-label fw-medium">Mật khẩu hiện tại <span class="text-danger">*</span></label>
            <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-key"></i></span>
                <input type="password" class="form-control" id="currentPassword" name="currentPassword"
                       placeholder="Nhập mật khẩu hiện tại" required>
            </div>
        </div>

        <div class="mb-3">
            <label for="newPassword" class="form-label fw-medium">Mật khẩu mới <span class="text-danger">*</span></label>
            <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-lock"></i></span>
                <input type="password" class="form-control" id="newPassword" name="newPassword"
                       placeholder="Tối thiểu 6 ký tự" minlength="6" data-strength-meter="true" required>
            </div>
        </div>

        <div class="mb-4">
            <label for="confirmPassword" class="form-label fw-medium">Xác nhận mật khẩu mới <span class="text-danger">*</span></label>
            <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-lock-fill"></i></span>
                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                       placeholder="Nhập lại mật khẩu mới" minlength="6" required>
            </div>
        </div>

        <button type="submit" class="btn btn-primary px-4">
            <i class="bi bi-shield-check me-2"></i>Lưu mật khẩu mới
        </button>
    </form>
</div>

<div class="card card-custom p-4 mt-4 border-danger border-opacity-25" style="max-width: 600px;">
    <h5 class="fw-bold text-danger mb-2"><i class="bi bi-laptop me-2"></i>Bảo mật phiên đăng nhập</h5>
    <p class="small text-muted mb-3">
        Nếu bạn nghi ngờ tài khoản đang được đăng nhập trên thiết bị lạ, hãy sử dụng tính năng bên dưới để đăng xuất ngay lập tức khỏi mọi trình duyệt và thiết bị.
    </p>
    <form action="${pageContext.request.contextPath}/auth/change-password" method="POST"
          data-confirm-title="Đăng xuất tất cả thiết bị"
          data-confirm="Bạn có chắc chắn muốn đăng xuất khỏi TẤT CẢ thiết bị (bao gồm cả thiết bị hiện tại)?">
        <input type="hidden" name="action" value="logoutAllDevices" />
        <button type="submit" class="btn btn-outline-danger btn-sm px-3">
            <i class="bi bi-box-arrow-right me-1"></i>Đăng xuất tất cả thiết bị
        </button>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
