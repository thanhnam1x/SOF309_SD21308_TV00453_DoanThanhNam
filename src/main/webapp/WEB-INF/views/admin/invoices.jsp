<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản lý Hóa đơn &amp; Thu ngân | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-invoices" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1"><i class="bi bi-receipt text-primary me-2"></i>Quản lý Hóa đơn &amp; Quầy Thu Ngân</h3>
        <p class="text-muted mb-0">Thu tiền mặt trực tiếp tại quầy, quản lý giao dịch VietQR SePay và xử lý yêu cầu hoàn tiền viện phí.</p>
    </div>
    <div class="d-flex gap-2">
        <button type="button" class="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#refundModal">
            <i class="bi bi-arrow-counterclockwise me-1"></i>Tạo phiếu hoàn tiền
        </button>
        <a href="${pageContext.request.contextPath}/admin/reports" class="btn btn-outline-primary">
            <i class="bi bi-bar-chart-line me-1"></i>Báo cáo doanh thu
        </a>
    </div>
</div>

<c:if test="${not empty error or not empty sessionScope.flashError}">
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
        <i class="bi bi-exclamation-circle me-2"></i>${not empty error ? error : sessionScope.flashError}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
    <c:remove var="flashError" scope="session" />
</c:if>
<c:if test="${not empty message or not empty sessionScope.flashMessage}">
    <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle me-2"></i>${not empty message ? message : sessionScope.flashMessage}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
    <c:remove var="flashMessage" scope="session" />
</c:if>

<!-- Bộ lọc tìm kiếm Hóa đơn & Giao dịch -->
<form action="${pageContext.request.contextPath}/admin/invoices" method="GET" class="card card-custom p-3 mb-4 shadow-sm">
    <div class="row g-2 align-items-end">
        <div class="col-md-5">
            <label class="form-label fw-medium small text-muted">Từ khóa tra cứu</label>
            <div class="input-group">
                <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                <input type="text" class="form-control" name="keyword" value="${param.keyword}" 
                       placeholder="Mã hóa đơn, mã lịch hẹn, tên bệnh nhân, SĐT...">
            </div>
        </div>
        <div class="col-md-4">
            <label class="form-label fw-medium small text-muted">Trạng thái thanh toán</label>
            <select name="status" class="form-select">
                <option value="">-- Tất cả trạng thái --</option>
                <option value="CHUA_THANH_TOAN" ${param.status == 'CHUA_THANH_TOAN' ? 'selected' : ''}>Chưa thanh toán</option>
                <option value="THANH_TOAN_MOT_PHAN" ${param.status == 'THANH_TOAN_MOT_PHAN' ? 'selected' : ''}>Thanh toán một phần</option>
                <option value="DA_THANH_TOAN" ${param.status == 'DA_THANH_TOAN' ? 'selected' : ''}>Đã thanh toán</option>
                <option value="HOAN_TIEN_MOT_PHAN" ${param.status == 'HOAN_TIEN_MOT_PHAN' ? 'selected' : ''}>Hoàn tiền một phần</option>
                <option value="DA_HOAN_TIEN" ${param.status == 'DA_HOAN_TIEN' ? 'selected' : ''}>Đã hoàn tiền</option>
                <option value="DA_HUY" ${param.status == 'DA_HUY' ? 'selected' : ''}>Đã hủy</option>
            </select>
        </div>
        <div class="col-md-3 d-flex gap-2">
            <button type="submit" class="btn btn-primary flex-grow-1">
                <i class="bi bi-funnel me-1"></i>Lọc danh sách
            </button>
            <a href="${pageContext.request.contextPath}/admin/invoices" class="btn btn-outline-secondary" title="Đặt lại bộ lọc">
                <i class="bi bi-arrow-clockwise"></i>
            </a>
        </div>
    </div>
</form>

<!-- Navigation Tabs -->
<ul class="nav nav-pills mb-3 gap-2" id="invoiceAdminTabs" role="tablist">
    <li class="nav-item" role="presentation">
        <button class="nav-link active fw-medium px-4 py-2" id="invoices-tab" data-bs-toggle="tab" data-bs-target="#invoices-pane" type="button" role="tab">
            <i class="bi bi-receipt me-2"></i>Danh sách Hóa đơn 
            <span class="badge bg-primary text-white ms-2">${empty invoices ? 0 : invoices.size()}</span>
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link fw-medium px-4 py-2" id="transactions-tab" data-bs-toggle="tab" data-bs-target="#transactions-pane" type="button" role="tab">
            <i class="bi bi-arrow-left-right me-2"></i>Giao dịch thanh toán gần đây 
            <span class="badge bg-secondary text-white ms-2">${empty transactions ? 0 : transactions.size()}</span>
        </button>
    </li>
    <li class="nav-item" role="presentation">
        <button class="nav-link fw-medium px-4 py-2" id="refunds-tab" data-bs-toggle="tab" data-bs-target="#refunds-pane" type="button" role="tab">
            <i class="bi bi-arrow-counterclockwise me-2"></i>Lịch sử Hoàn tiền
            <span class="badge bg-warning text-dark ms-2">${empty refunds ? 0 : refunds.size()}</span>
        </button>
    </li>
</ul>

<div class="tab-content" id="invoiceAdminTabsContent">
    <!-- TAB 1: Danh sách Hóa đơn -->
    <div class="tab-pane fade show active" id="invoices-pane" role="tabpanel">
        <div class="card card-custom shadow-sm">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-table text-primary me-2"></i>Toàn bộ Hóa đơn viện phí
                </h5>
                <span class="small text-muted">Hiển thị ${empty invoices ? 0 : invoices.size()} hóa đơn</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Mã hóa đơn</th>
                                <th>Mã lịch hẹn</th>
                                <th>Bệnh nhân</th>
                                <th>Ngày phát hành</th>
                                <th>Tổng tiền</th>
                                <th>Phải thanh toán</th>
                                <th>Đã trả</th>
                                <th>Trạng thái</th>
                                <th class="text-end pe-3">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty invoices}">
                                    <c:forEach var="inv" items="${invoices}">
                                        <tr>
                                            <td class="ps-3 fw-bold text-primary">
                                                ${inv.maHoaDon}
                                            </td>
                                            <td>
                                                <span class="badge bg-light text-dark border">
                                                    ${not empty inv.maLichHen ? inv.maLichHen : ('LH #' += inv.lichHenId)}
                                                </span>
                                            </td>
                                            <td>
                                                <div class="fw-semibold text-dark">${not empty inv.tenBenhNhan ? inv.tenBenhNhan : ('BN #' += inv.benhNhanId)}</div>
                                                <small class="text-muted">${inv.soDienThoai}</small>
                                            </td>
                                            <td class="small text-muted">
                                                ${inv.ngayPhatHanh}
                                            </td>
                                            <td class="text-nowrap">
                                                <fmt:formatNumber value="${inv.tongTien != null ? inv.tongTien : 0}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td class="fw-bold text-nowrap text-primary">
                                                <fmt:formatNumber value="${inv.phaiThanhToan != null ? inv.phaiThanhToan : (inv.tongTien != null ? inv.tongTien : 0)}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td class="text-nowrap ${inv.daThanhToan != null and inv.daThanhToan > 0 ? 'text-success fw-semibold' : 'text-muted'}">
                                                <fmt:formatNumber value="${inv.daThanhToan != null ? inv.daThanhToan : (inv.trangThai == 'DA_THANH_TOAN' ? (inv.phaiThanhToan != null ? inv.phaiThanhToan : inv.tongTien) : 0)}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${inv.trangThai == 'DA_THANH_TOAN'}">
                                                        <span class="badge bg-success">
                                                            <i class="bi bi-check-circle me-1"></i>Đã thanh toán
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${inv.trangThai == 'CHUA_THANH_TOAN'}">
                                                        <span class="badge bg-warning text-dark">
                                                            <i class="bi bi-clock-history me-1"></i>Chưa thanh toán
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${inv.trangThai == 'THANH_TOAN_MOT_PHAN'}">
                                                        <span class="badge bg-info text-dark">
                                                            <i class="bi bi-pie-chart me-1"></i>Một phần
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${inv.trangThai == 'DA_HOAN_TIEN'}">
                                                        <span class="badge bg-secondary">
                                                            <i class="bi bi-arrow-counterclockwise me-1"></i>Đã hoàn tiền
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${inv.trangThai == 'HOAN_TIEN_MOT_PHAN'}">
                                                        <span class="badge bg-warning text-dark">
                                                            <i class="bi bi-arrow-counterclockwise me-1"></i>Hoàn tiền 1 phần
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${inv.trangThai == 'DA_HUY'}">
                                                        <span class="badge bg-danger">
                                                            <i class="bi bi-x-circle me-1"></i>Đã hủy
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary">${inv.trangThai}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end pe-3 text-nowrap">
                                                <c:if test="${inv.trangThai == 'CHUA_THANH_TOAN' or inv.trangThai == 'THANH_TOAN_MOT_PHAN'}">
                                                    <button type="button" class="btn btn-sm btn-success me-1 btn-pay-cash"
                                                            data-bs-toggle="modal" data-bs-target="#payCashModal"
                                                            data-id="${inv.hoaDonId}"
                                                            data-code="${inv.maHoaDon}"
                                                            data-patient="${inv.tenBenhNhan}"
                                                            data-amount="${inv.conLai != null ? inv.conLai : (inv.phaiThanhToan != null ? inv.phaiThanhToan : inv.tongTien)}">
                                                        <i class="bi bi-cash-stack me-1"></i>Thu tiền mặt
                                                    </button>
                                                </c:if>
                                                <c:if test="${inv.trangThai == 'DA_THANH_TOAN' or inv.trangThai == 'THANH_TOAN_MOT_PHAN'}">
                                                    <button type="button" class="btn btn-sm btn-outline-danger me-1 btn-open-refund"
                                                            data-bs-toggle="modal" data-bs-target="#refundModal"
                                                            data-invoice-id="${inv.hoaDonId}"
                                                            data-invoice-code="${inv.maHoaDon}"
                                                            data-patient="${inv.tenBenhNhan}"
                                                            data-amount="${inv.daThanhToan != null ? inv.daThanhToan : (inv.phaiThanhToan != null ? inv.phaiThanhToan : inv.tongTien)}">
                                                        <i class="bi bi-arrow-counterclockwise me-1"></i>Hoàn tiền
                                                    </button>
                                                </c:if>
                                                <a href="${pageContext.request.contextPath}/patient/invoices/detail?id=${inv.hoaDonId}" 
                                                   target="_blank" class="btn btn-sm btn-outline-info" title="Xem chi tiết biên lai">
                                                    <i class="bi bi-receipt"></i>
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9" class="text-center py-5 text-muted">
                                            <i class="bi bi-search fs-1 d-block mb-2 text-secondary opacity-50"></i>
                                            Không tìm thấy hóa đơn nào phù hợp với điều kiện tìm kiếm.
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- TAB 2: Danh sách Giao dịch thanh toán gần đây -->
    <div class="tab-pane fade" id="transactions-pane" role="tabpanel">
        <div class="card card-custom shadow-sm">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-cash-coin text-success me-2"></i>Lịch sử Giao dịch thanh toán (Tiền mặt &amp; Chuyển khoản)
                </h5>
                <span class="badge bg-light text-muted border">${empty transactions ? 0 : transactions.size()} giao dịch</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Mã GD</th>
                                <th>Mã hóa đơn</th>
                                <th>Bệnh nhân</th>
                                <th>Phương thức</th>
                                <th>Nhà cung cấp / Ngân hàng</th>
                                <th>Thời gian</th>
                                <th>Số tiền</th>
                                <th>Trạng thái</th>
                                <th class="text-end pe-3">Hoàn tiền</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty transactions}">
                                    <c:forEach var="tx" items="${transactions}">
                                        <tr>
                                            <td class="ps-3 fw-semibold text-dark">
                                                ${not empty tx.maGiaoDichNgoai ? tx.maGiaoDichNgoai : ('GD #' += tx.giaoDichId)}
                                            </td>
                                            <td class="fw-bold text-primary">
                                                ${tx.maHoaDon}
                                            </td>
                                            <td>
                                                <span class="fw-medium">${not empty tx.tenBenhNhan ? tx.tenBenhNhan : '-'}</span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${tx.phuongThuc == 'TIEN_MAT'}">
                                                        <span class="badge bg-secondary"><i class="bi bi-cash me-1"></i>Tiền mặt</span>
                                                    </c:when>
                                                    <c:when test="${tx.phuongThuc == 'CHUYEN_KHOAN'}">
                                                        <span class="badge bg-primary"><i class="bi bi-qr-code me-1"></i>Chuyển khoản</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-info text-dark">${tx.phuongThuc}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small">
                                                ${not empty tx.nganHang ? tx.nganHang : (not empty tx.nhaCungCap ? tx.nhaCungCap : 'Nội bộ')}
                                            </td>
                                            <td class="small text-muted">
                                                ${tx.thoiGianGiaoDich}
                                            </td>
                                            <td class="fw-bold text-success text-nowrap">
                                                <fmt:formatNumber value="${tx.soTien}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${tx.trangThai == 'THANH_CONG'}">
                                                        <span class="badge bg-success">Thành công</span>
                                                    </c:when>
                                                    <c:when test="${tx.trangThai == 'CHO_XU_LY'}">
                                                        <span class="badge bg-warning text-dark">Chờ xử lý</span>
                                                    </c:when>
                                                    <c:when test="${tx.trangThai == 'HOAN_TIEN'}">
                                                        <span class="badge bg-secondary">Đã hoàn tiền</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-danger">${tx.trangThai}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end pe-3">
                                                <c:if test="${tx.trangThai == 'THANH_CONG'}">
                                                    <button type="button" class="btn btn-sm btn-outline-danger btn-refund-tx"
                                                            data-bs-toggle="modal" data-bs-target="#refundModal"
                                                            data-giao-dich-id="${tx.giaoDichId}"
                                                            data-amount="${tx.soTien}"
                                                            data-invoice-code="${tx.maHoaDon}"
                                                            data-patient="${tx.tenBenhNhan}">
                                                        <i class="bi bi-arrow-counterclockwise me-1"></i>Hoàn tiền
                                                    </button>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9" class="text-center py-5 text-muted">
                                            Chưa có giao dịch thanh toán nào được ghi nhận.
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- TAB 3: Danh sách Hoàn tiền gần đây -->
    <div class="tab-pane fade" id="refunds-pane" role="tabpanel">
        <div class="card card-custom shadow-sm">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-arrow-counterclockwise text-danger me-2"></i>Lịch sử Yêu cầu Hoàn tiền viện phí
                </h5>
                <span class="badge bg-light text-muted border">${empty refunds ? 0 : refunds.size()} bản ghi</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Mã hoàn tiền</th>
                                <th>Giao dịch gốc</th>
                                <th>Mã hóa đơn</th>
                                <th>Bệnh nhân</th>
                                <th>Số tiền hoàn</th>
                                <th>Lý do</th>
                                <th>Người duyệt</th>
                                <th>Thời gian</th>
                                <th class="text-end pe-3">Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty refunds}">
                                    <c:forEach var="rf" items="${refunds}">
                                        <tr>
                                            <td class="ps-3 fw-bold text-danger">
                                                ${not empty rf.maHoanTienNgoai ? rf.maHoanTienNgoai : ('RF #' += rf.hoanTienId)}
                                            </td>
                                            <td>GD #${rf.giaoDichId}</td>
                                            <td class="fw-bold text-primary">${rf.maHoaDon}</td>
                                            <td>${rf.tenBenhNhan}</td>
                                            <td class="fw-bold text-danger text-nowrap">
                                                - <fmt:formatNumber value="${rf.soTien}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td class="small text-muted" style="max-width: 250px;">
                                                ${rf.lyDo}
                                            </td>
                                            <td class="small">${not empty rf.nguoiDuyetTen ? rf.nguoiDuyetTen : 'Quản trị viên'}</td>
                                            <td class="small text-muted">${rf.thoiGianTao}</td>
                                            <td class="text-end pe-3">
                                                <span class="badge ${rf.trangThai == 'THANH_CONG' ? 'bg-success' : (rf.trangThai == 'CHO_XU_LY' ? 'bg-warning text-dark' : 'bg-danger')}">
                                                    ${rf.trangThai}
                                                </span>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9" class="text-center py-5 text-muted">
                                            Chưa có yêu cầu hoàn tiền nào.
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- ============================================================== -->
<!-- MODAL: Thu tiền mặt tại quầy (POST /admin/invoices/pay-cash)    -->
<!-- ============================================================== -->
<div class="modal fade" id="payCashModal" tabindex="-1" aria-labelledby="payCashModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content shadow">
            <form action="${pageContext.request.contextPath}/admin/invoices/pay-cash" method="POST">
                <div class="modal-header bg-success text-white">
                    <h5 class="modal-title fw-bold" id="payCashModalLabel">
                        <i class="bi bi-cash-stack me-2"></i>Thu tiền mặt tại quầy thu ngân
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="hoaDonId" id="payCashHoaDonId" required>
                    
                    <div class="alert alert-light border mb-3">
                        <div class="d-flex justify-content-between mb-1">
                            <span class="text-muted">Mã hóa đơn:</span>
                            <span class="fw-bold text-primary" id="payCashInvoiceCode">-</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Bệnh nhân:</span>
                            <span class="fw-bold text-dark" id="payCashPatientName">-</span>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="payCashSoTien" class="form-label fw-bold">Số tiền thu thực tế (VNĐ) <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <input type="number" class="form-control form-control-lg fw-bold text-success" id="payCashSoTien" name="soTien" 
                                   min="1000" step="1000" required placeholder="Nhập số tiền thu...">
                            <span class="input-group-text fw-bold">VNĐ</span>
                        </div>
                        <small class="text-muted">Mặc định là số tiền bệnh nhân cần phải thanh toán cho hóa đơn này.</small>
                    </div>

                    <div class="mb-3">
                        <label for="payCashGhiChu" class="form-label fw-medium">Ghi chú thu ngân</label>
                        <textarea class="form-control" id="payCashGhiChu" name="ghiChu" rows="2" 
                                  placeholder="Ví dụ: Thu tiền mặt tại quầy tầng 1, bệnh nhân gửi tiền thừa..."></textarea>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy bỏ</button>
                    <button type="submit" class="btn btn-success fw-semibold">
                        <i class="bi bi-check-circle me-1"></i>Xác nhận đã thu tiền
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ============================================================== -->
<!-- MODAL: Hoàn tiền giao dịch (POST /admin/invoices/refund)       -->
<!-- ============================================================== -->
<div class="modal fade" id="refundModal" tabindex="-1" aria-labelledby="refundModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content shadow">
            <form action="${pageContext.request.contextPath}/admin/invoices/refund" method="POST">
                <div class="modal-header bg-danger text-white">
                    <h5 class="modal-title fw-bold" id="refundModalLabel">
                        <i class="bi bi-arrow-counterclockwise me-2"></i>Tạo yêu cầu Hoàn tiền viện phí
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="refundGiaoDichSelect" class="form-label fw-bold">Chọn Giao dịch thanh toán gốc <span class="text-danger">*</span></label>
                        <select class="form-select" id="refundGiaoDichSelect" name="giaoDichId" required>
                            <option value="">-- Chọn giao dịch cần hoàn tiền --</option>
                            <c:forEach var="tx" items="${transactions}">
                                <c:if test="${tx.trangThai == 'THANH_CONG'}">
                                    <option value="${tx.giaoDichId}" data-amount="${tx.soTien}" data-invoice="${tx.maHoaDon}" data-patient="${tx.tenBenhNhan}">
                                        GD #${tx.giaoDichId} | HĐ: ${tx.maHoaDon} | ${tx.tenBenhNhan} | <fmt:formatNumber value="${tx.soTien}" type="number"/> đ (${tx.phuongThuc})
                                    </option>
                                </c:if>
                            </c:forEach>
                        </select>
                        <c:if test="${empty transactions}">
                            <small class="text-muted">Hiện chưa có danh sách giao dịch thành công để hoàn tiền.</small>
                        </c:if>
                    </div>

                    <div id="refundSelectedInfo" class="alert alert-light border mb-3 d-none">
                        <div class="small text-muted mb-1">Hóa đơn: <strong id="refundInvoiceText">-</strong></div>
                        <div class="small text-muted">Bệnh nhân: <strong id="refundPatientText">-</strong></div>
                    </div>

                    <div class="mb-3">
                        <label for="refundSoTien" class="form-label fw-bold">Số tiền hoàn (VNĐ) <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <input type="number" class="form-control form-control-lg fw-bold text-danger" id="refundSoTien" name="soTien" 
                                   min="1000" step="1000" required placeholder="Nhập số tiền hoàn...">
                            <span class="input-group-text fw-bold">VNĐ</span>
                        </div>
                        <small class="text-muted">Số tiền hoàn không được vượt quá số tiền của giao dịch gốc.</small>
                    </div>

                    <div class="mb-3">
                        <label for="refundLyDo" class="form-label fw-bold">Lý do hoàn tiền <span class="text-danger">*</span></label>
                        <textarea class="form-control" id="refundLyDo" name="lyDo" rows="3" required
                                  placeholder="Ví dụ: Bác sĩ chỉ định hủy dịch vụ xét nghiệm, bệnh nhân đổi gói khám..."></textarea>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-danger fw-semibold" onclick="return confirm('Bạn có chắc chắn muốn lập phiếu hoàn tiền cho giao dịch này?')">
                        <i class="bi bi-arrow-counterclockwise me-1"></i>Xác nhận hoàn tiền
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    // Xử lý modal Thu tiền mặt tại quầy
    const payCashModal = document.getElementById('payCashModal');
    if (payCashModal) {
        payCashModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (button) {
                const id = button.getAttribute('data-id');
                const code = button.getAttribute('data-code');
                const patient = button.getAttribute('data-patient');
                const amount = button.getAttribute('data-amount');

                document.getElementById('payCashHoaDonId').value = id || '';
                document.getElementById('payCashInvoiceCode').textContent = code || '-';
                document.getElementById('payCashPatientName').textContent = patient || 'Khách hàng';
                document.getElementById('payCashSoTien').value = amount ? Math.round(parseFloat(amount)) : '';
            }
        });
    }

    // Xử lý modal Hoàn tiền
    const refundModal = document.getElementById('refundModal');
    const refundSelect = document.getElementById('refundGiaoDichSelect');
    const refundAmountInput = document.getElementById('refundSoTien');
    const refundInfoBox = document.getElementById('refundSelectedInfo');
    const refundInvoiceText = document.getElementById('refundInvoiceText');
    const refundPatientText = document.getElementById('refundPatientText');

    function updateRefundSelectDetails() {
        if (!refundSelect) return;
        const selectedOpt = refundSelect.options[refundSelect.selectedIndex];
        if (selectedOpt && selectedOpt.value) {
            const amt = selectedOpt.getAttribute('data-amount');
            const inv = selectedOpt.getAttribute('data-invoice');
            const pat = selectedOpt.getAttribute('data-patient');
            if (amt && (!refundAmountInput.value || refundAmountInput.value === '0')) {
                refundAmountInput.value = Math.round(parseFloat(amt));
            }
            if (amt) {
                refundAmountInput.max = Math.round(parseFloat(amt));
            }
            if (refundInvoiceText) refundInvoiceText.textContent = inv || '-';
            if (refundPatientText) refundPatientText.textContent = pat || '-';
            if (refundInfoBox) refundInfoBox.classList.remove('d-none');
        } else {
            if (refundInfoBox) refundInfoBox.classList.add('d-none');
        }
    }

    if (refundSelect) {
        refundSelect.addEventListener('change', updateRefundSelectDetails);
    }

    if (refundModal) {
        refundModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (button) {
                const txId = button.getAttribute('data-giao-dich-id');
                const amt = button.getAttribute('data-amount');
                const invCode = button.getAttribute('data-invoice-code');
                const patName = button.getAttribute('data-patient');

                if (txId && refundSelect) {
                    refundSelect.value = txId;
                }
                if (amt && refundAmountInput) {
                    refundAmountInput.value = Math.round(parseFloat(amt));
                    refundAmountInput.max = Math.round(parseFloat(amt));
                }
                if (invCode && refundInvoiceText) refundInvoiceText.textContent = invCode;
                if (patName && refundPatientText) refundPatientText.textContent = patName;
                if (refundInfoBox) refundInfoBox.classList.remove('d-none');
            }
        });
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
