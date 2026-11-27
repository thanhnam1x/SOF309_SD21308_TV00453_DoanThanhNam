<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Đặt lịch khám | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-book" />
</jsp:include>

<style>
    .booking-stepper {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 0.75rem;
    }
    @media (max-width: 767.98px) {
        .booking-stepper {
            grid-template-columns: repeat(2, 1fr);
        }
    }
    .stepper-item {
        display: flex;
        align-items: center;
        gap: 0.65rem;
        padding: 0.75rem 0.9rem;
        border-radius: 0.75rem;
        border: 1.5px solid #e2e8f0;
        background: #ffffff;
        transition: all 0.2s ease;
    }
    .stepper-item.is-active {
        border-color: var(--primary-color, #0ea5e9);
        background: #f0f9ff;
        box-shadow: 0 2px 8px rgba(14, 165, 233, 0.12);
    }
    .stepper-item.is-done {
        border-color: #10b981;
        background: #ecfdf5;
    }
    .stepper-circle {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: #e2e8f0;
        color: #64748b;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-weight: 700;
        font-size: 0.85rem;
        flex-shrink: 0;
        transition: all 0.2s ease;
    }
    .stepper-item.is-active .stepper-circle {
        background: var(--primary-dark, #0284c7);
        color: #fff;
    }
    .stepper-item.is-done .stepper-circle {
        background: #10b981;
        color: #fff;
    }
    .step-badge {
        width: 30px;
        height: 30px;
        border-radius: 50%;
        background: var(--primary-dark, #0284c7);
        color: #fff;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-weight: 700;
        font-size: 0.9rem;
        flex-shrink: 0;
    }
    .slot-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 0.75rem;
    }
    @media (max-width: 991.98px) {
        .slot-grid {
            grid-template-columns: repeat(3, 1fr);
        }
    }
    @media (max-width: 575.98px) {
        .slot-grid {
            grid-template-columns: repeat(2, 1fr);
        }
    }
    .slot-pill-input {
        display: none;
    }
    .slot-pill-label {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        width: 100%;
        height: 100%;
        padding: 0.7rem 0.6rem;
        border: 1.5px solid #cbd5e1;
        border-radius: 0.75rem;
        cursor: pointer;
        background: #fff;
        transition: all 0.18s ease;
        text-align: center;
    }
    .slot-pill-label:hover {
        border-color: var(--primary-color, #1d63d8);
        background: #f0f7ff;
        transform: translateY(-1px);
    }
    .slot-pill-input:checked + .slot-pill-label {
        border-color: var(--primary-color, #1d63d8);
        background: var(--primary-color, #1d63d8);
        color: #ffffff;
        box-shadow: 0 4px 12px rgba(29, 99, 216, 0.25);
    }
    .slot-pill-input:checked + .slot-pill-label .slot-date,
    .slot-pill-input:checked + .slot-pill-label .slot-sub {
        color: #dbeafe !important;
    }
    .slot-pill-input:disabled + .slot-pill-label {
        opacity: 0.55;
        cursor: not-allowed;
        background: #f1f5f9;
        border-style: dashed;
        transform: none;
    }
    .service-option-card {
        border: 1.5px solid #e2e8f0;
        border-radius: 0.75rem;
        padding: 0.85rem 1rem;
        cursor: pointer;
        transition: all 0.18s ease;
        background: #fff;
    }
    .service-option-card:hover {
        border-color: var(--primary-color, #0ea5e9);
        background: #f8fafc;
    }
    .service-option-card.is-selected {
        border-color: var(--primary-dark, #0284c7);
        background: #f0f9ff;
    }
    .reason-chip {
        font-size: 0.78rem;
        border-radius: 999px;
        cursor: pointer;
    }
</style>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Đặt lịch khám bệnh</h3>
        <p class="text-muted mb-0">Chọn bác sĩ, khung giờ thuận tiện và thanh toán tự động qua cổng VietQR SePay.</p>
    </div>
    <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-outline-secondary">
        <i class="bi bi-calendar-event me-1"></i>Lịch hẹn của tôi
    </a>
</div>

<c:set var="activeChuyenKhoaId" value="${not empty selectedChuyenKhoaId ? selectedChuyenKhoaId : param.chuyenKhoaId}" />
<c:set var="activeBacSiId" value="${not empty selectedBacSiId ? selectedBacSiId : param.bacSiId}" />
<c:set var="activeNgayKham" value="${not empty selectedNgayKham ? selectedNgayKham : param.ngayKham}" />
<c:set var="step1Done" value="${not empty activeBacSiId and not empty activeNgayKham}" />

<!-- 4-Step Visual Progress Bar -->
<div class="booking-stepper mb-4">
    <div class="stepper-item ${step1Done ? 'is-done' : 'is-active'}" id="stepperStep1">
        <span class="stepper-circle"><c:choose><c:when test="${step1Done}"><i class="bi bi-check-lg"></i></c:when><c:otherwise>1</c:otherwise></c:choose></span>
        <div class="min-w-0">
            <div class="fw-bold small text-truncate">1. Bác sĩ &amp; Ngày</div>
            <small class="text-muted d-block text-truncate" style="font-size: 0.72rem;">${step1Done ? 'Đã chọn lịch' : 'Chọn chuyên khoa'}</small>
        </div>
    </div>
    <div class="stepper-item ${step1Done ? 'is-active' : ''}" id="stepperStep2">
        <span class="stepper-circle" id="stepperCircle2">2</span>
        <div class="min-w-0">
            <div class="fw-bold small text-truncate">2. Khung giờ &amp; Dịch vụ</div>
            <small class="text-muted d-block text-truncate" id="stepperSub2" style="font-size: 0.72rem;">Chọn ca sáng / chiều</small>
        </div>
    </div>
    <div class="stepper-item" id="stepperStep3">
        <span class="stepper-circle" id="stepperCircle3">3</span>
        <div class="min-w-0">
            <div class="fw-bold small text-truncate">3. Triệu chứng</div>
            <small class="text-muted d-block text-truncate" style="font-size: 0.72rem;">Lý do đến khám</small>
        </div>
    </div>
    <div class="stepper-item" id="stepperStep4">
        <span class="stepper-circle">4</span>
        <div class="min-w-0">
            <div class="fw-bold small text-truncate">4. Xác nhận &amp; QR</div>
            <small class="text-muted d-block text-truncate" style="font-size: 0.72rem;">Thanh toán SePay</small>
        </div>
    </div>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
        <i class="bi bi-exclamation-triangle me-2"></i>${error}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>
<c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle me-2"></i>${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="row g-4">
    <div class="col-lg-8">
        <!-- STEP 1: Filter Chuyên khoa, Bác sĩ, Ngày khám -->
        <div class="card card-custom p-4 mb-4">
            <div class="d-flex align-items-center justify-content-between mb-3">
                <div class="d-flex align-items-center gap-2">
                    <span class="step-badge">1</span>
                    <h5 class="fw-bold mb-0">Chọn Chuyên khoa, Bác sĩ &amp; Ngày khám</h5>
                </div>
                <c:if test="${step1Done}">
                    <span class="badge bg-success bg-opacity-10 text-success"><i class="bi bi-check-circle me-1"></i>Đã chọn</span>
                </c:if>
            </div>

            <form id="filterForm" action="${pageContext.request.contextPath}/patient/book-appointment" method="GET">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label for="filterChuyenKhoa" class="form-label fw-medium">Chuyên khoa</label>
                        <select class="form-select" id="filterChuyenKhoa" name="chuyenKhoaId" onchange="document.getElementById('filterForm').submit()">
                            <option value="">-- Tất cả chuyên khoa --</option>
                            <c:forEach var="ck" items="${specialties}">
                                <option value="${ck.chuyenKhoaId}" ${activeChuyenKhoaId == ck.chuyenKhoaId ? 'selected' : ''}>
                                    ${ck.tenChuyenKhoa}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="filterBacSi" class="form-label fw-medium">Bác sĩ <span class="text-danger">*</span></label>
                        <select class="form-select" id="filterBacSi" name="bacSiId" onchange="document.getElementById('filterForm').submit()">
                            <option value="">-- Chọn bác sĩ --</option>
                            <c:forEach var="bs" items="${doctors}">
                                <option value="${bs.bacSiId}" ${activeBacSiId == bs.bacSiId ? 'selected' : ''}>
                                    ${bs.hocVi} ${bs.hoTen}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="filterNgayKham" class="form-label fw-medium">Ngày khám <span class="text-danger">*</span></label>
                        <input type="date" class="form-control" id="filterNgayKham" name="ngayKham"
                               value="${activeNgayKham}" onchange="document.getElementById('filterForm').submit()">
                    </div>

                    <div class="col-12 d-flex justify-content-between align-items-center pt-1">
                        <div class="d-flex flex-wrap gap-1">
                            <button type="button" class="btn btn-light border btn-sm" onclick="quickPickDate(0)">Hôm nay</button>
                            <button type="button" class="btn btn-light border btn-sm" onclick="quickPickDate(1)">Ngày mai</button>
                            <button type="button" class="btn btn-light border btn-sm" onclick="quickPickDate(2)">Ngày kia</button>
                        </div>
                        <button type="submit" class="btn btn-outline-primary btn-sm px-3">
                            <i class="bi bi-search me-1"></i>Tìm khung giờ trống
                        </button>
                    </div>
                </div>
            </form>
        </div>

        <!-- STEP 2 & 3: Booking POST Form -->
        <form id="bookingForm" action="${pageContext.request.contextPath}/patient/book-appointment" method="POST">
            <input type="hidden" name="chuyenKhoaId" value="${activeChuyenKhoaId}">
            <input type="hidden" name="bacSiId" value="${activeBacSiId}">
            <input type="hidden" name="ngayKham" value="${activeNgayKham}">

            <!-- STEP 2: Khung giờ khám & Dịch vụ -->
            <div class="card card-custom p-4 mb-4">
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <div class="d-flex align-items-center gap-2">
                        <span class="step-badge">2</span>
                        <h5 class="fw-bold mb-0">Chọn Khung giờ &amp; Dịch vụ khám</h5>
                    </div>
                    <c:if test="${not empty timeSlots}">
                        <div class="d-flex align-items-center gap-2 small text-muted">
                            <span><i class="bi bi-circle-fill text-success me-1" style="font-size:0.55rem;"></i>Còn trống</span>
                            <span><i class="bi bi-circle-fill text-primary me-1" style="font-size:0.55rem;"></i>Đang chọn</span>
                            <span><i class="bi bi-circle-fill text-secondary opacity-50 me-1" style="font-size:0.55rem;"></i>Đã kín</span>
                        </div>
                    </c:if>
                </div>

                <!-- Khung giờ khám chia Ca sáng / Ca chiều -->
                <div class="mb-4">
                    <c:choose>
                        <c:when test="${not empty timeSlots}">
                            <c:set var="hasMorning" value="false" />
                            <c:set var="hasAfternoon" value="false" />
                            <c:set var="morningStart" value="" />
                            <c:set var="morningEnd" value="" />
                            <c:set var="afternoonStart" value="" />
                            <c:set var="afternoonEnd" value="" />

                            <c:forEach var="slot" items="${timeSlots}">
                                <c:set var="rawStart" value="${fn:trim(slot.thoiGianBatDau)}" />
                                <c:set var="rawEnd" value="${fn:trim(slot.thoiGianKetThuc)}" />
                                <c:set var="tStart" value="${fn:contains(rawStart, 'T') ? fn:substringAfter(rawStart, 'T') : (fn:contains(rawStart, ' ') ? fn:substringAfter(rawStart, ' ') : rawStart)}" />
                                <c:set var="tEnd" value="${fn:contains(rawEnd, 'T') ? fn:substringAfter(rawEnd, 'T') : (fn:contains(rawEnd, ' ') ? fn:substringAfter(rawEnd, ' ') : rawEnd)}" />
                                <c:set var="hmStart" value="${fn:length(tStart) >= 5 ? fn:substring(tStart, 0, 5) : tStart}" />
                                <c:set var="hmEnd" value="${fn:length(tEnd) >= 5 ? fn:substring(tEnd, 0, 5) : tEnd}" />
                                <c:set var="hh" value="${fn:substring(hmStart, 0, 2)}" />
                                <c:choose>
                                    <c:when test="${hh == '05' or hh == '06' or hh == '07' or hh == '08' or hh == '09' or hh == '10' or hh == '11'}">
                                        <c:set var="hasMorning" value="true" />
                                        <c:if test="${empty morningStart}"><c:set var="morningStart" value="${hmStart}" /></c:if>
                                        <c:set var="morningEnd" value="${hmEnd}" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="hasAfternoon" value="true" />
                                        <c:if test="${empty afternoonStart}"><c:set var="afternoonStart" value="${hmStart}" /></c:if>
                                        <c:set var="afternoonEnd" value="${hmEnd}" />
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>

                            <c:if test="${hasMorning}">
                                <div class="mb-4">
                                    <div class="small fw-semibold text-muted mb-2">
                                        <i class="bi bi-brightness-high-fill text-warning me-1"></i>Ca sáng (${morningStart} - ${morningEnd})
                                    </div>
                                    <div class="slot-grid">
                                        <c:forEach var="slot" items="${timeSlots}">
                                            <c:set var="rawStart" value="${fn:trim(slot.thoiGianBatDau)}" />
                                            <c:set var="rawEnd" value="${fn:trim(slot.thoiGianKetThuc)}" />
                                            <c:set var="dateIso" value="${fn:contains(rawStart, 'T') ? fn:substringBefore(rawStart, 'T') : (fn:contains(rawStart, ' ') ? fn:substringBefore(rawStart, ' ') : '')}" />
                                            <c:set var="dateDisplay" value="${fn:length(dateIso) == 10 ? fn:substring(dateIso, 8, 10).concat('/').concat(fn:substring(dateIso, 5, 7)).concat('/').concat(fn:substring(dateIso, 0, 4)) : activeNgayKham}" />
                                            <c:set var="tStart" value="${fn:contains(rawStart, 'T') ? fn:substringAfter(rawStart, 'T') : (fn:contains(rawStart, ' ') ? fn:substringAfter(rawStart, ' ') : rawStart)}" />
                                            <c:set var="tEnd" value="${fn:contains(rawEnd, 'T') ? fn:substringAfter(rawEnd, 'T') : (fn:contains(rawEnd, ' ') ? fn:substringAfter(rawEnd, ' ') : rawEnd)}" />
                                            <c:set var="hmStart" value="${fn:length(tStart) >= 5 ? fn:substring(tStart, 0, 5) : tStart}" />
                                            <c:set var="hmEnd" value="${fn:length(tEnd) >= 5 ? fn:substring(tEnd, 0, 5) : tEnd}" />
                                            <c:set var="hh" value="${fn:substring(hmStart, 0, 2)}" />
                                            <c:if test="${hh == '05' or hh == '06' or hh == '07' or hh == '08' or hh == '09' or hh == '10' or hh == '11'}">
                                                <c:set var="conTrong" value="${slot.conTrong != null ? slot.conTrong : (slot.sucChua - slot.daDat)}" />
                                                <div class="h-100">
                                                    <input type="radio" class="slot-pill-input" name="khungGioId"
                                                           id="slot_${slot.khungGioId}" value="${slot.khungGioId}"
                                                           data-slot-label="${dateDisplay} • ${hmStart} - ${hmEnd}"
                                                           ${conTrong <= 0 ? 'disabled' : ''} required>
                                                    <label class="slot-pill-label" for="slot_${slot.khungGioId}">
                                                        <span class="slot-date text-muted mb-1" style="font-size: 0.72rem;">${dateDisplay}</span>
                                                        <span class="fw-bold" style="font-size: 0.92rem; letter-spacing: 0.01em;">${hmStart} - ${hmEnd}</span>
                                                        <small class="slot-sub ${conTrong > 0 ? 'text-success' : 'text-muted'} mt-1" style="font-size: 0.74rem;">
                                                            <c:choose>
                                                                <c:when test="${conTrong > 0}"><i class="bi bi-check2-circle me-1"></i>Còn ${conTrong} chỗ</c:when>
                                                                <c:otherwise><i class="bi bi-lock me-1"></i>Đã kín</c:otherwise>
                                                            </c:choose>
                                                        </small>
                                                    </label>
                                                </div>
                                            </c:if>
                                        </c:forEach>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${hasAfternoon}">
                                <div>
                                    <div class="small fw-semibold text-muted mb-2">
                                        <i class="bi bi-cloud-sun-fill text-primary me-1"></i>Ca chiều &amp; tối (${afternoonStart} - ${afternoonEnd})
                                    </div>
                                    <div class="slot-grid">
                                        <c:forEach var="slot" items="${timeSlots}">
                                            <c:set var="rawStart" value="${fn:trim(slot.thoiGianBatDau)}" />
                                            <c:set var="rawEnd" value="${fn:trim(slot.thoiGianKetThuc)}" />
                                            <c:set var="dateIso" value="${fn:contains(rawStart, 'T') ? fn:substringBefore(rawStart, 'T') : (fn:contains(rawStart, ' ') ? fn:substringBefore(rawStart, ' ') : '')}" />
                                            <c:set var="dateDisplay" value="${fn:length(dateIso) == 10 ? fn:substring(dateIso, 8, 10).concat('/').concat(fn:substring(dateIso, 5, 7)).concat('/').concat(fn:substring(dateIso, 0, 4)) : activeNgayKham}" />
                                            <c:set var="tStart" value="${fn:contains(rawStart, 'T') ? fn:substringAfter(rawStart, 'T') : (fn:contains(rawStart, ' ') ? fn:substringAfter(rawStart, ' ') : rawStart)}" />
                                            <c:set var="tEnd" value="${fn:contains(rawEnd, 'T') ? fn:substringAfter(rawEnd, 'T') : (fn:contains(rawEnd, ' ') ? fn:substringAfter(rawEnd, ' ') : rawEnd)}" />
                                            <c:set var="hmStart" value="${fn:length(tStart) >= 5 ? fn:substring(tStart, 0, 5) : tStart}" />
                                            <c:set var="hmEnd" value="${fn:length(tEnd) >= 5 ? fn:substring(tEnd, 0, 5) : tEnd}" />
                                            <c:set var="hh" value="${fn:substring(hmStart, 0, 2)}" />
                                            <c:if test="${not (hh == '05' or hh == '06' or hh == '07' or hh == '08' or hh == '09' or hh == '10' or hh == '11')}">
                                                <c:set var="conTrong" value="${slot.conTrong != null ? slot.conTrong : (slot.sucChua - slot.daDat)}" />
                                                <div class="h-100">
                                                    <input type="radio" class="slot-pill-input" name="khungGioId"
                                                           id="slot_${slot.khungGioId}" value="${slot.khungGioId}"
                                                           data-slot-label="${dateDisplay} • ${hmStart} - ${hmEnd}"
                                                           ${conTrong <= 0 ? 'disabled' : ''} required>
                                                    <label class="slot-pill-label" for="slot_${slot.khungGioId}">
                                                        <span class="slot-date text-muted mb-1" style="font-size: 0.72rem;">${dateDisplay}</span>
                                                        <span class="fw-bold" style="font-size: 0.92rem; letter-spacing: 0.01em;">${hmStart} - ${hmEnd}</span>
                                                        <small class="slot-sub ${conTrong > 0 ? 'text-success' : 'text-muted'} mt-1" style="font-size: 0.74rem;">
                                                            <c:choose>
                                                                <c:when test="${conTrong > 0}"><i class="bi bi-check2-circle me-1"></i>Còn ${conTrong} chỗ</c:when>
                                                                <c:otherwise><i class="bi bi-lock me-1"></i>Đã kín</c:otherwise>
                                                            </c:choose>
                                                        </small>
                                                    </label>
                                                </div>
                                            </c:if>
                                        </c:forEach>
                                    </div>
                                </div>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state-box border rounded-3 bg-light py-4">
                                <div class="empty-state-icon mb-2" style="width:48px;height:48px;font-size:1.3rem;">
                                    <i class="bi bi-calendar2-week"></i>
                                </div>
                                <div class="fw-semibold text-dark mb-1">Chưa có khung giờ hiển thị</div>
                                <div class="small text-muted">
                                    Vui lòng chọn <strong>Bác sĩ</strong> và <strong>Ngày khám</strong> ở Bước 1 để hệ thống tải các khung giờ trống.
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Dịch vụ khám (Multi-select) -->
                <div>
                    <label class="form-label fw-semibold mb-2">Dịch vụ khám &amp; Bảng giá</label>
                    <c:choose>
                        <c:when test="${not empty services}">
                            <div class="row g-2">
                                <c:forEach var="dv" items="${services}">
                                    <div class="col-md-6">
                                        <label class="service-option-card d-flex justify-content-between align-items-start gap-2 w-100 h-100">
                                            <div class="form-check mb-0">
                                                <input class="form-check-input service-checkbox" type="checkbox"
                                                       name="dichVuIds" value="${dv.dichVuId}"
                                                       data-price="${dv.donGia != null ? dv.donGia : 0}"
                                                       data-name="${dv.tenDichVu}">
                                                <div class="fw-semibold">${dv.tenDichVu}</div>
                                                <small class="text-muted"><i class="bi bi-clock me-1"></i>${dv.thoiLuongPhut != null ? dv.thoiLuongPhut : 30} phút</small>
                                            </div>
                                            <span class="fw-bold text-primary text-nowrap">
                                                <fmt:formatNumber value="${dv.donGia != null ? dv.donGia : 0}" type="number" groupingUsed="true" /> đ
                                            </span>
                                        </label>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="text-muted small">Chưa có dịch vụ nào được cấu hình cho chuyên khoa này.</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- STEP 3: Lý do khám & Triệu chứng -->
            <div class="card card-custom p-4 mb-4">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <span class="step-badge">3</span>
                    <h5 class="fw-bold mb-0">Thông tin sức khỏe &amp; Lý do khám</h5>
                </div>

                <div class="row g-3">
                    <div class="col-12">
                        <label for="lyDoKham" class="form-label fw-medium">Lý do khám <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="lyDoKham" name="lyDoKham"
                               placeholder="Ví dụ: Khám tổng quát, đau đầu, kiểm tra huyết áp..." required>
                        <div class="d-flex flex-wrap gap-1 mt-2">
                            <span class="badge bg-light text-secondary border reason-chip px-2 py-1" onclick="fillReason('Khám sức khỏe tổng quát')">+ Khám tổng quát</span>
                            <span class="badge bg-light text-secondary border reason-chip px-2 py-1" onclick="fillReason('Tái khám theo lịch hẹn bác sĩ')">+ Tái khám</span>
                            <span class="badge bg-light text-secondary border reason-chip px-2 py-1" onclick="fillReason('Đau đầu, mệt mỏi kéo dài')">+ Đau đầu / mệt mỏi</span>
                            <span class="badge bg-light text-secondary border reason-chip px-2 py-1" onclick="fillReason('Ho, đau họng, sốt nhẹ')">+ Ho / sốt</span>
                        </div>
                    </div>
                    <div class="col-12">
                        <label for="trieuChung" class="form-label fw-medium">Triệu chứng ban đầu / Tiền sử dị ứng</label>
                        <textarea class="form-control" id="trieuChung" name="trieuChung" rows="3"
                                  placeholder="Mô tả triệu chứng, thời gian khởi phát hoặc tiền sử dị ứng thuốc (nếu có)..."></textarea>
                    </div>
                </div>

                <div class="mt-4 d-flex flex-wrap align-items-center justify-content-between gap-2 pt-2 border-top">
                    <small class="text-muted">
                        <i class="bi bi-info-circle me-1"></i>Hỗ trợ đổi hoặc hủy lịch hẹn miễn phí trước giờ khám.
                    </small>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/patient/dashboard" class="btn btn-outline-secondary px-3">Hủy</a>
                        <button type="submit" class="btn btn-primary px-4 fw-semibold">
                            <i class="bi bi-qr-code me-2"></i>Xác nhận &amp; Thanh toán QR
                        </button>
                    </div>
                </div>
            </div>
        </form>
    </div>

    <!-- Live Summary Card -->
    <div class="col-lg-4">
        <div class="card card-custom p-4 sticky-top" style="top: 84px;">
            <h5 class="fw-bold border-bottom pb-2 mb-3"><i class="bi bi-receipt-cutoff text-primary me-2"></i>Tóm tắt đặt lịch</h5>

            <c:if test="${not empty patient}">
                <div class="mb-3 pb-3 border-bottom">
                    <div class="small text-muted">Bệnh nhân</div>
                    <div class="fw-semibold">${patient.hoTen}</div>
                    <small class="text-muted">Mã BN: ${patient.maBenhNhan}</small>
                </div>
            </c:if>

            <div class="vstack gap-2 small mb-3 pb-3 border-bottom">
                <div class="d-flex justify-content-between">
                    <span class="text-muted">Ngày khám:</span>
                    <span class="fw-semibold text-dark" id="summaryDate">${not empty activeNgayKham ? activeNgayKham : 'Chưa chọn'}</span>
                </div>
                <div class="d-flex justify-content-between">
                    <span class="text-muted">Khung giờ:</span>
                    <span class="fw-semibold text-primary" id="summarySlot">Chưa chọn giờ</span>
                </div>
            </div>

            <div class="mb-3">
                <div class="small text-muted mb-1">Dịch vụ đã chọn</div>
                <ul id="selectedServicesList" class="list-unstyled small mb-0 text-muted">
                    <li>Chưa chọn dịch vụ thêm (tính phí khám mặc định)</li>
                </ul>
            </div>

            <div class="border-top pt-3 d-flex justify-content-between align-items-center">
                <span class="fw-semibold">Tạm tính dịch vụ:</span>
                <span id="totalFeeDisplay" class="fs-4 fw-bold text-primary">0 đ</span>
            </div>
            <div class="small text-muted mt-2">
                <i class="bi bi-shield-check text-success me-1"></i>Tự động đối soát 24/7 qua cổng VietQR SePay.
            </div>
        </div>
    </div>
</div>

<script>
    function quickPickDate(offsetDays) {
        const d = new Date();
        d.setDate(d.getDate() + offsetDays);
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const input = document.getElementById('filterNgayKham');
        if (input) {
            input.value = yyyy + '-' + mm + '-' + dd;
            document.getElementById('filterForm').submit();
        }
    }

    function fillReason(text) {
        const input = document.getElementById('lyDoKham');
        if (input) {
            input.value = text;
            input.dispatchEvent(new Event('input'));
            input.focus();
        }
    }

    (function () {
        const checkboxes = document.querySelectorAll('.service-checkbox');
        const slotRadios = document.querySelectorAll('.slot-pill-input');
        const reasonInput = document.getElementById('lyDoKham');
        const totalEl = document.getElementById('totalFeeDisplay');
        const listEl = document.getElementById('selectedServicesList');
        const summarySlotEl = document.getElementById('summarySlot');

        const step2El = document.getElementById('stepperStep2');
        const step2Circle = document.getElementById('stepperCircle2');
        const step2Sub = document.getElementById('stepperSub2');
        const step3El = document.getElementById('stepperStep3');
        const step3Circle = document.getElementById('stepperCircle3');

        function updateSummary() {
            let total = 0;
            let itemsHtml = '';
            checkboxes.forEach(cb => {
                const card = cb.closest('.service-option-card');
                if (card) card.classList.toggle('is-selected', cb.checked);
                if (cb.checked) {
                    const price = parseFloat(cb.dataset.price || '0');
                    const name = cb.dataset.name || 'Dịch vụ';
                    total += price;
                    itemsHtml += '<li class="d-flex justify-content-between text-dark mb-1"><span>• ' +
                        name + '</span><span class="fw-semibold">' + price.toLocaleString('vi-VN') + ' đ</span></li>';
                }
            });
            totalEl.textContent = total.toLocaleString('vi-VN') + ' đ';
            listEl.innerHTML = itemsHtml || '<li>Tính theo giá khám tiêu chuẩn của bác sĩ</li>';
        }

        function updateStepper() {
            const checkedSlot = document.querySelector('.slot-pill-input:checked');
            if (checkedSlot) {
                const label = checkedSlot.dataset.slotLabel || 'Đã chọn';
                if (summarySlotEl) summarySlotEl.textContent = label;
                if (step2El) {
                    step2El.classList.remove('is-active');
                    step2El.classList.add('is-done');
                    step2Circle.innerHTML = '<i class="bi bi-check-lg"></i>';
                    step2Sub.textContent = label;
                }
                if (step3El && (!reasonInput || !reasonInput.value.trim())) {
                    step3El.classList.add('is-active');
                }
            }

            if (reasonInput && step3El) {
                if (reasonInput.value.trim().length > 0) {
                    step3El.classList.remove('is-active');
                    step3El.classList.add('is-done');
                    step3Circle.innerHTML = '<i class="bi bi-check-lg"></i>';
                } else {
                    step3El.classList.remove('is-done');
                    step3Circle.textContent = '3';
                }
            }
        }

        checkboxes.forEach(cb => cb.addEventListener('change', updateSummary));
        slotRadios.forEach(r => r.addEventListener('change', updateStepper));
        if (reasonInput) reasonInput.addEventListener('input', updateStepper);
        updateSummary();
    })();
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
