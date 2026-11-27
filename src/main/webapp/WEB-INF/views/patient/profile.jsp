<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thông tin cá nhân | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-profile" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Hồ sơ cá nhân</h3>
    <p class="text-muted">Quản lý thông tin bệnh nhân và liên hệ khẩn cấp.</p>
</div>

<div class="card card-custom p-4" style="max-width: 850px;">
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

    <form action="${pageContext.request.contextPath}/patient/profile" method="POST">
        <div class="row g-3">
            <div class="col-md-6">
                <label class="form-label fw-medium">Mã bệnh nhân</label>
                <input type="text" class="form-control bg-light" value="${benhNhan.maBenhNhan}" readonly>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Họ và tên <span class="text-danger">*</span></label>
                <input type="text" class="form-control" name="hoTen" value="${benhNhan.hoTen}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Ngày sinh</label>
                <input type="date" class="form-control" name="ngaySinh" value="${benhNhan.ngaySinh}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Giới tính</label>
                <select class="form-select" name="gioiTinh">
                    <option value="NAM" ${benhNhan.gioiTinh == 'NAM' ? 'selected' : ''}>Nam</option>
                    <option value="NU" ${benhNhan.gioiTinh == 'NU' ? 'selected' : ''}>Nữ</option>
                    <option value="KHAC" ${benhNhan.gioiTinh == 'KHAC' ? 'selected' : ''}>Khác</option>
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Dân tộc</label>
                <select class="form-select" name="danTocId">
                    <option value="">-- Chọn dân tộc --</option>
                    <c:forEach var="dt" items="${danTocList}">
                        <option value="${dt.danTocId}" ${benhNhan.danTocId == dt.danTocId ? 'selected' : ''}>${dt.tenDanToc}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Nghề nghiệp</label>
                <input type="text" class="form-control" name="ngheNghiep" value="${benhNhan.ngheNghiep}">
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Tỉnh / Thành phố</label>
                <select class="form-select" id="tinhThanhId" name="tinhThanhId" onchange="filterXaPhuong()">
                    <option value="">-- Chọn Tỉnh / Thành phố --</option>
                    <c:forEach var="tt" items="${tinhThanhList}">
                        <option value="${tt.tinhThanhId}" ${benhNhan.tinhThanhId == tt.tinhThanhId ? 'selected' : ''}>${tt.tenTinhThanh}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-medium">Xã / Phường</label>
                <select class="form-select" id="xaPhuongId" name="xaPhuongId">
                    <option value="">-- Chọn Xã / Phường --</option>
                    <c:forEach var="xp" items="${xaPhuongList}">
                        <option value="${xp.xaPhuongId}" data-tinh-id="${xp.tinhThanhId}" ${benhNhan.xaPhuongId == xp.xaPhuongId ? 'selected' : ''}>${xp.tenXaPhuong}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-12">
                <label class="form-label fw-medium">Địa chỉ chi tiết</label>
                <input type="text" class="form-control" name="diaChiChiTiet" value="${benhNhan.diaChiChiTiet}">
            </div>

            <div class="col-12 mt-4">
                <h6 class="fw-bold text-primary border-bottom pb-2">Thông tin liên hệ khẩn cấp</h6>
            </div>

            <div class="col-md-4">
                <label class="form-label fw-medium">Người liên hệ</label>
                <input type="text" class="form-control" name="nguoiLienHeKhanCap" value="${benhNhan.nguoiLienHeKhanCap}">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Số điện thoại liên hệ</label>
                <input type="tel" class="form-control" name="sdtNguoiLienHe" value="${benhNhan.sdtNguoiLienHe}">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-medium">Mối quan hệ</label>
                <input type="text" class="form-control" name="moiQuanHeNguoiLienHe" value="${benhNhan.moiQuanHeNguoiLienHe}">
            </div>
        </div>

        <button type="submit" class="btn btn-primary mt-4 px-4">
            <i class="bi bi-save me-2"></i>Cập nhật hồ sơ
        </button>
    </form>
</div>

<script>
    function filterXaPhuong() {
        var tinhId = document.getElementById('tinhThanhId').value;
        var xaSelect = document.getElementById('xaPhuongId');
        var options = xaSelect.querySelectorAll('option[data-tinh-id]');
        options.forEach(function(opt) {
            var match = !tinhId || opt.getAttribute('data-tinh-id') === tinhId;
            opt.style.display = match ? '' : 'none';
            if (!match && opt.selected) {
                xaSelect.value = '';
            }
        });
    }
    document.addEventListener('DOMContentLoaded', filterXaPhuong);
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
