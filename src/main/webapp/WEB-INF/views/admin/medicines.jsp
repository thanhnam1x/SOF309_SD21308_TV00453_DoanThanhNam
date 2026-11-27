<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Danh mục Thuốc &amp; Chẩn đoán | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-medicines" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Danh mục Thuốc &amp; Mã Chẩn đoán (ICD-10)</h3>
        <p class="text-muted mb-0">Quản trị danh mục thuốc kê đơn và mã bệnh chuẩn quốc tế phục vụ công tác khám chữa bệnh.</p>
    </div>
    <form class="d-flex gap-2" method="GET" action="${pageContext.request.contextPath}/admin/medicines">
        <input type="text" class="form-control form-control-sm" name="keyword" value="${keyword}" placeholder="Tìm tên/mã thuốc..." />
        <button type="submit" class="btn btn-sm btn-primary"><i class="bi bi-search"></i></button>
    </form>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show"><i class="bi bi-check-circle me-2"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger alert-dismissible fade show"><i class="bi bi-exclamation-triangle me-2"></i>${error}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<ul class="nav nav-tabs mb-4" role="tablist">
    <li class="nav-item">
        <button class="nav-link active fw-semibold" data-bs-toggle="tab" data-bs-target="#tab-thuoc" type="button">
            <i class="bi bi-capsule me-1"></i>Danh mục Thuốc (${medicines != null ? medicines.size() : 0})
        </button>
    </li>
    <li class="nav-item">
        <button class="nav-link fw-semibold" data-bs-toggle="tab" data-bs-target="#tab-icd" type="button">
            <i class="bi bi-bandaid me-1"></i>Mã chẩn đoán ICD-10 (${diagnoses != null ? diagnoses.size() : 0})
        </button>
    </li>
</ul>

<div class="tab-content">
    <!-- TAB 1: DANH MỤC THUỐC -->
    <div class="tab-pane fade show active" id="tab-thuoc">
        <div class="row g-4">
            <div class="col-lg-8">
                <div class="card card-custom p-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                        <h5 class="fw-bold mb-0">Danh sách Thuốc trong kho</h5>
                        <div class="input-group input-group-sm live-search-box">
                            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
                            <input type="text" class="form-control border-start-0" placeholder="Lọc nhanh tên / mã thuốc / hoạt chất..."
                                   data-table-search="#medicinesTable">
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle small" id="medicinesTable">
                            <thead class="table-light">
                                <tr>
                                    <th>Mã thuốc</th>
                                    <th>Tên thuốc / Hoạt chất</th>
                                    <th>Hàm lượng / ĐVT</th>
                                    <th>Dạng bào chế</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="m" items="${medicines}">
                                    <tr>
                                        <td><code>${m.maThuoc}</code></td>
                                        <td>
                                            <div class="fw-bold">${m.tenThuoc}</div>
                                            <small class="text-muted">${m.hoatChat}</small>
                                        </td>
                                        <td>${m.hamLuong} / ${m.donViTinh}</td>
                                        <td>${m.dangBaoChe}</td>
                                        <td>
                                            <span class="badge ${m.trangThai == 'HOAT_DONG' ? 'bg-success' : 'bg-secondary'}">
                                                ${m.trangThai == 'HOAT_DONG' ? 'Hoạt động' : 'Ngưng dùng'}
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <form action="${pageContext.request.contextPath}/admin/medicines" method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="toggleMedicine" />
                                                <input type="hidden" name="thuocId" value="${m.thuocId}" />
                                                <input type="hidden" name="trangThai" value="${m.trangThai == 'HOAT_DONG' ? 'NGUNG' : 'HOAT_DONG'}" />
                                                <button type="submit" class="btn btn-sm ${m.trangThai == 'HOAT_DONG' ? 'btn-outline-danger' : 'btn-outline-success'} py-0 px-2">
                                                    ${m.trangThai == 'HOAT_DONG' ? 'Ngưng' : 'Mở lại'}
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="col-lg-4">
                <div class="card card-custom p-4">
                    <h5 class="fw-bold mb-3"><i class="bi bi-plus-circle text-primary me-1"></i>Thêm thuốc mới</h5>
                    <form action="${pageContext.request.contextPath}/admin/medicines" method="POST">
                        <input type="hidden" name="action" value="saveMedicine" />
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Mã thuốc *</label>
                            <input type="text" class="form-control form-control-sm" name="maThuoc" placeholder="VD: MED-AMOX500" required />
                        </div>
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Tên thuốc *</label>
                            <input type="text" class="form-control form-control-sm" name="tenThuoc" placeholder="VD: Amoxicillin 500mg" required />
                        </div>
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Hoạt chất</label>
                            <input type="text" class="form-control form-control-sm" name="hoatChat" placeholder="Amoxicillin trihydrate" />
                        </div>
                        <div class="row g-2 mb-2">
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Hàm lượng</label>
                                <input type="text" class="form-control form-control-sm" name="hamLuong" placeholder="500mg" />
                            </div>
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Đơn vị tính</label>
                                <input type="text" class="form-control form-control-sm" name="donViTinh" placeholder="Hộp / Vỉ / Viên" />
                            </div>
                        </div>
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Dạng bào chế</label>
                            <input type="text" class="form-control form-control-sm" name="dangBaoChe" placeholder="Viên nang cứng" />
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Hướng dẫn bảo quản</label>
                            <input type="text" class="form-control form-control-sm" name="huongDanBaoQuan" placeholder="Nơi khô ráo, dưới 30°C" />
                        </div>
                        <input type="hidden" name="trangThai" value="HOAT_DONG" />
                        <button type="submit" class="btn btn-primary btn-sm w-100">Lưu thuốc mới</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- TAB 2: DANH MỤC CHẨN ĐOÁN ICD-10 -->
    <div class="tab-pane fade" id="tab-icd">
        <div class="row g-4">
            <div class="col-lg-8">
                <div class="card card-custom p-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                        <h5 class="fw-bold mb-0">Danh mục Bệnh chuẩn ICD-10</h5>
                        <div class="input-group input-group-sm live-search-box">
                            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
                            <input type="text" class="form-control border-start-0" placeholder="Lọc nhanh mã ICD-10 / tên bệnh..."
                                   data-table-search="#icdDiagnosesTable">
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle small" id="icdDiagnosesTable">
                            <thead class="table-light">
                                <tr>
                                    <th style="width: 110px;">Mã ICD-10</th>
                                    <th>Tên chẩn đoán</th>
                                    <th>Mô tả lâm sàng</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="cd" items="${diagnoses}">
                                    <tr>
                                        <td><span class="badge bg-dark">${cd.maChanDoan}</span></td>
                                        <td class="fw-semibold">${cd.tenChanDoan}</td>
                                        <td class="text-muted">${cd.moTa}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="col-lg-4">
                <div class="card card-custom p-4">
                    <h5 class="fw-bold mb-3"><i class="bi bi-plus-circle text-primary me-1"></i>Thêm mã ICD-10</h5>
                    <form action="${pageContext.request.contextPath}/admin/medicines" method="POST">
                        <input type="hidden" name="action" value="saveDiagnosis" />
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Mã ICD-10 *</label>
                            <input type="text" class="form-control form-control-sm" name="maChanDoan" placeholder="VD: J00, I10..." required />
                        </div>
                        <div class="mb-2">
                            <label class="form-label small fw-semibold">Tên bệnh *</label>
                            <input type="text" class="form-control form-control-sm" name="tenChanDoan" placeholder="VD: Tăng huyết áp vô căn" required />
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Mô tả</label>
                            <textarea class="form-control form-control-sm" name="moTa" rows="3"></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm w-100">Lưu mã chẩn đoán</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
