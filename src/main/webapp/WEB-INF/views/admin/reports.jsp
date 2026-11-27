<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Báo cáo Doanh thu &amp; Viện phí | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="admin-reports" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1"><i class="bi bi-bar-chart-line text-primary me-2"></i>Báo cáo Doanh thu &amp; Thống kê Viện phí</h3>
        <p class="text-muted mb-0">Theo dõi doanh thu phòng khám theo chu kỳ thời gian, phân tích nguồn tiền (Tiền mặt / SePay) và hiệu quả dịch vụ.</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/admin/invoices" class="btn btn-outline-secondary">
            <i class="bi bi-receipt me-1"></i>Quản lý hóa đơn
        </a>
        <button onclick="window.print()" class="btn btn-outline-primary d-none d-sm-inline-flex align-items-center">
            <i class="bi bi-printer me-1"></i>In báo cáo
        </button>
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

<!-- Form chọn khoảng thời gian báo cáo (Date range picker) -->
<form action="${pageContext.request.contextPath}/admin/reports" method="GET" class="card card-custom p-3 mb-4 shadow-sm">
    <div class="row g-2 align-items-end">
        <div class="col-sm-6 col-md-3">
            <label for="fromDate" class="form-label fw-medium small text-muted">Từ ngày</label>
            <div class="input-group">
                <span class="input-group-text bg-white"><i class="bi bi-calendar-event text-muted"></i></span>
                <input type="date" class="form-control" id="fromDate" name="fromDate" 
                       value="${not empty param.fromDate ? param.fromDate : (not empty fromDate ? fromDate : revenueSummary.fromDate)}">
            </div>
        </div>
        <div class="col-sm-6 col-md-3">
            <label for="toDate" class="form-label fw-medium small text-muted">Đến ngày</label>
            <div class="input-group">
                <span class="input-group-text bg-white"><i class="bi bi-calendar-check text-muted"></i></span>
                <input type="date" class="form-control" id="toDate" name="toDate" 
                       value="${not empty param.toDate ? param.toDate : (not empty toDate ? toDate : revenueSummary.toDate)}">
            </div>
        </div>
        <div class="col-sm-12 col-md-4 d-flex gap-2">
            <button type="submit" class="btn btn-primary flex-grow-1">
                <i class="bi bi-filter me-1"></i>Xem báo cáo
            </button>
            <button type="button" class="btn btn-outline-secondary" onclick="setDateRange('today')" title="Hôm nay">Hôm nay</button>
            <button type="button" class="btn btn-outline-secondary" onclick="setDateRange('thisMonth')" title="Tháng này">Tháng này</button>
        </div>
        <div class="col-sm-12 col-md-2 text-md-end text-muted small">
            <span>Kỳ báo cáo: <strong class="text-dark">${not empty fromDate ? fromDate : (not empty param.fromDate ? param.fromDate : revenueSummary.fromDate)}</strong> đến <strong class="text-dark">${not empty toDate ? toDate : (not empty param.toDate ? param.toDate : revenueSummary.toDate)}</strong></span>
        </div>
    </div>
</form>

<c:set var="summary" value="${not empty revenueSummary ? revenueSummary : requestScope}" />

<!-- 4 Summary KPI Cards (Soft UMC Care Style) -->
<div class="row g-3 mb-4">
    <!-- Card 1: Tổng doanh thu thực tế -->
    <div class="col-sm-6 col-xl-3">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <span class="text-muted small fw-medium d-block mb-1">Tổng doanh thu</span>
                    <h3 class="fw-bold text-primary mb-1">
                        <fmt:formatNumber value="${summary.tongDoanhThu != null ? summary.tongDoanhThu : 0}" type="number" groupingUsed="true" /> <small class="fs-6">đ</small>
                    </h3>
                    <div class="small text-muted">
                        <i class="bi bi-check-circle text-success me-1"></i>Đã thu: <strong>${summary.soHoaDonDaThanhToan != null ? summary.soHoaDonDaThanhToan : 0}</strong> hóa đơn
                    </div>
                </div>
                <div class="rounded-3 bg-primary bg-opacity-10 p-2 px-3 text-primary">
                    <i class="bi bi-cash-stack fs-4"></i>
                </div>
            </div>
        </div>
    </div>

    <!-- Card 2: Tiền mặt tại quầy -->
    <div class="col-sm-6 col-xl-3">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <span class="text-muted small fw-medium d-block mb-1">Tiền mặt tại quầy</span>
                    <h3 class="fw-bold text-dark mb-1">
                        <fmt:formatNumber value="${summary.tongTienMat != null ? summary.tongTienMat : 0}" type="number" groupingUsed="true" /> <small class="fs-6">đ</small>
                    </h3>
                    <div class="small text-muted">
                        <i class="bi bi-shop text-success me-1"></i>Thu ngân trực tiếp
                    </div>
                </div>
                <div class="rounded-3 bg-success bg-opacity-10 p-2 px-3 text-success">
                    <i class="bi bi-cash fs-4"></i>
                </div>
            </div>
        </div>
    </div>

    <!-- Card 3: Chuyển khoản SePay / VietQR -->
    <div class="col-sm-6 col-xl-3">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <span class="text-muted small fw-medium d-block mb-1">Chuyển khoản SePay</span>
                    <h3 class="fw-bold text-dark mb-1">
                        <fmt:formatNumber value="${summary.tongChuyenKhoan != null ? summary.tongChuyenKhoan : 0}" type="number" groupingUsed="true" /> <small class="fs-6">đ</small>
                    </h3>
                    <div class="small text-muted">
                        <i class="bi bi-qr-code text-primary me-1"></i>VietQR tự động
                    </div>
                </div>
                <div class="rounded-3 bg-info bg-opacity-10 p-2 px-3 text-primary">
                    <i class="bi bi-bank fs-4"></i>
                </div>
            </div>
        </div>
    </div>

    <!-- Card 4: Tiền đã hoàn lại -->
    <div class="col-sm-6 col-xl-3">
        <div class="card card-custom p-3 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <span class="text-muted small fw-medium d-block mb-1">Tiền đã hoàn lại</span>
                    <h3 class="fw-bold text-dark mb-1">
                        <fmt:formatNumber value="${summary.tongHoanTien != null ? summary.tongHoanTien : 0}" type="number" groupingUsed="true" /> <small class="fs-6">đ</small>
                    </h3>
                    <div class="small text-muted">
                        <i class="bi bi-hourglass text-warning me-1"></i>Chờ thu: <strong>${summary.soHoaDonChuaThanhToan != null ? summary.soHoaDonChuaThanhToan : 0}</strong> HĐ
                    </div>
                </div>
                <div class="rounded-3 bg-danger bg-opacity-10 p-2 px-3 text-danger">
                    <i class="bi bi-arrow-counterclockwise fs-4"></i>
                </div>
            </div>
        </div>
    </div>
</div>

<c:set var="dailyList" value="${not empty summary.dailyRevenue ? summary.dailyRevenue : dailyRevenue}" />
<c:set var="topList" value="${not empty summary.topServices ? summary.topServices : topServices}" />

<!-- Biểu đồ trực quan Chart.js -->
<div class="row g-4 mb-4">
    <div class="col-lg-8">
        <div class="card card-custom p-4 shadow-sm h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-graph-up-arrow text-primary me-2"></i>Biểu đồ Xu hướng Doanh thu theo Ngày
                </h5>
                <span class="badge bg-primary bg-opacity-10 text-primary">VNĐ &amp; Số GD</span>
            </div>
            <c:choose>
                <c:when test="${not empty dailyList}">
                    <div style="position: relative; height: 280px;">
                        <canvas id="dailyRevenueChart"></canvas>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="empty-state-box py-4">
                        <div class="empty-state-icon"><i class="bi bi-bar-chart"></i></div>
                        <div class="fw-semibold text-dark">Chưa có dữ liệu biểu đồ trong kỳ này</div>
                        <small class="text-muted">Hãy chọn khoảng thời gian rộng hơn (ví dụ: Tháng này) để xem xu hướng doanh thu.</small>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="card card-custom p-4 shadow-sm h-100">
            <h5 class="fw-bold mb-3 text-dark">
                <i class="bi bi-pie-chart text-info me-2"></i>Cơ cấu Phương thức Thu
            </h5>
            <c:choose>
                <c:when test="${(summary.tongTienMat != null && summary.tongTienMat > 0) or (summary.tongChuyenKhoan != null && summary.tongChuyenKhoan > 0)}">
                    <div style="position: relative; height: 260px;" class="d-flex align-items-center justify-content-center">
                        <canvas id="paymentMethodChart"></canvas>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="empty-state-box py-4">
                        <div class="empty-state-icon"><i class="bi bi-pie-chart"></i></div>
                        <div class="fw-semibold text-dark">Chưa phát sinh thu ngân</div>
                        <small class="text-muted">Tỷ trọng Tiền mặt / VietQR sẽ tự động hiển thị khi có hóa đơn đã thanh toán.</small>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<div class="row g-4">
    <!-- Bảng 1: Bảng kê doanh thu theo ngày (dailyRevenue) -->
    <div class="col-lg-7">
        <div class="card card-custom shadow-sm h-100">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-calendar-range text-primary me-2"></i>Bảng kê Doanh thu theo Ngày
                </h5>
                <span class="badge bg-light text-muted border">${empty dailyList ? 0 : dailyList.size()} ngày ghi nhận</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Ngày</th>
                                <th class="text-center">Số giao dịch</th>
                                <th class="text-end">Doanh thu trong ngày</th>
                                <th class="text-end pe-3">Biểu đồ tỷ trọng</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty dailyList}">
                                    <c:forEach var="item" items="${dailyList}">
                                        <c:set var="percent" value="${summary.tongDoanhThu > 0 ? (item.doanhThu * 100 / summary.tongDoanhThu) : 0}" />
                                        <tr>
                                            <td class="ps-3 fw-semibold text-dark">
                                                <i class="bi bi-calendar3 me-1 text-muted"></i>${item.ngay}
                                            </td>
                                            <td class="text-center">
                                                <span class="badge bg-light text-dark border px-2 py-1">${item.soGiaoDich} GD</span>
                                            </td>
                                            <td class="text-end fw-bold text-success text-nowrap">
                                                <fmt:formatNumber value="${item.doanhThu}" type="number" groupingUsed="true" /> đ
                                            </td>
                                            <td class="text-end pe-3" style="min-width: 140px;">
                                                <div class="d-flex align-items-center justify-content-end gap-2">
                                                    <div class="progress flex-grow-1" style="height: 8px;">
                                                        <div class="progress-bar bg-success" role="progressbar" 
                                                             style="width: ${percent > 100 ? 100 : percent}%;"></div>
                                                    </div>
                                                    <small class="text-muted" style="width: 45px;"><fmt:formatNumber value="${percent}" maxFractionDigits="1" />%</small>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="4" class="text-center py-5 text-muted">
                                            <i class="bi bi-inbox fs-1 d-block mb-2 text-secondary opacity-50"></i>
                                            Không có dữ liệu giao dịch trong khoảng thời gian đã chọn.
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

    <!-- Bảng 2: Top dịch vụ đem lại doanh thu cao nhất (topServices) -->
    <div class="col-lg-5">
        <div class="card card-custom shadow-sm h-100">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h5 class="fw-bold mb-0 text-dark">
                    <i class="bi bi-award text-warning me-2"></i>Top Dịch vụ đem lại doanh thu cao nhất
                </h5>
                <c:set var="topList" value="${not empty summary.topServices ? summary.topServices : topServices}" />
                <span class="badge bg-light text-muted border">${empty topList ? 0 : topList.size()} dịch vụ</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th class="ps-3">Tên dịch vụ</th>
                                <th class="text-center">Số lượt</th>
                                <th class="text-end pe-3">Tổng thu (đ)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty topList}">
                                    <c:forEach var="svc" items="${topList}" varStatus="status">
                                        <tr>
                                            <td class="ps-3">
                                                <div class="d-flex align-items-center gap-2">
                                                    <span class="badge ${status.index == 0 ? 'bg-warning text-dark' : (status.index == 1 ? 'bg-secondary' : (status.index == 2 ? 'bg-danger' : 'bg-light text-dark border'))} rounded-circle px-2 py-1">
                                                        ${status.index + 1}
                                                    </span>
                                                    <span class="fw-semibold text-dark">${svc.tenHangMuc}</span>
                                                </div>
                                            </td>
                                            <td class="text-center">
                                                <span class="badge bg-light text-dark border px-2 py-1">${svc.soLuong}</span>
                                            </td>
                                            <td class="text-end pe-3 fw-bold text-primary text-nowrap">
                                                <fmt:formatNumber value="${svc.thanhTien}" type="number" groupingUsed="true" /> đ
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="3" class="text-center py-5 text-muted">
                                            Chưa có dữ liệu thống kê dịch vụ.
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

<!-- Thống kê Lịch hẹn, Tỷ lệ hủy & Hiệu suất Bác sĩ -->
<c:if test="${not empty appointmentAnalytics}">
    <div class="row g-4 mt-1 mb-4">
        <div class="col-lg-5">
            <div class="card card-custom p-4 shadow-sm h-100">
                <h5 class="fw-bold mb-3"><i class="bi bi-calendar-x text-danger me-2"></i>Tỷ lệ Lịch hẹn &amp; Hủy lịch</h5>
                <div class="row g-3 text-center">
                    <div class="col-6">
                        <div class="border rounded p-3 bg-light">
                            <div class="small text-muted">Tổng lịch hẹn</div>
                            <div class="fs-3 fw-bold text-primary">${appointmentAnalytics.totalAppointments}</div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="border rounded p-3 bg-light">
                            <div class="small text-muted">Đã hoàn thành</div>
                            <div class="fs-3 fw-bold text-success">${appointmentAnalytics.completedAppointments}</div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="border rounded p-3 bg-danger bg-opacity-10">
                            <div class="small text-danger fw-semibold">Tỷ lệ hủy lịch</div>
                            <div class="fs-3 fw-bold text-danger">${appointmentAnalytics.cancellationRate}%</div>
                            <small class="text-muted">(${appointmentAnalytics.cancelledAppointments} lịch hủy)</small>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="border rounded p-3 bg-warning bg-opacity-10">
                            <div class="small text-warning fw-semibold">Không đến khám</div>
                            <div class="fs-3 fw-bold text-warning">${appointmentAnalytics.noShowRate}%</div>
                            <small class="text-muted">(${appointmentAnalytics.noShowAppointments} lượt)</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-lg-7">
            <div class="card card-custom p-4 shadow-sm h-100">
                <h5 class="fw-bold mb-3"><i class="bi bi-person-badge text-primary me-2"></i>Thống kê Lượt khám theo Bác sĩ</h5>
                <div class="table-responsive">
                    <table class="table table-sm table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Bác sĩ</th>
                                <th class="text-center">Tổng lịch</th>
                                <th class="text-center">Hoàn thành</th>
                                <th class="text-center">Đã hủy</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="doc" items="${appointmentAnalytics.byDoctor}">
                                <tr>
                                    <td class="fw-semibold">${doc.hocVi} ${doc.tenBacSi}</td>
                                    <td class="text-center"><span class="badge bg-primary">${doc.tongLich}</span></td>
                                    <td class="text-center"><span class="badge bg-success">${doc.hoanThanh}</span></td>
                                    <td class="text-center"><span class="badge bg-danger">${doc.daHuy}</span></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</c:if>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.2/dist/chart.umd.min.js"></script>
<script>
    function setDateRange(type) {
        const today = new Date();
        const formatDate = (d) => {
            const year = d.getFullYear();
            const month = String(d.getMonth() + 1).padStart(2, '0');
            const day = String(d.getDate()).padStart(2, '0');
            return year + '-' + month + '-' + day;
        };

        const fromInput = document.getElementById('fromDate');
        const toInput = document.getElementById('toDate');

        if (type === 'today') {
            fromInput.value = formatDate(today);
            toInput.value = formatDate(today);
        } else if (type === 'thisMonth') {
            const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
            fromInput.value = formatDate(firstDay);
            toInput.value = formatDate(today);
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        if (!window.Chart) return;

        const dailyCanvas = document.getElementById('dailyRevenueChart');
        if (dailyCanvas) {
            const labels = [
                <c:forEach var="item" items="${dailyList}" varStatus="st">'${item.ngay}'${!st.last ? ',' : ''}</c:forEach>
            ];
            const revenues = [
                <c:forEach var="item" items="${dailyList}" varStatus="st">${item.doanhThu != null ? item.doanhThu : 0}${!st.last ? ',' : ''}</c:forEach>
            ];
            const txCounts = [
                <c:forEach var="item" items="${dailyList}" varStatus="st">${item.soGiaoDich != null ? item.soGiaoDich : 0}${!st.last ? ',' : ''}</c:forEach>
            ];

            new Chart(dailyCanvas, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: 'Doanh thu (VNĐ)',
                            data: revenues,
                            backgroundColor: 'rgba(14, 165, 233, 0.75)',
                            borderColor: '#0284c7',
                            borderWidth: 1,
                            borderRadius: 6,
                            yAxisID: 'y'
                        },
                        {
                            type: 'line',
                            label: 'Số giao dịch',
                            data: txCounts,
                            borderColor: '#10b981',
                            backgroundColor: '#10b981',
                            tension: 0.3,
                            pointRadius: 4,
                            yAxisID: 'y1'
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    interaction: { mode: 'index', intersect: false },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: (v) => Number(v).toLocaleString('vi-VN') + ' đ'
                            }
                        },
                        y1: {
                            beginAtZero: true,
                            position: 'right',
                            grid: { drawOnChartArea: false },
                            ticks: { precision: 0 }
                        }
                    }
                }
            });
        }

        const methodCanvas = document.getElementById('paymentMethodChart');
        if (methodCanvas) {
            const cashVal = Number('${summary.tongTienMat != null ? summary.tongTienMat : 0}');
            const qrVal = Number('${summary.tongChuyenKhoan != null ? summary.tongChuyenKhoan : 0}');
            const refundVal = Number('${summary.tongHoanTien != null ? summary.tongHoanTien : 0}');

            new Chart(methodCanvas, {
                type: 'doughnut',
                data: {
                    labels: ['Tiền mặt tại quầy', 'Chuyển khoản SePay', 'Đã hoàn tiền'],
                    datasets: [{
                        data: [cashVal, qrVal, refundVal],
                        backgroundColor: ['#10b981', '#0ea5e9', '#ef4444'],
                        borderWidth: 2,
                        borderColor: '#ffffff'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '62%',
                    plugins: {
                        legend: { position: 'bottom' }
                    }
                }
            });
        }
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
