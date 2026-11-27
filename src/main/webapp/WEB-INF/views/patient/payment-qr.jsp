<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="com.apolloclinic.config.AppConfig,java.math.BigDecimal" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thanh toán VietQR &amp; Xác nhận | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-appointments" />
</jsp:include>

<style>
    @keyframes pulseDot {
        0%, 100% { transform: scale(1); opacity: 1; }
        50% { transform: scale(1.35); opacity: 0.45; }
    }
    .pulse-dot {
        width: 9px;
        height: 9px;
        border-radius: 50%;
        background-color: #0284c7;
        display: inline-block;
        animation: pulseDot 1.6s infinite ease-in-out;
    }
    .qr-frame {
        background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
        border: 2px solid #bae6fd;
        border-radius: 1rem;
        padding: 1rem;
        display: inline-block;
        box-shadow: 0 8px 24px rgba(2, 132, 199, 0.1);
    }
    .bank-info-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 0.55rem 0.85rem;
        border-radius: 0.6rem;
        background: #f8fafc;
        border: 1px solid #e2e8f0;
    }
</style>

<%
    request.setAttribute("cfgBankBrand", AppConfig.getSepayBankBrand());
    request.setAttribute("cfgBankShort", AppConfig.getSepayBankShortName());
    request.setAttribute("cfgAccNo", AppConfig.getSepayAccountNumber());
    request.setAttribute("cfgAccHolder", AppConfig.getSepayAccountHolder());
%>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Thanh toán &amp; Xác nhận lịch hẹn</h3>
        <p class="text-muted mb-0">Quét mã VietQR qua ứng dụng ngân hàng để hoàn tất thanh toán tự động qua SePay.</p>
    </div>
    <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-outline-secondary">
        <i class="bi bi-arrow-left me-1"></i>Quay lại Lịch hẹn của tôi
    </a>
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

<c:choose>
    <c:when test="${not empty paymentInfo}">
        <c:set var="isPaid" value="${paymentInfo.trangThaiHoaDon == 'DA_THANH_TOAN'}" />
        <c:set var="qrImgUrl" value="https://img.vietqr.io/image/${cfgBankShort}-${cfgAccNo}-compact2.png?amount=${paymentInfo.phaiThanhToan}&addInfo=${paymentInfo.maLichHen}&accountName=${cfgAccHolder}" />

        <div class="row g-4 justify-content-center">
            <!-- Left: Booking Confirmation Card -->
            <div class="col-lg-6">
                <div class="card card-custom p-4 h-100">
                    <div class="d-flex justify-content-between align-items-start border-bottom pb-3 mb-3">
                        <div>
                            <span class="text-muted small d-block">Mã lịch hẹn</span>
                            <h4 class="fw-bold text-primary mb-0">${paymentInfo.maLichHen}</h4>
                        </div>
                        <c:choose>
                            <c:when test="${isPaid}">
                                <span class="badge bg-success fs-6 px-3 py-2">
                                    <i class="bi bi-check-circle-fill me-1"></i>Đã thanh toán
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-warning text-dark fs-6 px-3 py-2">
                                    <i class="bi bi-hourglass-split me-1"></i>Chờ thanh toán
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="vstack gap-3 mb-4">
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Bệnh nhân</span>
                            <span class="fw-semibold">${paymentInfo.tenBenhNhan}</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Bác sĩ phụ trách</span>
                            <span class="fw-semibold">${paymentInfo.tenBacSi}</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Thời gian khám</span>
                            <span class="fw-semibold">${paymentInfo.thoiGianBatDau}</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Mã hóa đơn</span>
                            <span class="fw-semibold">${not empty paymentInfo.maHoaDon ? paymentInfo.maHoaDon : '-'}</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Trạng thái lịch hẹn</span>
                            <span class="badge bg-info text-dark">${paymentInfo.trangThaiLichHen}</span>
                        </div>
                        <div class="d-flex justify-content-between align-items-center border-top pt-3">
                            <span class="fw-bold">Tổng tiền thanh toán</span>
                            <span class="fs-4 fw-bold text-danger">
                                <fmt:formatNumber value="${paymentInfo.phaiThanhToan != null ? paymentInfo.phaiThanhToan : 0}" type="number" groupingUsed="true" /> đ
                            </span>
                        </div>
                    </div>

                    <!-- Bank Transfer Quick-Copy Rows -->
                    <c:if test="${not isPaid}">
                        <div class="vstack gap-2 mb-3">
                            <div class="bank-info-row">
                                <div class="small">
                                    <span class="text-muted d-block" style="font-size:0.75rem;">Ngân hàng &amp; Số tài khoản (${cfgBankBrand})</span>
                                    <strong class="text-dark">${cfgAccNo}</strong>
                                    <span class="text-muted ms-1">• ${cfgAccHolder}</span>
                                </div>
                                <button type="button" class="btn btn-sm btn-outline-secondary py-1 px-2" data-copy="${cfgAccNo}">
                                    <i class="bi bi-copy me-1"></i>Sao chép
                                </button>
                            </div>
                            <div class="bank-info-row border-warning bg-warning bg-opacity-10">
                                <div class="small">
                                    <span class="text-muted d-block" style="font-size:0.75rem;">Nội dung chuyển khoản bắt buộc</span>
                                    <strong class="text-primary fs-6">${paymentInfo.maLichHen}</strong>
                                </div>
                                <button type="button" class="btn btn-sm btn-outline-primary py-1 px-2" data-copy="${paymentInfo.maLichHen}">
                                    <i class="bi bi-copy me-1"></i>Sao chép
                                </button>
                            </div>
                        </div>
                    </c:if>

                    <div class="alert ${isPaid ? 'alert-success' : 'alert-info'} mb-0 small">
                        <c:choose>
                            <c:when test="${isPaid}">
                                <i class="bi bi-patch-check-fill me-2"></i>
                                Lịch hẹn của bạn đã được thanh toán và xác nhận. Vui lòng đến trước giờ hẹn 15 phút để làm thủ tục tiếp đón.
                            </c:when>
                            <c:otherwise>
                                <i class="bi bi-info-circle me-2"></i>
                                Giữ nguyên nội dung <strong>${paymentInfo.maLichHen}</strong> khi chuyển khoản để cổng SePay tự động xác nhận ngay sau vài giây.
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- Right: SePay VietQR Payment Card -->
            <div class="col-lg-5">
                <div class="card card-custom p-4 text-center h-100 d-flex flex-column justify-content-between">
                    <div>
                        <h5 class="fw-bold mb-1">Quét mã VietQR</h5>
                        <p class="text-muted small mb-3">${cfgBankBrand} • ${cfgAccHolder}</p>

                        <c:choose>
                            <c:when test="${isPaid}">
                                <div class="py-4">
                                    <div class="bg-success bg-opacity-10 text-success rounded-circle d-inline-flex align-items-center justify-content-center mb-3"
                                         style="width: 96px; height: 96px;">
                                        <i class="bi bi-check-lg" style="font-size: 3rem;"></i>
                                    </div>
                                    <h5 class="fw-bold text-success">Đặt lịch &amp; Thanh toán thành công!</h5>
                                    <p class="text-muted small mb-0">Giao dịch đã được ghi nhận tự động trên hệ thống SePay.</p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="qr-frame mb-3">
                                    <img id="vietQrImage"
                                         src="${qrImgUrl}"
                                         alt="Mã QR Thanh toán SePay"
                                         class="img-fluid rounded"
                                         style="max-width: 245px;">
                                </div>

                                <div class="d-flex justify-content-center align-items-center gap-2 small text-primary fw-medium mb-3">
                                    <span class="pulse-dot"></span>
                                    <span>Đang chờ quét mã (<span id="qrCountdown">15:00</span>)</span>
                                </div>

                                <div class="d-flex justify-content-center gap-2 mb-3">
                                    <button type="button" class="btn btn-sm btn-outline-secondary"
                                            onclick="downloadQrImage('${qrImgUrl}', 'VietQR_${paymentInfo.maLichHen}.png')">
                                        <i class="bi bi-download me-1"></i>Tải ảnh mã QR
                                    </button>
                                    <button type="button" class="btn btn-sm btn-outline-secondary"
                                            data-copy="${paymentInfo.phaiThanhToan}">
                                        <i class="bi bi-cash me-1"></i>Chép số tiền
                                    </button>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="mt-2">
                        <c:if test="${not isPaid}">
                            <form action="${pageContext.request.contextPath}/patient/payment-qr" method="POST" class="mb-2">
                                <input type="hidden" name="action" value="simulateWebhook">
                                <input type="hidden" name="ma" value="${paymentInfo.maLichHen}">
                                <input type="hidden" name="maLichHen" value="${paymentInfo.maLichHen}">
                                <input type="hidden" name="amount" value="${paymentInfo.phaiThanhToan}">
                                <button type="submit" class="btn btn-success w-100 fw-semibold">
                                    <i class="bi bi-lightning-charge me-1"></i>Mô phỏng xác nhận thanh toán SePay (Demo)
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/patient/payment-qr?ma=${paymentInfo.maLichHen}"
                               class="btn btn-outline-primary btn-sm w-100">
                                <i class="bi bi-arrow-clockwise me-1"></i>Kiểm tra lại trạng thái thanh toán
                            </a>
                        </c:if>
                        <c:if test="${isPaid}">
                            <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-primary w-100 fw-semibold">
                                <i class="bi bi-calendar-check me-1"></i>Xem lịch hẹn của tôi
                            </a>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card card-custom empty-state-box">
            <div class="empty-state-icon"><i class="bi bi-qr-code-scan"></i></div>
            <h5 class="fw-bold text-dark">Không tìm thấy thông tin thanh toán</h5>
            <p class="text-muted mb-3">Mã lịch hẹn không tồn tại hoặc chưa có hóa đơn được khởi tạo.</p>
            <div>
                <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-primary">Về danh sách lịch hẹn</a>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<script>
    async function downloadQrImage(url, filename) {
        try {
            const resp = await fetch(url, { mode: 'cors' });
            const blob = await resp.blob();
            const blobUrl = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = blobUrl;
            a.download = filename || 'ApolloClinic_VietQR.png';
            document.body.appendChild(a);
            a.click();
            a.remove();
            URL.revokeObjectURL(blobUrl);
            if (window.ApolloUI) ApolloUI.toast('Đã tải ảnh mã QR về thiết bị!', 'success');
        } catch (err) {
            window.open(url, '_blank');
        }
    }

    (function () {
        const timerEl = document.getElementById('qrCountdown');
        if (!timerEl) return;
        let remain = 15 * 60;
        setInterval(() => {
            if (remain > 0) remain--;
            const m = String(Math.floor(remain / 60)).padStart(2, '0');
            const s = String(remain % 60).padStart(2, '0');
            timerEl.textContent = m + ':' + s;
        }, 1000);
    })();
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
