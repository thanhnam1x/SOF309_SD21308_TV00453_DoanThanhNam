<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hàng đợi khám bệnh | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-queue" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Hàng đợi khám bệnh</h3>
        <p class="text-muted mb-0">Điều phối bệnh nhân chờ khám, gọi số thứ tự và bắt đầu phiên khám bệnh.</p>
    </div>
    <form class="d-flex gap-2 align-items-center" method="GET" action="${pageContext.request.contextPath}/doctor/queue">
        <input type="date" class="form-control form-control-sm" name="ngayKham" value="${selectedDate}" />
        <button type="submit" class="btn btn-sm btn-primary text-nowrap"><i class="bi bi-funnel me-1"></i>Lọc ngày</button>
        <c:if test="${not empty selectedDate}">
            <a href="${pageContext.request.contextPath}/doctor/queue" class="btn btn-sm btn-outline-secondary text-nowrap">Tất cả</a>
        </c:if>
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

<div class="row g-4">
    <!-- Bảng hàng đợi chính -->
    <div class="col-lg-8">
        <div class="card card-custom p-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h5 class="fw-bold mb-0"><i class="bi bi-list-ol text-primary me-2"></i>Danh sách bệnh nhân trong hàng đợi</h5>
                <div class="input-group input-group-sm live-search-box">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-search text-muted"></i></span>
                    <input type="text" class="form-control border-start-0" placeholder="Lọc nhanh tên / mã BN / STT..."
                           data-table-search="#doctorQueueTable">
                </div>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle" id="doctorQueueTable">
                    <thead class="table-light">
                        <tr>
                            <th>STT</th>
                            <th>Bệnh nhân</th>
                            <th>Lý do khám / Triệu chứng</th>
                            <th>Check-in</th>
                            <th>Trạng thái</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty queueItems}">
                                <c:forEach var="q" items="${queueItems}">
                                    <tr>
                                        <td>
                                            <span class="badge bg-primary rounded-pill fs-6 px-3">#${q.soThuTu}</span>
                                            <div class="small text-muted mt-1">${q.ngayKham}</div>
                                        </td>
                                        <td>
                                            <div class="fw-bold">${q.tenBenhNhan}</div>
                                            <small class="text-muted">${q.maBenhNhan} • ${q.maLichHen}</small>
                                            <c:if test="${not empty q.soDienThoai}">
                                                <div class="small text-muted"><i class="bi bi-telephone me-1"></i>${q.soDienThoai}</div>
                                            </c:if>
                                        </td>
                                        <td>
                                            <div class="small fw-medium">${q.lyDoKham}</div>
                                            <c:if test="${not empty q.trieuChung}">
                                                <small class="text-muted">${q.trieuChung}</small>
                                            </c:if>
                                        </td>
                                        <td>
                                            <small><fmt:formatDate value="${q.thoiGianCheckin}" pattern="HH:mm dd/MM" /></small>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${q.trangThai == 'DANG_KHAM'}"><span class="badge bg-primary">Đang khám</span></c:when>
                                                <c:when test="${q.trangThai == 'DANG_GOI'}"><span class="badge bg-info text-dark">Đang gọi</span></c:when>
                                                <c:when test="${q.trangThai == 'DANG_CHO'}"><span class="badge bg-warning text-dark">Đang chờ</span></c:when>
                                                <c:when test="${q.trangThai == 'DA_KHAM'}"><span class="badge bg-success">Đã khám</span></c:when>
                                                <c:when test="${q.trangThai == 'BO_QUA'}"><span class="badge bg-secondary">Bỏ qua</span></c:when>
                                                <c:otherwise><span class="badge bg-danger">Đã hủy / Từ chối</span></c:otherwise>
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
                                            <div class="d-flex justify-content-end flex-wrap gap-1">
                                                <c:if test="${q.trangThai == 'DANG_CHO'}">
                                                    <form action="${pageContext.request.contextPath}/doctor/queue" method="POST" class="d-inline">
                                                        <input type="hidden" name="action" value="call" />
                                                        <input type="hidden" name="hangDoiId" value="${q.hangDoiId}" />
                                                        <input type="hidden" name="ngayKham" value="${selectedDate}" />
                                                        <button type="submit" class="btn btn-sm btn-outline-info" title="Gọi bệnh nhân">
                                                            <i class="bi bi-megaphone"></i>
                                                        </button>
                                                    </form>
                                                </c:if>

                                                <c:if test="${q.trangThai == 'DANG_CHO' || q.trangThai == 'DANG_GOI' || q.trangThai == 'BO_QUA'}">
                                                    <form action="${pageContext.request.contextPath}/doctor/queue" method="POST" class="d-inline">
                                                        <input type="hidden" name="action" value="startExam" />
                                                        <input type="hidden" name="lichHenId" value="${q.lichHenId}" />
                                                        <button type="submit" class="btn btn-sm btn-primary">
                                                            <i class="bi bi-play-fill"></i> Khám
                                                        </button>
                                                    </form>
                                                </c:if>

                                                <c:if test="${q.trangThai == 'DANG_KHAM' || q.trangThai == 'DA_KHAM'}">
                                                    <c:if test="${not empty q.benhAnId}">
                                                        <a href="${pageContext.request.contextPath}/doctor/examination?benhAnId=${q.benhAnId}"
                                                           class="btn btn-sm ${q.trangThai == 'DANG_KHAM' ? 'btn-success' : 'btn-outline-secondary'}">
                                                            <i class="bi bi-clipboard2-pulse me-1"></i>${q.trangThai == 'DANG_KHAM' ? 'Tiếp tục khám' : 'Xem bệnh án'}
                                                        </a>
                                                    </c:if>
                                                </c:if>

                                                <c:if test="${q.trangThai == 'DANG_CHO' || q.trangThai == 'DANG_GOI'}">
                                                    <form action="${pageContext.request.contextPath}/doctor/queue" method="POST" class="d-inline">
                                                        <input type="hidden" name="action" value="skip" />
                                                        <input type="hidden" name="hangDoiId" value="${q.hangDoiId}" />
                                                        <input type="hidden" name="ngayKham" value="${selectedDate}" />
                                                        <button type="submit" class="btn btn-sm btn-outline-secondary" title="Qua lượt">
                                                            <i class="bi bi-skip-forward"></i>
                                                        </button>
                                                    </form>
                                                </c:if>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center text-muted py-5">
                                        <i class="bi bi-inbox fs-2 d-block mb-2 opacity-50"></i>
                                        Chưa có bệnh nhân nào trong hàng đợi cho bộ lọc hiện tại.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Cột tiếp nhận Check-in từ lịch hẹn -->
    <div class="col-lg-4">
        <div class="card card-custom p-4">
            <h5 class="fw-bold mb-2"><i class="bi bi-person-plus text-success me-2"></i>Tiếp nhận Check-in</h5>
            <p class="small text-muted mb-3">Các lịch hẹn đã đặt của bạn chưa vào hàng đợi khám.</p>
            <c:choose>
                <c:when test="${not empty eligibleAppointments}">
                    <div class="d-flex flex-column gap-2">
                        <c:forEach var="app" items="${eligibleAppointments}">
                            <div class="border rounded p-3 bg-light">
                                <div class="d-flex justify-content-between align-items-start mb-1">
                                    <div>
                                        <div class="fw-bold">${app.tenBenhNhan}</div>
                                        <small class="text-muted">${app.maBenhNhan} • ${app.maLichHen}</small>
                                    </div>
                                    <span class="badge bg-info text-dark">${app.trangThai}</span>
                                </div>
                                <div class="small text-muted mb-2">${app.lyDoKham}</div>
                                <form action="${pageContext.request.contextPath}/doctor/queue" method="POST">
                                    <input type="hidden" name="action" value="checkin" />
                                    <input type="hidden" name="lichHenId" value="${app.lichHenId}" />
                                    <input type="hidden" name="ngayKham" value="${selectedDate}" />
                                    <button type="submit" class="btn btn-sm btn-success w-100">
                                        <i class="bi bi-box-arrow-in-right me-1"></i>Đưa vào hàng đợi
                                    </button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="text-center text-muted py-4 small">
                        Tất cả lịch hẹn hiện tại đã được tiếp nhận.
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
