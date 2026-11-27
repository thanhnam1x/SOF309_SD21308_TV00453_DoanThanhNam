<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Tài khoản | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-users" />
</jsp:include>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h3 class="fw-bold mb-1">Quản lý Tài khoản</h3>
        <p class="text-muted mb-0">Quản lý tài khoản người dùng, phân quyền và trạng thái hoạt động.</p>
    </div>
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
        <div class="d-flex align-items-center gap-2">
            <span class="fw-bold text-dark"><i class="bi bi-people text-primary me-1"></i>Danh sách tài khoản</span>
            <span class="badge bg-light text-dark border" id="usersCountBadge">${not empty users ? users.size() : 0} kết quả</span>
        </div>
        <div class="input-group input-group-sm live-search-box">
            <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
            <input type="text" class="form-control border-start-0" placeholder="Tìm nhanh tên, email, SĐT, vai trò..."
                   data-table-search="#adminUsersTable" data-count-target="#usersCountBadge">
        </div>
    </div>
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="adminUsersTable">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Tên đăng nhập</th>
                        <th>Email</th>
                        <th>Số điện thoại</th>
                        <th>Vai trò</th>
                        <th>Trạng thái</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty users}">
                            <c:forEach var="u" items="${users}">
                                <tr>
                                    <td>#${u.taiKhoanId}</td>
                                    <td class="fw-semibold">${u.tenDangNhap}</td>
                                    <td>${u.email}</td>
                                    <td>${u.soDienThoai}</td>
                                    <td>
                                        <span class="badge bg-info text-dark">
                                            ${not empty roleNames[u.vaiTroId] ? roleNames[u.vaiTroId] : u.vaiTroId}
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge ${u.trangThai == 'HOAT_DONG' ? 'bg-success' : 'bg-danger'}">
                                            ${u.trangThai}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <div class="d-inline-flex align-items-center gap-2">
                                            <c:if test="${not empty roles}">
                                                <form action="${pageContext.request.contextPath}/admin/users/update-role" method="POST" class="d-inline-flex align-items-center gap-1">
                                                    <input type="hidden" name="taiKhoanId" value="${u.taiKhoanId}">
                                                    <select name="vaiTroId" class="form-select form-select-sm" style="width: auto;">
                                                        <c:forEach var="r" items="${roles}">
                                                            <option value="${r.vaiTroId}" ${u.vaiTroId == r.vaiTroId ? 'selected' : ''}>${r.tenVaiTro}</option>
                                                        </c:forEach>
                                                    </select>
                                                    <button type="submit" class="btn btn-sm btn-outline-primary">Đổi vai trò</button>
                                                </form>
                                            </c:if>
                                            <form action="${pageContext.request.contextPath}/admin/users/toggle-status" method="POST" class="d-inline"
                                                  data-confirm-title="${u.trangThai == 'HOAT_DONG' ? 'Khóa tài khoản' : 'Mở khóa tài khoản'}"
                                                  data-confirm-variant="${u.trangThai == 'HOAT_DONG' ? 'warning' : 'success'}"
                                                  data-confirm="Bạn có chắc chắn muốn ${u.trangThai == 'HOAT_DONG' ? 'KHÓA' : 'MỞ KHÓA'} tài khoản '${u.tenDangNhap}'?">
                                                <input type="hidden" name="taiKhoanId" value="${u.taiKhoanId}">
                                                <button type="submit" class="btn btn-sm ${u.trangThai == 'HOAT_DONG' ? 'btn-outline-warning' : 'btn-outline-success'}">
                                                    ${u.trangThai == 'HOAT_DONG' ? 'Khóa' : 'Mở khóa'}
                                                </button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">Chưa có dữ liệu tài khoản.</td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
