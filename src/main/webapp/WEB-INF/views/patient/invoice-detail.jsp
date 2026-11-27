<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Chi tiết Hóa đơn điện tử | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-invoices" />
</jsp:include>

<style>
@media print {
    body * {
        visibility: hidden;
    }
    #invoice-print-area, #invoice-print-area * {
        visibility: visible;
    }
    #invoice-print-area {
        position: absolute;
        left: 0;
        top: 0;
        width: 100%;
        margin: 0;
        padding: 20px;
        box-shadow: none !important;
        border: none !important;
    }
    .no-print {
        display: none !important;
    }
}
</style>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2 no-print">
    <div>
        <h3 class="fw-bold mb-1"><i class="bi bi-file-earmark-medical text-primary me-2"></i>Chi tiết Hóa đơn điện tử</h3>
        <p class="text-muted mb-0">Hóa đơn giá trị gia tăng dịch vụ khám chữa bệnh tại Hệ thống Phòng khám Apollo Clinic.</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/patient/invoices" class="btn btn-outline-secondary">
            <i class="bi bi-arrow-left me-1"></i>Danh sách hóa đơn
        </a>
        <button onclick="window.print()" class="btn btn-outline-primary">
            <i class="bi bi-printer me-1"></i>In / Tải PDF
        </button>
        <c:if test="${invoice.trangThai == 'CHUA_THANH_TOAN' or invoice.trangThai == 'THANH_TOAN_MOT_PHAN'}">
            <a href="${pageContext.request.contextPath}/patient/payment-qr?ma=${invoice.maLichHen}" class="btn btn-primary">
                <i class="bi bi-qr-code me-1"></i>Thanh toán VietQR SePay
            </a>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${not empty invoice}">
        <div id="invoice-print-area" class="card card-custom shadow-sm p-4 p-md-5 mb-5 mx-auto" style="max-width: 900px; background: #ffffff;">
            <!-- Header Hóa đơn điện tử -->
            <div class="row align-items-center border-bottom pb-4 mb-4">
                <div class="col-sm-7">
                    <div class="apollo-logo mb-2">
                        <span class="apollo-logo-title fs-3 fw-black text-primary">APOLLO CLINIC</span>
                        <span class="apollo-logo-tagline text-muted d-block small">HỆ THỐNG PHÒNG KHÁM ĐA KHOA CHẤT LƯỢNG CAO</span>
                    </div>
                    <div class="text-muted small">
                        <div><i class="bi bi-geo-alt me-1"></i>Địa chỉ: Tòa nhà FPT Polytechnic, Phố Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</div>
                        <div><i class="bi bi-telephone me-1"></i>Hotline: 1900 6868 | Email: contact@apolloclinic.vn</div>
                        <div><i class="bi bi-building me-1"></i>Mã số thuế: 0109988776</div>
                    </div>
                </div>
                <div class="col-sm-5 text-sm-end mt-3 mt-sm-0">
                    <h4 class="fw-bold text-uppercase text-secondary mb-1">HÓA ĐƠN ĐIỆN TỬ</h4>
                    <div class="text-muted small">Ký hiệu: <strong>1C26TAC</strong> | Số: <span class="fw-bold text-primary">${invoice.maHoaDon}</span></div>
                    <div class="text-muted small">Ngày lập: ${invoice.ngayPhatHanh}</div>
                    <div class="mt-2">
                        <c:choose>
                            <c:when test="${invoice.trangThai == 'DA_THANH_TOAN'}">
                                <span class="badge bg-success fs-6 px-3 py-1">
                                    <i class="bi bi-check-circle-fill me-1"></i>ĐÃ THANH TOÁN
                                </span>
                            </c:when>
                            <c:when test="${invoice.trangThai == 'CHUA_THANH_TOAN'}">
                                <span class="badge bg-warning text-dark fs-6 px-3 py-1">
                                    <i class="bi bi-clock-history me-1"></i>CHƯA THANH TOÁN
                                </span>
                            </c:when>
                            <c:when test="${invoice.trangThai == 'THANH_TOAN_MOT_PHAN'}">
                                <span class="badge bg-info text-dark fs-6 px-3 py-1">
                                    <i class="bi bi-pie-chart-fill me-1"></i>THANH TOÁN 1 PHẦN
                                </span>
                            </c:when>
                            <c:when test="${invoice.trangThai == 'DA_HOAN_TIEN'}">
                                <span class="badge bg-secondary fs-6 px-3 py-1">
                                    <i class="bi bi-arrow-counterclockwise me-1"></i>ĐÃ HOÀN TIỀN
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-danger fs-6 px-3 py-1">${invoice.trangThai}</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- Thông tin khách hàng & Lịch khám -->
            <div class="row g-3 mb-4 bg-light p-3 rounded-3">
                <div class="col-md-6">
                    <div class="fw-semibold text-secondary small text-uppercase mb-2">Thông tin Bệnh nhân:</div>
                    <div class="fw-bold text-dark fs-5">${not empty invoice.tenBenhNhan ? invoice.tenBenhNhan : 'Khách hàng'}</div>
                    <div class="text-muted small mt-1">Mã bệnh nhân: <strong>#BN-${invoice.benhNhanId}</strong></div>
                    <c:if test="${not empty invoice.soDienThoai}">
                        <div class="text-muted small">Số điện thoại: <strong>${invoice.soDienThoai}</strong></div>
                    </c:if>
                </div>
                <div class="col-md-6">
                    <div class="fw-semibold text-secondary small text-uppercase mb-2">Thông tin Lịch hẹn:</div>
                    <div>Mã lịch hẹn: <span class="badge bg-white text-primary border fw-bold">${invoice.maLichHen}</span></div>
                    <c:if test="${not empty invoice.tenBacSi}">
                        <div class="text-muted small mt-1">Bác sĩ phụ trách: <strong>${invoice.tenBacSi}</strong></div>
                    </c:if>
                    <c:if test="${not empty invoice.nguoiTaoTen}">
                        <div class="text-muted small">Nhân viên tạo phiếu: <strong>${invoice.nguoiTaoTen}</strong></div>
                    </c:if>
                </div>
            </div>

            <!-- Bảng chi tiết dịch vụ -->
            <div class="table-responsive mb-4">
                <table class="table table-bordered align-middle">
                    <thead class="table-light text-center">
                        <tr>
                            <th style="width: 50px;">STT</th>
                            <th>Tên dịch vụ / Hạng mục khám</th>
                            <th style="width: 100px;">Số lượng</th>
                            <th style="width: 150px;">Đơn giá (đ)</th>
                            <th style="width: 160px;">Thành tiền (đ)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty invoice.items}">
                                <c:forEach var="item" items="${invoice.items}" varStatus="status">
                                    <tr>
                                        <td class="text-center">${status.index + 1}</td>
                                        <td class="fw-semibold text-dark">${item.tenHangMuc}</td>
                                        <td class="text-center">${item.soLuong}</td>
                                        <td class="text-end">
                                            <fmt:formatNumber value="${item.donGia}" type="number" groupingUsed="true" />
                                        </td>
                                        <td class="text-end fw-bold">
                                            <fmt:formatNumber value="${item.thanhTien}" type="number" groupingUsed="true" />
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td class="text-center">1</td>
                                    <td class="fw-semibold text-dark">Dịch vụ khám bệnh &amp; chẩn đoán theo lịch hẹn ${invoice.maLichHen}</td>
                                    <td class="text-center">1</td>
                                    <td class="text-end">
                                        <fmt:formatNumber value="${invoice.tongTien}" type="number" groupingUsed="true" />
                                    </td>
                                    <td class="text-end fw-bold">
                                        <fmt:formatNumber value="${invoice.tongTien}" type="number" groupingUsed="true" />
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                    <tfoot>
                        <tr>
                            <td colspan="4" class="text-end fw-semibold">Tổng cộng tiền dịch vụ:</td>
                            <td class="text-end fw-bold">
                                <fmt:formatNumber value="${invoice.tongTien}" type="number" groupingUsed="true" /> đ
                            </td>
                        </tr>
                        <c:if test="${invoice.giamGia != null and invoice.giamGia > 0}">
                            <tr>
                                <td colspan="4" class="text-end text-success fw-semibold">Miễn giảm / Ưu đãi:</td>
                                <td class="text-end text-success fw-bold">
                                    - <fmt:formatNumber value="${invoice.giamGia}" type="number" groupingUsed="true" /> đ
                                </td>
                            </tr>
                        </c:if>
                        <c:if test="${invoice.thue != null and invoice.thue > 0}">
                            <tr>
                                <td colspan="4" class="text-end text-muted fw-semibold">Thuế VAT:</td>
                                <td class="text-end text-muted">
                                    <fmt:formatNumber value="${invoice.thue}" type="number" groupingUsed="true" /> đ
                                </td>
                            </tr>
                        </c:if>
                        <tr class="table-primary fs-5">
                            <td colspan="4" class="text-end fw-bold text-primary">TỔNG TIỀN PHẢI THANH TOÁN:</td>
                            <td class="text-end fw-bold text-primary">
                                <fmt:formatNumber value="${invoice.phaiThanhToan != null ? invoice.phaiThanhToan : invoice.tongTien}" type="number" groupingUsed="true" /> đ
                            </td>
                        </tr>
                    </tfoot>
                </table>
            </div>

            <!-- Lịch sử giao dịch liên kết nếu có -->
            <c:if test="${not empty invoice.transactions}">
                <div class="mb-4">
                    <h6 class="fw-bold text-secondary text-uppercase mb-2"><i class="bi bi-clock-history me-1"></i>Lịch sử giao dịch thanh toán:</h6>
                    <div class="table-responsive">
                        <table class="table table-sm table-bordered">
                            <thead class="table-light">
                                <tr>
                                    <th>Mã GD</th>
                                    <th>Phương thức</th>
                                    <th>Kênh / Ngân hàng</th>
                                    <th>Thời gian</th>
                                    <th class="text-end">Số tiền</th>
                                    <th class="text-center">Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="tx" items="${invoice.transactions}">
                                    <tr>
                                        <td class="small fw-semibold">${not empty tx.maGiaoDichNgoai ? tx.maGiaoDichNgoai : ('GD #' += tx.giaoDichId)}</td>
                                        <td>
                                            <span class="badge ${tx.phuongThuc == 'TIEN_MAT' ? 'bg-secondary' : 'bg-primary'}">
                                                ${tx.phuongThuc}
                                            </span>
                                        </td>
                                        <td class="small">${not empty tx.nganHang ? tx.nganHang : tx.nhaCungCap}</td>
                                        <td class="small text-muted">${tx.thoiGianGiaoDich}</td>
                                        <td class="text-end fw-bold text-success">
                                            <fmt:formatNumber value="${tx.soTien}" type="number" groupingUsed="true" /> đ
                                        </td>
                                        <td class="text-center">
                                            <span class="badge ${tx.trangThai == 'THANH_CONG' ? 'bg-success' : 'bg-secondary'}">
                                                ${tx.trangThai}
                                            </span>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:if>

            <!-- Chữ ký số / Chân hóa đơn -->
            <div class="row pt-4 text-center">
                <div class="col-6">
                    <div class="fw-semibold text-dark">NGƯỜI NỘP TIỀN</div>
                    <div class="text-muted small fst-italic">(Ký, ghi rõ họ tên)</div>
                    <div class="pt-5 fw-bold text-dark">${invoice.tenBenhNhan}</div>
                </div>
                <div class="col-6">
                    <div class="fw-semibold text-dark">ĐẠI DIỆN PHÒNG KHÁM APOLLO</div>
                    <div class="text-muted small fst-italic">(Ký điện tử &amp; đóng dấu xác thực)</div>
                    <div class="pt-4">
                        <span class="badge bg-success bg-opacity-10 text-success border border-success p-2">
                            <i class="bi bi-shield-check fs-5 d-block"></i>
                            Đã ký số bởi Apollo Clinic Clinic e-Sign<br>
                            <small class="text-muted">${invoice.ngayPhatHanh}</small>
                        </span>
                    </div>
                </div>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card card-custom p-5 text-center">
            <i class="bi bi-exclamation-triangle text-warning fs-1 mb-3"></i>
            <h4>Không tìm thấy thông tin hóa đơn</h4>
            <p class="text-muted">Hóa đơn không tồn tại hoặc bạn không có quyền xem thông tin hóa đơn này.</p>
            <div>
                <a href="${pageContext.request.contextPath}/patient/invoices" class="btn btn-primary">
                    <i class="bi bi-arrow-left me-1"></i>Quay lại danh sách hóa đơn
                </a>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
