<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hóa đơn &amp; Thanh toán | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-invoices" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1"><i class="bi bi-receipt text-primary me-2"></i>Hóa đơn &amp; Thanh toán của tôi</h3>
        <p class="text-muted mb-0">Theo dõi danh sách viện phí, kiểm tra biên lai điện tử và thanh toán chuyển khoản qua VietQR SePay.</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-outline-secondary">
            <i class="bi bi-calendar-event me-1"></i>Lịch hẹn của tôi
        </a>
        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary">
            <i class="bi bi-calendar-plus me-1"></i>Đặt lịch khám mới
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

<!-- Thống kê nhanh hóa đơn -->
<c:set var="totalInvoices" value="${empty invoices ? 0 : invoices.size()}" />
<c:set var="paidCount" value="0" />
<c:set var="unpaidCount" value="0" />
<c:forEach var="inv" items="${invoices}">
    <c:choose>
        <c:when test="${inv.trangThai == 'DA_THANH_TOAN'}">
            <c:set var="paidCount" value="${paidCount + 1}" />
        </c:when>
        <c:when test="${inv.trangThai == 'CHUA_THANH_TOAN' or inv.trangThai == 'THANH_TOAN_MOT_PHAN'}">
            <c:set var="unpaidCount" value="${unpaidCount + 1}" />
        </c:when>
    </c:choose>
</c:forEach>

<div class="row g-3 mb-4">
    <div class="col-sm-6 col-lg-4">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex align-items-center">
                <div class="rounded-3 bg-primary bg-opacity-10 p-3 text-primary me-3">
                    <i class="bi bi-files fs-4"></i>
                </div>
                <div>
                    <span class="text-muted small d-block">Tổng số hóa đơn</span>
                    <h4 class="fw-bold text-dark mb-0">${totalInvoices}</h4>
                </div>
            </div>
        </div>
    </div>
    <div class="col-sm-6 col-lg-4">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex align-items-center">
                <div class="rounded-3 bg-success bg-opacity-10 p-3 text-success me-3">
                    <i class="bi bi-check2-circle fs-4"></i>
                </div>
                <div>
                    <span class="text-muted small d-block">Đã thanh toán</span>
                    <h4 class="fw-bold text-dark mb-0">${paidCount}</h4>
                </div>
            </div>
        </div>
    </div>
    <div class="col-sm-12 col-lg-4">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex align-items-center">
                <div class="rounded-3 bg-warning bg-opacity-10 p-3 text-warning me-3">
                    <i class="bi bi-hourglass-split fs-4"></i>
                </div>
                <div>
                    <span class="text-muted small d-block">Cần thanh toán</span>
                    <h4 class="fw-bold text-dark mb-0">${unpaidCount}</h4>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Bảng danh sách hóa đơn -->
<div class="card card-custom shadow-sm">
    <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <h5 class="fw-bold mb-0 text-dark">
            <i class="bi bi-list-check text-primary me-2"></i>Danh sách Hóa đơn khám &amp; Dịch vụ
        </h5>
        <span class="badge bg-light text-muted border">${totalInvoices} bản ghi</span>
    </div>
    <div class="card-body p-0">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th class="ps-3">Mã hóa đơn</th>
                        <th>Mã lịch hẹn</th>
                        <th>Ngày phát hành</th>
                        <th>Dịch vụ / Hạng mục</th>
                        <th>Tổng tiền</th>
                        <th>Đã thanh toán</th>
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
                                        <a href="${pageContext.request.contextPath}/patient/invoices/detail?id=${inv.hoaDonId}" class="text-decoration-none">
                                            ${inv.maHoaDon}
                                        </a>
                                    </td>
                                    <td>
                                        <span class="badge bg-light text-dark border">
                                            ${not empty inv.maLichHen ? inv.maLichHen : ('LH #' += inv.lichHenId)}
                                        </span>
                                    </td>
                                    <td class="text-muted small">
                                        ${inv.ngayPhatHanh}
                                    </td>
                                    <td>
                                        <span class="small text-secondary">
                                            ${not empty inv.dichVuList ? inv.dichVuList : (not empty inv.danhSachDichVu ? inv.danhSachDichVu : (not empty inv.ghiChu ? inv.ghiChu : 'Khám bệnh &amp; dịch vụ theo lịch'))}
                                        </span>
                                    </td>
                                    <td class="fw-bold text-nowrap">
                                        <fmt:formatNumber value="${inv.phaiThanhToan != null ? inv.phaiThanhToan : (inv.tongTien != null ? inv.tongTien : 0)}" type="number" groupingUsed="true" /> đ
                                    </td>
                                    <td class="text-nowrap ${inv.trangThai == 'DA_THANH_TOAN' ? 'text-success fw-semibold' : 'text-muted'}">
                                        <c:choose>
                                            <c:when test="${not empty inv.daThanhToan}">
                                                <fmt:formatNumber value="${inv.daThanhToan}" type="number" groupingUsed="true" /> đ
                                            </c:when>
                                            <c:when test="${inv.trangThai == 'DA_THANH_TOAN'}">
                                                <fmt:formatNumber value="${inv.phaiThanhToan != null ? inv.phaiThanhToan : inv.tongTien}" type="number" groupingUsed="true" /> đ
                                            </c:when>
                                            <c:otherwise>
                                                0 đ
                                            </c:otherwise>
                                        </c:choose>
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
                                                    <i class="bi bi-pie-chart me-1"></i>Thanh toán 1 phần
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
                                            <a href="${pageContext.request.contextPath}/patient/payment-qr?ma=${inv.maLichHen}" 
                                               class="btn btn-sm btn-primary me-1" title="Quét mã QR SePay để thanh toán tự động">
                                                <i class="bi bi-qr-code me-1"></i>Thanh toán QR SePay
                                            </a>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/patient/invoices/detail?id=${inv.hoaDonId}" 
                                           class="btn btn-sm btn-outline-info" title="Xem chi tiết và tải hóa đơn điện tử">
                                            <i class="bi bi-receipt me-1"></i>Xem chi tiết &amp; Hóa đơn điện tử
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="8" class="text-center py-5 text-muted">
                                    <i class="bi bi-receipt-cutoff fs-1 d-block mb-2 text-secondary opacity-50"></i>
                                    Bạn chưa có hóa đơn thanh toán nào trong hệ thống.
                                    <div class="mt-3">
                                        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-sm btn-primary">
                                            <i class="bi bi-calendar-plus me-1"></i>Đặt lịch khám ngay
                                        </a>
                                    </div>
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
