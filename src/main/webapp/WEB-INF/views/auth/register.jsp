<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="Đăng ký tài khoản | Apollo Clinic" />
    <jsp:param name="authCss" value="true" />
</jsp:include>
<body class="auth-page">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-12 col-md-10 col-lg-8 col-xl-7">
            <div class="card register-card p-4 p-md-5 bg-white">
                <div class="text-center mb-4">
                    <div class="d-inline-block px-4 py-2 rounded-3 mb-2 auth-logo-pill">
                        <div class="apollo-logo apollo-logo-lg">
                            <span class="apollo-logo-title">APOLLO CLINIC</span>
                            <span class="apollo-logo-tagline">HEALTH-CARE-TRUST</span>
                        </div>
                    </div>
                    <h3 class="fw-bold text-primary mt-2">Đăng ký tài khoản Bệnh nhân</h3>
                    <p class="text-muted">Tạo tài khoản để đặt lịch khám và theo dõi hồ sơ bệnh án trực tuyến</p>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-2"></i>${error}
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/auth/register" method="POST">
                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label for="hoTen" class="form-label fw-medium">Họ và tên <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="hoTen" name="hoTen" value="${param.hoTen}" required>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="tenDangNhap" class="form-label fw-medium">Tên đăng nhập <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="tenDangNhap" name="tenDangNhap" value="${param.tenDangNhap}" required>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="soDienThoai" class="form-label fw-medium">Số điện thoại <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" id="soDienThoai" name="soDienThoai" value="${param.soDienThoai}" required>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="email" class="form-label fw-medium">Email <span class="text-danger">*</span></label>
                            <input type="email" class="form-control" id="email" name="email" value="${param.email}" 
                                   placeholder="vidu@gmail.com"
                                   pattern="^[a-zA-Z0-9._%+\-]+@(gmail\.com|yahoo\.com(\.vn)?|outlook\.com(\.vn)?|hotmail\.com|live\.com|icloud\.com|proton\.me|protonmail\.com|fpt\.edu\.vn|apolloclinic\.vn)$"
                                   title="Vui lòng sử dụng địa chỉ email hợp lệ (@gmail.com, @outlook.com, @yahoo.com, @fpt.edu.vn...)"
                                   required>
                            <div id="emailFeedback" class="form-text text-danger d-none small mt-1"></div>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="ngaySinh" class="form-label fw-medium">Ngày sinh <span class="text-danger">*</span></label>
                            <input type="date" class="form-control" id="ngaySinh" name="ngaySinh" value="${param.ngaySinh}" required>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="gioiTinh" class="form-label fw-medium">Giới tính <span class="text-danger">*</span></label>
                            <select class="form-select" id="gioiTinh" name="gioiTinh" required>
                                <option value="">-- Chọn giới tính --</option>
                                <option value="NAM" ${param.gioiTinh == 'NAM' ? 'selected' : ''}>Nam</option>
                                <option value="NU" ${param.gioiTinh == 'NU' ? 'selected' : ''}>Nữ</option>
                                <option value="KHAC" ${param.gioiTinh == 'KHAC' ? 'selected' : ''}>Khác</option>
                            </select>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="password" class="form-label fw-medium">Mật khẩu <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" id="password" name="password" minlength="6" data-strength-meter="true" placeholder="Tối thiểu 6 ký tự" required>
                        </div>
                        <div class="col-12 col-md-6">
                            <label for="confirmPassword" class="form-label fw-medium">Xác nhận mật khẩu <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" minlength="6" placeholder="Nhập lại mật khẩu" required>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-primary w-100 py-2 mt-4 fw-semibold">
                        <i class="bi bi-person-plus me-2"></i>Đăng ký tài khoản
                    </button>
                </form>

                <hr class="my-4">
                <div class="text-center small">
                    Đã có tài khoản? 
                    <a href="${pageContext.request.contextPath}/auth/login" class="fw-semibold text-decoration-none">Đăng nhập tại đây</a>
                </div>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp">
    <jsp:param name="hideFooter" value="true" />
</jsp:include>
<script>
    const emailInput = document.getElementById('email');
    const emailFeedback = document.getElementById('emailFeedback');
    const commonMistakes = {
        'gmnail.com': 'gmail.com',
        'gmial.com': 'gmail.com',
        'gmaill.com': 'gmail.com',
        'gmai.com': 'gmail.com',
        'mnail.com': 'gmail.com',
        'yaho.com': 'yahoo.com',
        'outlok.com': 'outlook.com',
        'hotmial.com': 'hotmail.com'
    };

    if (emailInput && emailFeedback) {
        emailInput.addEventListener('input', function() {
            const val = this.value.trim().toLowerCase();
            const parts = val.split('@');
            if (parts.length === 2 && commonMistakes[parts[1]]) {
                const suggest = commonMistakes[parts[1]];
                emailFeedback.textContent = 'Tên miền "@' + parts[1] + '" bị gõ nhầm. Bạn có muốn đổi thành "@' + suggest + '"?';
                emailFeedback.classList.remove('d-none');
                this.setCustomValidity('Tên miền email không hợp lệ (gõ nhầm)');
            } else {
                emailFeedback.classList.add('d-none');
                this.setCustomValidity('');
            }
        });
    }
</script>
</body>
</html>
