<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản trị hệ thống | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-system" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Quản trị hệ thống</h3>
    <p class="text-muted mb-0">Phân quyền vai trò, danh mục hành chính, cấu hình hệ thống và nhật ký hoạt động.</p>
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

<c:set var="currentTab" value="${not empty activeTab ? activeTab : (not empty param.tab ? param.tab : 'roles')}" />

<ul class="nav nav-tabs mb-4" id="systemTabs" role="tablist">
    <li class="nav-item" role="presentation">
        <button class="nav-link ${currentTab == 'roles' ? 'active' : ''}" id="roles-tab" data-bs-toggle="tab" data-bs-target="#roles-pane" type="button" role="tab">
            <i class="bi bi-shield-lock me-1"></i>Vai trò &amp; Phân quyền
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link ${currentTab == 'catalog' ? 'active' : ''}" id="catalog-tab" data-bs-toggle="tab" data-bs-target="#catalog-pane" type="button" role="tab">
            <i class="bi bi-geo-alt me-1"></i>Hành chính &amp; Dân tộc
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link ${currentTab == 'config' ? 'active' : ''}" id="config-tab" data-bs-toggle="tab" data-bs-target="#config-pane" type="button" role="tab">
            <i class="bi bi-sliders me-1"></i>Cấu hình hệ thống
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link ${currentTab == 'logs' ? 'active' : ''}" id="logs-tab" data-bs-toggle="tab" data-bs-target="#logs-pane" type="button" role="tab">
            <i class="bi bi-journal-text me-1"></i>Nhật ký hệ thống
        </button>
    </li>
</ul>

<div class="tab-content" id="systemTabsContent">
    <!-- Tab 1: Vai trò & Phân quyền -->
    <div class="tab-pane fade ${currentTab == 'roles' ? 'show active' : ''}" id="roles-pane" role="tabpanel">
        <div class="card card-custom">
            <div class="card-header bg-white fw-bold">Ma trận phân quyền Vai trò - Quyền hạn</div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Quyền hạn</th>
                                <c:forEach var="vt" items="${vaiTroList}">
                                    <th class="text-center">${vt.tenVaiTro}<br><small class="text-muted">${vt.maVaiTro}</small></th>
                                </c:forEach>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="q" items="${quyenList}">
                                <tr>
                                    <td>
                                        <div class="fw-semibold">${q.tenQuyen}</div>
                                        <small class="text-muted">${q.maQuyen}</small>
                                    </td>
                                    <c:forEach var="vt" items="${vaiTroList}">
                                        <c:set var="hasPerm" value="${not empty vaiTroQuyenMap[vt.vaiTroId] and vaiTroQuyenMap[vt.vaiTroId].contains(q.quyenId)}" />
                                        <td class="text-center">
                                            <form action="${pageContext.request.contextPath}/admin/system" method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="togglePermission">
                                                <input type="hidden" name="tab" value="roles">
                                                <input type="hidden" name="vaiTroId" value="${vt.vaiTroId}">
                                                <input type="hidden" name="quyenId" value="${q.quyenId}">
                                                <input type="hidden" name="grant" value="${not hasPerm}">
                                                <input class="form-check-input" type="checkbox" ${hasPerm ? 'checked' : ''} onchange="this.form.submit()">
                                            </form>
                                        </td>
                                    </c:forEach>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty quyenList}">
                                <tr>
                                    <td colspan="5" class="text-center text-muted py-4">Chưa có dữ liệu quyền hạn.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- Tab 2: Danh mục Hành chính & Dân tộc -->
    <div class="tab-pane fade ${currentTab == 'catalog' ? 'show active' : ''}" id="catalog-pane" role="tabpanel">
        <div class="row g-4">
            <!-- Dân tộc -->
            <div class="col-lg-4">
                <div class="card card-custom h-100">
                    <div class="card-header bg-white fw-bold">Danh mục Dân tộc</div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/system" method="POST" class="row g-2 mb-3">
                            <input type="hidden" name="action" value="addDanToc">
                            <input type="hidden" name="tab" value="catalog">
                            <div class="col-4">
                                <input type="text" class="form-control form-control-sm" name="maDanToc" placeholder="Mã">
                            </div>
                            <div class="col-8">
                                <div class="input-group input-group-sm">
                                    <input type="text" class="form-control" name="tenDanToc" placeholder="Tên dân tộc" required>
                                    <button class="btn btn-primary" type="submit">Thêm</button>
                                </div>
                            </div>
                        </form>
                        <div class="table-responsive" style="max-height: 320px;">
                            <table class="table table-sm table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>ID</th><th>Mã</th><th>Tên dân tộc</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="dt" items="${danTocList}">
                                        <tr><td>${dt.danTocId}</td><td>${dt.maDanToc}</td><td>${dt.tenDanToc}</td></tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Tỉnh / Thành -->
            <div class="col-lg-4">
                <div class="card card-custom h-100">
                    <div class="card-header bg-white fw-bold">Tỉnh / Thành phố</div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/system" method="POST" class="row g-2 mb-3">
                            <input type="hidden" name="action" value="addTinhThanh">
                            <input type="hidden" name="tab" value="catalog">
                            <div class="col-4">
                                <input type="text" class="form-control form-control-sm" name="maDinhDanh" placeholder="Mã">
                            </div>
                            <div class="col-8">
                                <div class="input-group input-group-sm">
                                    <input type="text" class="form-control" name="tenTinhThanh" placeholder="Tên tỉnh/thành" required>
                                    <button class="btn btn-primary" type="submit">Thêm</button>
                                </div>
                            </div>
                        </form>
                        <div class="table-responsive" style="max-height: 320px;">
                            <table class="table table-sm table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>ID</th><th>Mã</th><th>Tên tỉnh/thành</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="tt" items="${tinhThanhList}">
                                        <tr><td>${tt.tinhThanhId}</td><td>${tt.maDinhDanh}</td><td>${tt.tenTinhThanh}</td></tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Xã / Phường -->
            <div class="col-lg-4">
                <div class="card card-custom h-100">
                    <div class="card-header bg-white fw-bold">Xã / Phường</div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/system" method="POST" class="row g-2 mb-3">
                            <input type="hidden" name="action" value="addXaPhuong">
                            <input type="hidden" name="tab" value="catalog">
                            <div class="col-12">
                                <select class="form-select form-select-sm" name="tinhThanhId" required>
                                    <option value="">-- Chọn Tỉnh / Thành phố --</option>
                                    <c:forEach var="tt" items="${tinhThanhList}">
                                        <option value="${tt.tinhThanhId}">${tt.tenTinhThanh}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-4">
                                <input type="text" class="form-control form-control-sm" name="maDinhDanh" placeholder="Mã">
                            </div>
                            <div class="col-8">
                                <div class="input-group input-group-sm">
                                    <input type="text" class="form-control" name="tenXaPhuong" placeholder="Tên xã/phường" required>
                                    <button class="btn btn-primary" type="submit">Thêm</button>
                                </div>
                            </div>
                        </form>
                        <div class="table-responsive" style="max-height: 280px;">
                            <table class="table table-sm table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>ID</th><th>Tỉnh ID</th><th>Tên xã/phường</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="xp" items="${xaPhuongList}">
                                        <tr><td>${xp.xaPhuongId}</td><td>${xp.tinhThanhId}</td><td>${xp.tenXaPhuong}</td></tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Tab 3: Cấu hình hệ thống -->
    <div class="tab-pane fade ${currentTab == 'config' ? 'show active' : ''}" id="config-pane" role="tabpanel">
        <div class="card card-custom">
            <div class="card-header bg-white fw-bold">Tham số cấu hình hệ thống</div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Mã cấu hình</th>
                                <th>Mô tả</th>
                                <th style="width: 320px;">Giá trị</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="ch" items="${cauHinhList}">
                                <tr>
                                    <td class="fw-semibold">${ch.maCauHinh}</td>
                                    <td class="text-muted">${ch.moTa}</td>
                                    <td colspan="2">
                                        <form action="${pageContext.request.contextPath}/admin/system" method="POST" class="d-flex gap-2 justify-content-end">
                                            <input type="hidden" name="action" value="updateConfig">
                                            <input type="hidden" name="tab" value="config">
                                            <input type="hidden" name="cauHinhId" value="${ch.cauHinhId}">
                                            <input type="hidden" name="maCauHinh" value="${ch.maCauHinh}">
                                            <input type="text" class="form-control form-control-sm" name="giaTri" value="${ch.giaTri}">
                                            <button type="submit" class="btn btn-sm btn-primary text-nowrap">Lưu</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty cauHinhList}">
                                <tr>
                                    <td colspan="4" class="text-center text-muted py-4">Chưa có cấu hình nào.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- Tab 4: Nhật ký hệ thống -->
    <div class="tab-pane fade ${currentTab == 'logs' ? 'show active' : ''}" id="logs-pane" role="tabpanel">
        <div class="card card-custom">
            <div class="card-header bg-white fw-bold">Nhật ký hoạt động gần đây</div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-sm table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Thời gian</th>
                                <th>Tài khoản ID</th>
                                <th>Hành động</th>
                                <th>Đối tượng</th>
                                <th>Mô tả</th>
                                <th>IP</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="nk" items="${nhatKyList}">
                                <tr>
                                    <td class="text-nowrap small">${nk.thoiGian}</td>
                                    <td>#${nk.taiKhoanId}</td>
                                    <td><span class="badge bg-secondary">${nk.hanhDong}</span></td>
                                    <td>${nk.doiTuong} <c:if test="${not empty nk.doiTuongId}">(#${nk.doiTuongId})</c:if></td>
                                    <td>${nk.moTa}</td>
                                    <td class="small text-muted">${nk.diaChiIp}</td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty nhatKyList}">
                                <tr>
                                    <td colspan="6" class="text-center text-muted py-4">Chưa có nhật ký hoạt động.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
