<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hồ sơ bác sĩ | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-profile" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Hồ sơ bác sĩ</h3>
    <p class="text-muted mb-0">Cập nhật thông tin chuyên môn, chứng chỉ hành nghề và liên hệ.</p>
</div>

<div class="card card-custom p-4" style="max-width: 900px;">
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

    <form action="${pageContext.request.contextPath}/doctor/profile" method="POST">
        <div class="row g-3">
            <div class="col-md-4">
                <label class="form-label fw-medium">Mã bác sĩ</label>
                <input type="text" class="form-control bg-light" name="maBacSi" value="${bacSi.maBacSi}" readonly>
            </div>
            <div class="col-md-8">
                <label class="form-label fw-medium">Họ và tên <span class="text-danger">*</span></label>
                <input type="text" class="form-control" name="hoTen" value="${bacSi.hoTen}" required>
            </div>

            <div class="col-md-4">
                <label class="form-label fw-medium">Ngày sinh</label>
                <input type="date" class="form-control" name="ngaySinh" value="${bacSi.ngaySinh}">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Giới tính</label>
                <select class="form-select" name="gioiTinh">
                    <option value="">-- Chọn giới tính --</option>
                    <option value="NAM" ${bacSi.gioiTinh == 'NAM' ? 'selected' : ''}>Nam</option>
                    <option value="NU" ${bacSi.gioiTinh == 'NU' ? 'selected' : ''}>Nữ</option>
                    <option value="KHAC" ${bacSi.gioiTinh == 'KHAC' ? 'selected' : ''}>Khác</option>
                    <option value="KHONG_TIET_LO" ${bacSi.gioiTinh == 'KHONG_TIET_LO' ? 'selected' : ''}>Không tiết lộ</option>
                </select>
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Số điện thoại</label>
                <input type="tel" class="form-control" name="soDienThoai" value="${bacSi.soDienThoai}">
            </div>

            <div class="col-md-6">
                <label class="form-label fw-medium">Email công việc</label>
                <input type="email" class="form-control" name="emailCongViec" value="${bacSi.emailCongViec}">
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Số chứng chỉ hành nghề</label>
                <input type="text" class="form-control" name="soChungChiHanhNghe" value="${bacSi.soChungChiHanhNghe}">
            </div>

            <div class="col-md-4">
                <label class="form-label fw-medium">Học vị</label>
                <input type="text" class="form-control" name="hocVi" value="${bacSi.hocVi}" placeholder="ThS. BS / TS. BS">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Số năm kinh nghiệm</label>
                <input type="number" step="0.5" min="0" class="form-control" name="kinhNghiemNam" value="${bacSi.kinhNghiemNam}">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Giá khám mặc định (VNĐ)</label>
                <input type="number" min="0" step="1000" class="form-control" name="giaKhamMacDinh" value="${bacSi.giaKhamMacDinh}">
            </div>

            <div class="col-12">
                <label class="form-label fw-medium">Giới thiệu chuyên môn</label>
                <textarea class="form-control" name="gioiThieu" rows="4" placeholder="Mô tả kinh nghiệm, chuyên khoa, quá trình công tác...">${bacSi.gioiThieu}</textarea>
            </div>
        </div>

        <button type="submit" class="btn btn-primary mt-4 px-4">
            <i class="bi bi-save me-2"></i>Cập nhật hồ sơ bác sĩ
        </button>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
