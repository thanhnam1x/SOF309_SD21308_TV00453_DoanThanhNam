<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="Quên mật khẩu | Apollo Clinic" />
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
                            <p class="text-secondary fw-normal" style="line-height: 1.6;">
                                Khôi phục quyền truy cập tài khoản nhanh chóng và bảo mật qua mã xác thực OTP.
                            </p>
                        </div>
                        <div class="small text-muted d-none d-md-block">
                            &copy; 2026 Apollo Clinic
                        </div>
                    </div>

                    <!-- Right Forgot Password Form -->
                    <div class="col-md-7 p-4 p-md-5 bg-white">
                        <h3 class="fw-bold text-primary mb-1">Quên mật khẩu</h3>
                        <p class="text-muted mb-4">Thực hiện 2 bước để đặt lại mật khẩu mới</p>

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
                        <c:if test="${not empty demoOtp}">
                            <div class="alert alert-info alert-dismissible fade show" role="alert">
                                <i class="bi bi-key me-2"></i>Mã OTP (Demo): <strong class="fs-5">${demoOtp}</strong>
                                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                            </div>
                        </c:if>

                        <c:set var="showStep2" value="${not empty demoOtp or step == 'reset' or param.step == '2'}" />

                        <!-- Step 1: Request OTP -->
                        <div id="step1Box" class="${showStep2 ? 'd-none' : ''}">
                            <div class="d-flex align-items-center mb-3">
                                <span class="badge bg-primary rounded-pill me-2">Bước 1/2</span>
                                <span class="fw-semibold text-primary">Yêu cầu mã OTP</span>
                            </div>
                            <form action="${pageContext.request.contextPath}/auth/forgot-password" method="POST">
                                <input type="hidden" name="action" value="requestOtp">
                                <div class="mb-3">
                                    <label for="identifier" class="form-label fw-medium">Tên đăng nhập / Email / Số điện thoại</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light"><i class="bi bi-person-badge"></i></span>
                                        <input type="text" class="form-control" id="identifier" name="identifier"
                                               value="${param.identifier}" placeholder="Nhập tên đăng nhập, email hoặc SĐT" required>
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                                    <i class="bi bi-send me-2"></i>Gửi mã OTP
                                </button>
                            </form>
                            <div class="text-end mt-3">
                                <button type="button" class="btn btn-link btn-sm text-decoration-none p-0" onclick="toggleResetStep(true)">
                                    Đã có mã OTP? Đặt lại mật khẩu <i class="bi bi-arrow-right"></i>
                                </button>
                            </div>
                        </div>

                        <!-- Step 2: Verify OTP & Reset Password -->
                        <div id="step2Box" class="${showStep2 ? '' : 'd-none'}">
                            <div class="d-flex align-items-center mb-3">
                                <span class="badge bg-success rounded-pill me-2">Bước 2/2</span>
                                <span class="fw-semibold text-success">Xác nhận OTP &amp; Mật khẩu mới</span>
                            </div>
                            <form action="${pageContext.request.contextPath}/auth/forgot-password" method="POST">
                                <input type="hidden" name="action" value="resetPassword">
                                <div class="mb-3">
                                    <label for="otp" class="form-label fw-medium">Mã OTP (6 chữ số)</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light"><i class="bi bi-shield-lock"></i></span>
                                        <input type="text" class="form-control" id="otp" name="otp"
                                               value="${not empty demoOtp ? demoOtp : param.otp}" placeholder="Nhập mã OTP" required>
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label for="newPassword" class="form-label fw-medium">Mật khẩu mới</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light"><i class="bi bi-lock"></i></span>
                                        <input type="password" class="form-control" id="newPassword" name="newPassword"
                                               placeholder="Tối thiểu 6 ký tự" minlength="6" data-strength-meter="true" required>
                                    </div>
                                </div>
                                <div class="mb-4">
                                    <label for="confirmPassword" class="form-label fw-medium">Xác nhận mật khẩu mới</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light"><i class="bi bi-lock-fill"></i></span>
                                        <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                               placeholder="Nhập lại mật khẩu mới" minlength="6" required>
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-success w-100 py-2 fw-semibold">
                                    <i class="bi bi-check2-circle me-2"></i>Đặt lại mật khẩu
                                </button>
                            </form>
                            <div class="text-start mt-3">
                                <button type="button" class="btn btn-link btn-sm text-decoration-none p-0" onclick="toggleResetStep(false)">
                                    <i class="bi bi-arrow-left"></i> Quay lại bước yêu cầu OTP
                                </button>
                            </div>
                        </div>

                        <hr class="my-4">
                        <div class="text-center small">
                            Nhớ lại mật khẩu?
                            <a href="${pageContext.request.contextPath}/auth/login" class="fw-semibold text-decoration-none">Đăng nhập ngay</a>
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
<script>
    function toggleResetStep(toStep2) {
        document.getElementById('step1Box').classList.toggle('d-none', toStep2);
        document.getElementById('step2Box').classList.toggle('d-none', !toStep2);
    }
</script>
</body>
</html>
