<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Chuyên khoa &amp; Dịch vụ | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-specialties" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Quản lý Chuyên khoa, Dịch vụ &amp; Phân công Bác sĩ</h3>
    <p class="text-muted mb-0">Thiết lập danh mục chuyên khoa, bảng giá dịch vụ và phân công chuyên khoa cho bác sĩ.</p>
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

<!-- Nav Tabs -->
<ul class="nav nav-tabs mb-4" id="catalogTabs" role="tablist">
    <li class="nav-item" role="presentation">
        <button class="nav-link active fw-semibold" id="tab-specialties" data-bs-toggle="tab" data-bs-target="#pane-specialties" type="button" role="tab">
            <i class="bi bi-hospital me-1"></i>Chuyên khoa
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link fw-semibold" id="tab-services" data-bs-toggle="tab" data-bs-target="#pane-services" type="button" role="tab">
            <i class="bi bi-cash-coin me-1"></i>Dịch vụ &amp; Bảng giá
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link fw-semibold" id="tab-assignments" data-bs-toggle="tab" data-bs-target="#pane-assignments" type="button" role="tab">
            <i class="bi bi-person-check me-1"></i>Phân công Bác sĩ - Chuyên khoa
        </button>
    </li>
</ul>

<div class="tab-content" id="catalogTabsContent">
    <!-- TAB 1: Chuyên khoa -->
    <div class="tab-pane fade show active" id="pane-specialties" role="tabpanel">
        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card card-custom p-4">
                    <h5 class="fw-bold mb-3">Thêm Chuyên khoa mới</h5>
                    <form action="${pageContext.request.contextPath}/admin/specialties" method="POST">
                        <input type="hidden" name="action" value="addSpecialty">
                        <div class="mb-3">
                            <label class="form-label fw-medium">Mã chuyên khoa <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="maChuyenKhoa" placeholder="VD: TIM_MACH" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Tên chuyên khoa <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="tenChuyenKhoa" placeholder="VD: Tim mạch" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Mô tả</label>
                            <textarea class="form-control" name="moTa" rows="3" placeholder="Mô tả chức năng chuyên khoa..."></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-plus-circle me-1"></i>Thêm chuyên khoa
                        </button>
                    </form>
                </div>
            </div>
            <div class="col-lg-8">
                <div class="card card-custom">
                    <div class="card-header bg-white py-3">
                        <h5 class="fw-bold mb-0">Danh sách Chuyên khoa</h5>
                    </div>
                    <div class="card-body">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Mã CK</th>
                                        <th>Tên chuyên khoa</th>
                                        <th>Mô tả</th>
                                        <th>Trạng thái</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${not empty specialties}">
                                            <c:forEach var="ck" items="${specialties}">
                                                <tr>
                                                    <td class="fw-semibold text-primary">${ck.maChuyenKhoa}</td>
                                                    <td class="fw-medium">${ck.tenChuyenKhoa}</td>
                                                    <td class="small text-muted">${ck.moTa}</td>
                                                    <td>
                                                        <span class="badge ${ck.trangThai == 'HOAT_DONG' ? 'bg-success' : 'bg-secondary'}">
                                                            ${ck.trangThai}
                                                        </span>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <tr><td colspan="4" class="text-center text-muted py-4">Chưa có chuyên khoa nào.</td></tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- TAB 2: Dịch vụ & Bảng giá -->
    <div class="tab-pane fade" id="pane-services" role="tabpanel">
        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card card-custom p-4">
                    <h5 class="fw-bold mb-3">Thêm Dịch vụ &amp; Giá niêm yết</h5>
                    <form action="${pageContext.request.contextPath}/admin/specialties" method="POST">
                        <input type="hidden" name="action" value="addService">
                        <div class="mb-3">
                            <label class="form-label fw-medium">Chuyên khoa</label>
                            <select class="form-select" name="chuyenKhoaId">
                                <option value="">-- Chung / Đa khoa --</option>
                                <c:forEach var="ck" items="${specialties}">
                                    <option value="${ck.chuyenKhoaId}">${ck.tenChuyenKhoa}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Mã dịch vụ <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="maDichVu" placeholder="VD: DV_KHAM_TIM" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Tên dịch vụ <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" name="tenDichVu" placeholder="VD: Khám chuyên khoa Tim mạch" required>
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="form-label fw-medium">Thời lượng (phút)</label>
                                <input type="number" class="form-control" name="thoiLuongPhut" value="30" min="5" required>
                            </div>
                            <div class="col-6">
                                <label class="form-label fw-medium">Đơn giá (VNĐ) <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" name="donGia" min="0" step="1000" placeholder="200000" required>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Mô tả</label>
                            <textarea class="form-control" name="moTa" rows="2"></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-plus-circle me-1"></i>Thêm dịch vụ
                        </button>
                    </form>
                </div>
            </div>
            <div class="col-lg-8">
                <div class="card card-custom">
                    <div class="card-header bg-white py-3">
                        <h5 class="fw-bold mb-0">Danh mục Dịch vụ &amp; Bảng giá hiện hành</h5>
                    </div>
                    <div class="card-body">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Mã DV</th>
                                        <th>Tên dịch vụ</th>
                                        <th>Chuyên khoa</th>
                                        <th>Thời lượng</th>
                                        <th>Đơn giá hiện tại</th>
                                        <th class="text-end">Cập nhật giá</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${not empty services}">
                                            <c:forEach var="dv" items="${services}">
                                                <tr>
                                                    <td class="fw-semibold text-primary">${dv.maDichVu}</td>
                                                    <td class="fw-medium">${dv.tenDichVu}</td>
                                                    <td>${not empty dv.tenChuyenKhoa ? dv.tenChuyenKhoa : 'Chung'}</td>
                                                    <td>${dv.thoiLuongPhut} phút</td>
                                                    <td class="fw-bold text-success text-nowrap">
                                                        <fmt:formatNumber value="${dv.donGia != null ? dv.donGia : 0}" type="number" groupingUsed="true" /> đ
                                                    </td>
                                                    <td class="text-end">
                                                        <form action="${pageContext.request.contextPath}/admin/specialties" method="POST" class="d-inline-flex gap-1 align-items-center">
                                                            <input type="hidden" name="action" value="updatePrice">
                                                            <input type="hidden" name="dichVuId" value="${dv.dichVuId}">
                                                            <input type="number" class="form-control form-control-sm" name="donGia"
                                                                   value="${dv.donGia}" min="0" step="1000" style="width: 115px;" required>
                                                            <button type="submit" class="btn btn-sm btn-outline-primary">Lưu</button>
                                                        </form>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <tr><td colspan="6" class="text-center text-muted py-4">Chưa có dịch vụ nào.</td></tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- TAB 3: Phân công Bác sĩ - Chuyên khoa -->
    <div class="tab-pane fade" id="pane-assignments" role="tabpanel">
        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card card-custom p-4">
                    <h5 class="fw-bold mb-3">Phân công Bác sĩ - Chuyên khoa</h5>
                    <form action="${pageContext.request.contextPath}/admin/specialties" method="POST">
                        <input type="hidden" name="action" value="assignDoctorSpecialty">
                        <div class="mb-3">
                            <label class="form-label fw-medium">Bác sĩ <span class="text-danger">*</span></label>
                            <select class="form-select" name="bacSiId" required>
                                <option value="">-- Chọn bác sĩ --</option>
                                <c:forEach var="bs" items="${doctors}">
                                    <option value="${bs.bacSiId}">${bs.hocVi} ${bs.hoTen} (${bs.maBacSi})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-medium">Chuyên khoa <span class="text-danger">*</span></label>
                            <select class="form-select" name="chuyenKhoaId" required>
                                <option value="">-- Chọn chuyên khoa --</option>
                                <c:forEach var="ck" items="${specialties}">
                                    <option value="${ck.chuyenKhoaId}">${ck.tenChuyenKhoa}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-check mb-3">
                            <input class="form-check-input" type="checkbox" name="laChuyenKhoaChinh" value="true" id="mainSpecCheck" checked>
                            <label class="form-check-label" for="mainSpecCheck">Là chuyên khoa chính</label>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-link-45deg me-1"></i>Lưu phân công
                        </button>
                    </form>
                </div>
            </div>
            <div class="col-lg-8">
                <div class="card card-custom">
                    <div class="card-header bg-white py-3">
                        <h5 class="fw-bold mb-0">Bảng phân công Bác sĩ - Chuyên khoa</h5>
                    </div>
                    <div class="card-body">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Bác sĩ</th>
                                        <th>Mã chuyên khoa</th>
                                        <th>Tên chuyên khoa</th>
                                        <th>Vai trò</th>
                                        <th>Ngày bắt đầu</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${not empty doctorSpecialties}">
                                            <c:forEach var="map" items="${doctorSpecialties}">
                                                <tr>
                                                    <td class="fw-semibold">${map.tenBacSi}</td>
                                                    <td>${map.maChuyenKhoa}</td>
                                                    <td>${map.tenChuyenKhoa}</td>
                                                    <td>
                                                        <span class="badge ${map.laChuyenKhoaChinh ? 'bg-primary' : 'bg-light text-dark border'}">
                                                            ${map.laChuyenKhoaChinh ? 'Chuyên khoa chính' : 'Chuyên khoa phụ'}
                                                        </span>
                                                    </td>
                                                    <td>${map.ngayBatDau}</td>
                                                </tr>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <tr><td colspan="5" class="text-center text-muted py-4">Chưa có dữ liệu phân công.</td></tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
