<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Bác sĩ | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-doctors" />
</jsp:include>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h3 class="fw-bold mb-1">Quản lý Bác sĩ</h3>
        <p class="text-muted mb-0">Danh sách bác sĩ, học vị, chứng chỉ hành nghề và giá khám.</p>
    </div>
    <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addDoctorModal">
        <i class="bi bi-person-plus me-2"></i>Thêm bác sĩ
    </button>
</div>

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

<div class="card card-custom">
    <div class="card-header bg-white py-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
        <span class="fw-bold text-dark"><i class="bi bi-person-vcard text-primary me-2"></i>Hồ sơ đội ngũ Bác sĩ</span>
        <div class="input-group input-group-sm live-search-box">
            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
            <input type="text" class="form-control border-start-0" placeholder="Lọc theo mã BS, họ tên, học vị..."
                   data-table-search="#adminDoctorsTable">
        </div>
    </div>
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="adminDoctorsTable">
                <thead class="table-light">
                    <tr>
                        <th>Mã BS</th>
                        <th>Họ và tên</th>
                        <th>Học vị</th>
                        <th>Kinh nghiệm</th>
                        <th>Giá khám</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty doctors}">
                            <c:forEach var="bs" items="${doctors}">
                                <tr>
                                    <td class="fw-semibold">${bs.maBacSi}</td>
                                    <td>${bs.hoTen}</td>
                                    <td>${bs.hocVi}</td>
                                    <td>${bs.kinhNghiemNam} năm</td>
                                    <td><fmt:formatNumber value="${bs.giaKhamMacDinh}" type="currency" currencySymbol="₫" /></td>
                                    <td>
                                        <span class="badge ${bs.trangThai == 'HOAT_DONG' ? 'bg-success' : 'bg-secondary'}">
                                            ${bs.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <button class="btn btn-sm btn-outline-primary">Chỉnh sửa</button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">Chưa có thông tin bác sĩ.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Modal Thêm Bác sĩ -->
<div class="modal fade" id="addDoctorModal" tabindex="-1">
    <div class="modal-dialog modal-lg">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/admin/doctors" method="POST">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Thêm hồ sơ Bác sĩ mới</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">Thông tin tài khoản đăng nhập</h6>
                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Tên đăng nhập <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="tenDangNhap" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Mật khẩu <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" name="matKhau" minlength="6" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Email</label>
                            <input type="email" class="form-control" name="email">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Số điện thoại</label>
                            <input type="tel" class="form-control" name="soDienThoai">
                        </div>
                    </div>

                    <h6 class="fw-bold text-primary border-bottom pb-2 mb-3">Thông tin chuyên môn bác sĩ</h6>
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Họ và tên <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="hoTen" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Học vị</label>
                            <input type="text" class="form-control" name="hocVi" placeholder="ThS. BS / TS. BS">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-medium">Số chứng chỉ hành nghề</label>
                            <input type="text" class="form-control" name="soChungChiHanhNghe">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-medium">Kinh nghiệm (năm)</label>
                            <input type="number" step="0.5" min="0" class="form-control" name="kinhNghiemNam" value="1">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-medium">Giá khám (VNĐ)</label>
                            <input type="number" min="0" step="1000" class="form-control" name="giaKhamMacDinh" value="200000" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-medium">Giới thiệu chuyên môn</label>
                            <textarea class="form-control" name="gioiThieu" rows="3" placeholder="Mô tả chuyên môn, quá trình công tác..."></textarea>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary">Lưu thông tin</button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
