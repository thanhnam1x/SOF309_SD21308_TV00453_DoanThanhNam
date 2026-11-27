<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thông báo | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="notifications" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1"><i class="bi bi-bell text-primary me-2"></i>Trung tâm Thông báo</h3>
        <p class="text-muted mb-0">
            Cập nhật lịch hẹn, nhắc lịch khám và thông báo hệ thống
            <c:if test="${unreadCount > 0}">
                <span class="badge bg-danger ms-2">${unreadCount} chưa đọc</span>
            </c:if>
        </p>
    </div>
    <c:if test="${unreadCount > 0}">
        <form action="${pageContext.request.contextPath}/notifications" method="POST">
            <input type="hidden" name="action" value="markAllRead" />
            <button type="submit" class="btn btn-sm btn-outline-primary">
                <i class="bi bi-check2-all me-1"></i>Đánh dấu đã đọc tất cả
            </button>
        </form>
    </c:if>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show">
        <i class="bi bi-check-circle me-2"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="card card-custom p-3 p-md-4">
    <c:choose>
        <c:when test="${not empty notifications}">
            <div class="list-group list-group-flush">
                <c:forEach var="tb" items="${notifications}">
                    <div class="list-group-item px-2 py-3 ${tb.daDoc ? '' : 'bg-primary bg-opacity-10 rounded mb-2'}">
                        <div class="d-flex justify-content-between align-items-start gap-3">
                            <div class="flex-grow-1">
                                <div class="d-flex align-items-center gap-2 mb-1">
                                    <span class="badge ${tb.loaiThongBao == 'LICH_HEN' ? 'bg-primary' : (tb.loaiThongBao == 'NHAC_NHO' ? 'bg-warning text-dark' : 'bg-secondary')}">
                                        ${tb.loaiThongBao}
                                    </span>
                                    <h6 class="fw-bold mb-0">${tb.tieuDe}</h6>
                                    <c:if test="${not tb.daDoc}">
                                        <span class="badge rounded-pill bg-danger" style="font-size: 0.65rem;">Mới</span>
                                    </c:if>
                                </div>
                                <p class="mb-1 small text-dark">${tb.noiDung}</p>
                                <small class="text-muted">
                                    <i class="bi bi-clock me-1"></i>${tb.ngayTao}
                                    <c:if test="${tb.daDoc}"> • <i class="bi bi-check2 text-success"></i> Đã đọc</c:if>
                                </small>
                            </div>
                            <c:if test="${not tb.daDoc}">
                                <form action="${pageContext.request.contextPath}/notifications" method="POST">
                                    <input type="hidden" name="action" value="markRead" />
                                    <input type="hidden" name="thongBaoId" value="${tb.thongBaoId}" />
                                    <button type="submit" class="btn btn-sm btn-outline-primary text-nowrap">
                                        <i class="bi bi-check2"></i> Đã đọc
                                    </button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="text-center text-muted py-5">
                <i class="bi bi-bell-slash fs-1 d-block mb-2 opacity-50"></i>
                Bạn chưa có thông báo nào.
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
