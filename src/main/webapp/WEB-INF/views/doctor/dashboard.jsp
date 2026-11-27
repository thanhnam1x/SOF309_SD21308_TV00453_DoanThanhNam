<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Bảng điều khiển Bác sĩ | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-dashboard" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">
            Xin chào, <c:out value="${doctor != null ? doctor.hocVi : 'Bác sĩ'}" /> <c:out value="${doctor != null ? doctor.hoTen : sessionScope.currentUser.tenDangNhap}" />
        </h3>
        <p class="text-muted mb-0">Tổng quan hoạt động khám chữa bệnh và hàng đợi phòng khám.</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/doctor/queue" class="btn btn-primary">
            <i class="bi bi-list-ol me-1"></i>Mở Hàng đợi khám
        </a>
        <a href="${pageContext.request.contextPath}/doctor/examination" class="btn btn-outline-primary">
            <i class="bi bi-clipboard2-pulse me-1"></i>Phòng khám bệnh
        </a>
    </div>
</div>

<!-- Thông báo mới cho Bác sĩ -->
<c:if test="${not empty requestScope.unreadNotifCount and requestScope.unreadNotifCount > 0}">
    <div class="alert alert-info border border-primary border-opacity-25 d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4 shadow-sm" role="alert">
        <div>
            <i class="bi bi-bell-fill text-primary me-2"></i>
            Bạn có <strong>${requestScope.unreadNotifCount} thông báo mới</strong> (lịch hẹn đã xác nhận &amp; thanh toán tự động vào hàng đợi).
        </div>
        <a href="${pageContext.request.contextPath}/notifications" class="btn btn-sm btn-primary fw-semibold">
            Xem thông báo &rarr;
        </a>
    </div>
</c:if>

<!-- KPI Cards (Soft UMC Care Style) -->
<div class="row g-3 mb-4">
    <div class="col-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/doctor/queue" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between gap-2">
                <div>
                    <div class="text-muted small fw-medium mb-1">Bệnh nhân chờ khám</div>
                    <div class="fs-2 fw-bold text-dark">${stats.waitingCount != null ? stats.waitingCount : 0}</div>
                </div>
                <div class="rounded-3 bg-warning bg-opacity-10 text-warning d-inline-flex align-items-center justify-content-center flex-shrink-0" style="width:48px;height:48px;">
                    <i class="bi bi-hourglass-split fs-4"></i>
                </div>
            </div>
        </a>
    </div>
    <div class="col-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/doctor/examination" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between gap-2">
                <div>
                    <div class="text-muted small fw-medium mb-1">Đang khám</div>
                    <div class="fs-2 fw-bold text-primary">${stats.examiningCount != null ? stats.examiningCount : 0}</div>
                </div>
                <div class="rounded-3 bg-primary bg-opacity-10 text-primary d-inline-flex align-items-center justify-content-center flex-shrink-0" style="width:48px;height:48px;">
                    <i class="bi bi-heart-pulse fs-4"></i>
                </div>
            </div>
        </a>
    </div>
    <div class="col-6 col-xl-3">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex align-items-center justify-content-between gap-2">
                <div>
                    <div class="text-muted small fw-medium mb-1">Đã khám hôm nay</div>
                    <div class="fs-2 fw-bold text-success">${stats.completedTodayCount != null ? stats.completedTodayCount : 0}</div>
                </div>
                <div class="rounded-3 bg-success bg-opacity-10 text-success d-inline-flex align-items-center justify-content-center flex-shrink-0" style="width:48px;height:48px;">
                    <i class="bi bi-check2-circle fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-6 col-xl-3">
        <a href="${pageContext.request.contextPath}/doctor/patient-history" class="card card-custom card-hover-lift p-3 h-100 text-decoration-none text-reset">
            <div class="d-flex align-items-center justify-content-between gap-2">
                <div>
                    <div class="text-muted small fw-medium mb-1">Tổng lượt khám / XN chờ</div>
                    <div class="fs-2 fw-bold text-dark">
                        ${stats.totalRecordsCount != null ? stats.totalRecordsCount : 0}
                        <span class="fs-6 text-muted fw-normal">/ ${stats.pendingLabsCount != null ? stats.pendingLabsCount : 0} XN</span>
                    </div>
                </div>
                <div class="rounded-3 bg-info bg-opacity-10 text-primary d-inline-flex align-items-center justify-content-center flex-shrink-0" style="width:48px;height:48px;">
                    <i class="bi bi-file-earmark-medical fs-4"></i>
                </div>
            </div>
        </a>
    </div>
</div>

<div class="row g-4">
    <!-- Hàng đợi gần nhất -->
    <div class="col-lg-7">
        <div class="card card-custom p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0"><i class="bi bi-people text-primary me-2"></i>Danh sách hàng đợi khám</h5>
                <a href="${pageContext.request.contextPath}/doctor/queue" class="small text-decoration-none">Xem tất cả &rarr;</a>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>STT</th>
                            <th>Bệnh nhân</th>
                            <th>Ngày khám</th>
                            <th>Trạng thái</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty queueItems}">
                                <c:forEach var="q" items="${queueItems}" end="6">
                                    <tr>
                                        <td><span class="badge bg-dark rounded-pill">#${q.soThuTu}</span></td>
                                        <td>
                                            <div class="fw-semibold">${q.tenBenhNhan}</div>
                                            <small class="text-muted">${q.maBenhNhan} • ${q.maLichHen}</small>
                                        </td>
                                        <td><small>${q.ngayKham}</small></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${q.trangThai == 'DANG_KHAM'}"><span class="badge bg-primary">Đang khám</span></c:when>
                                                <c:when test="${q.trangThai == 'DANG_GOI'}"><span class="badge bg-info text-dark">Đang gọi</span></c:when>
                                                <c:when test="${q.trangThai == 'DANG_CHO'}"><span class="badge bg-warning text-dark">Đang chờ</span></c:when>
                                                <c:when test="${q.trangThai == 'DA_KHAM'}"><span class="badge bg-success">Đã khám</span></c:when>
                                                <c:when test="${q.trangThai == 'BO_QUA'}"><span class="badge bg-secondary">Bỏ qua</span></c:when>
                                                <c:when test="${q.trangThai == 'HUY'}"><span class="badge bg-danger">Đã hủy / Từ chối</span></c:when>
                                                <c:otherwise><span class="badge bg-danger">${q.trangThai}</span></c:otherwise>
                                            </c:choose>
                                            <c:if test="${not empty q.trangThaiLichHen}">
                                                <div class="small text-muted mt-1" style="font-size: 0.72rem;">
                                                    Lịch:
                                                    <c:choose>
                                                        <c:when test="${q.trangThaiLichHen == 'DA_XAC_NHAN'}">Đã duyệt</c:when>
                                                        <c:when test="${q.trangThaiLichHen == 'DA_TIEP_NHAN'}">Đã tiếp nhận</c:when>
                                                        <c:when test="${q.trangThaiLichHen == 'DANG_KHAM'}">Đang khám</c:when>
                                                        <c:when test="${q.trangThaiLichHen == 'HOAN_THANH'}">Hoàn thành</c:when>
                                                        <c:when test="${q.trangThaiLichHen == 'TU_CHOI'}">Từ chối</c:when>
                                                        <c:when test="${q.trangThaiLichHen == 'DA_HUY'}">Đã hủy</c:when>
                                                        <c:otherwise>${q.trangThaiLichHen}</c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </c:if>
                                        </td>
                                        <td class="text-end">
                                            <c:choose>
                                                <c:when test="${q.trangThai == 'HUY'}">
                                                    <span class="text-muted small">Đã hủy</span>
                                                </c:when>
                                                <c:when test="${not empty q.benhAnId}">
                                                    <a href="${pageContext.request.contextPath}/doctor/examination?benhAnId=${q.benhAnId}"
                                                       class="btn btn-sm btn-outline-primary">Mở bệnh án</a>
                                                </c:when>
                                                <c:otherwise>
                                                    <form action="${pageContext.request.contextPath}/doctor/queue" method="POST" class="d-inline">
                                                        <input type="hidden" name="action" value="startExam" />
                                                        <input type="hidden" name="lichHenId" value="${q.lichHenId}" />
                                                        <button type="submit" class="btn btn-sm btn-primary">Khám ngay</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="5" class="text-center text-muted py-4">Chưa có bệnh nhân nào trong hàng đợi.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Lượt khám gần đây -->
    <div class="col-lg-5">
        <div class="card card-custom p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0"><i class="bi bi-journal-medical text-success me-2"></i>Lượt khám gần đây</h5>
                <a href="${pageContext.request.contextPath}/doctor/patient-history" class="small text-decoration-none">Tra cứu &rarr;</a>
            </div>
            <div class="list-group list-group-flush">
                <c:choose>
                    <c:when test="${not empty recentEncounters}">
                        <c:forEach var="enc" items="${recentEncounters}" end="5">
                            <a href="${pageContext.request.contextPath}/doctor/examination?benhAnId=${enc.benhAnId}"
                               class="list-group-item list-group-item-action px-0 py-3">
                                <div class="d-flex justify-content-between align-items-start">
                                    <div>
                                        <div class="fw-semibold">${enc.tenBenhNhan} <small class="text-muted">(${enc.maBenhAn})</small></div>
                                        <small class="text-muted d-block">${enc.lyDoKham}</small>
                                    </div>
                                    <span class="badge ${enc.trangThaiLuotKham == 'HOAN_THANH' ? 'bg-success' : 'bg-primary'}">
                                        ${enc.trangThaiLuotKham == 'HOAN_THANH' ? 'Hoàn thành' : 'Đang khám'}
                                    </span>
                                </div>
                            </a>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center text-muted py-4">Chưa có lượt khám nào.</div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
