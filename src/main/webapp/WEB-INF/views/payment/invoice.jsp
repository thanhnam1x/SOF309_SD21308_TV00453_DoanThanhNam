<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Thanh toán Hóa đơn | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-appointments" />
</jsp:include>

<div class="mb-4">
    <h3 class="fw-bold mb-1">Chi tiết Hóa đơn &amp; Thanh toán</h3>
    <p class="text-muted">Thông tin hóa đơn dịch vụ y tế tại Apollo Clinic.</p>
</div>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card card-custom p-4">
            <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-3">
                <div>
                    <h5 class="fw-bold mb-1">Mã hóa đơn: ${hoaDon.maHoaDon != null ? hoaDon.maHoaDon : 'HD-001'}</h5>
                    <small class="text-muted">Ngày phát hành: ${hoaDon.ngayPhatHanh}</small>
                </div>
                <span class="badge bg-warning text-dark fs-6">${hoaDon.trangThai != null ? hoaDon.trangThai : 'CHUA_THANH_TOAN'}</span>
            </div>

            <div class="table-responsive">
                <table class="table align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Tên hạng mục / Dịch vụ</th>
                            <th class="text-center">Số lượng</th>
                            <th class="text-end">Đơn giá</th>
                            <th class="text-end">Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="ct" items="${chiTietHoaDon}">
                            <tr>
                                <td>${ct.tenHangMuc}</td>
                                <td class="text-center">${ct.soLuong}</td>
                                <td class="text-end"><fmt:formatNumber value="${ct.donGia}" type="currency" currencySymbol="₫" /></td>
                                <td class="text-end fw-semibold"><fmt:formatNumber value="${ct.thanhTien}" type="currency" currencySymbol="₫" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr>
                            <td colspan="3" class="text-end fw-bold">Tổng thanh toán:</td>
                            <td class="text-end fw-bold fs-5 text-primary">
                                <fmt:formatNumber value="${hoaDon.phaiThanhToan != null ? hoaDon.phaiThanhToan : 0}" type="currency" currencySymbol="₫" />
                            </td>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="card card-custom p-4 text-center">
            <h5 class="fw-bold mb-3">Thanh toán chuyển khoản (VietQR)</h5>
            <div class="bg-light p-4 rounded-3 mb-3 border">
                <i class="bi bi-qr-code" style="font-size: 8rem; color: #0f172a;"></i>
                <p class="small text-muted mt-2 mb-0">Quét mã QR bằng ứng dụng ngân hàng để tự động đối soát qua SePay.</p>
            </div>
            <p class="small text-muted mb-0">Nội dung chuyển khoản: <strong class="text-dark">${hoaDon.maHoaDon}</strong></p>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
