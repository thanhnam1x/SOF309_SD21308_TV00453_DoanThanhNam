<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Tra cứu bệnh án | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-patient-history" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Tra cứu Hồ sơ Bệnh án</h3>
        <p class="text-muted mb-0">Tìm kiếm bệnh án điện tử theo mã bệnh án, mã bệnh nhân, họ tên hoặc triệu chứng.</p>
    </div>
    <form class="d-flex gap-2" method="GET" action="${pageContext.request.contextPath}/doctor/patient-history">
        <input type="text" class="form-control form-control-sm" name="keyword" value="${keyword}"
               placeholder="Mã BA, tên bệnh nhân..." style="min-width: 240px;" />
        <button type="submit" class="btn btn-sm btn-primary"><i class="bi bi-search me-1"></i>Tìm</button>
    </form>
</div>

<div class="row g-4">
    <!-- Danh sách bệnh án -->
    <div class="col-lg-5">
        <div class="card card-custom p-3">
            <h6 class="fw-bold mb-3 px-2">Danh sách bệnh án (${records != null ? records.size() : 0})</h6>
            <div class="list-group list-group-flush">
                <c:choose>
                    <c:when test="${not empty records}">
                        <c:forEach var="r" items="${records}">
                            <a href="${pageContext.request.contextPath}/doctor/patient-history?benhAnId=${r.benhAnId}&keyword=${keyword}"
                               class="list-group-item list-group-item-action ${selectedRecord != null && selectedRecord.benhAnId == r.benhAnId ? 'active' : ''}">
                                <div class="d-flex justify-content-between align-items-start">
                                    <div class="fw-bold">${r.tenBenhNhan}</div>
                                    <span class="badge ${selectedRecord != null && selectedRecord.benhAnId == r.benhAnId ? 'bg-light text-primary' : 'bg-primary'}">${r.maBenhAn}</span>
                                </div>
                                <div class="small opacity-75">${r.maBenhNhan} • BS. ${r.tenBacSi}</div>
                                <c:if test="${not empty r.danhSachChanDoan}">
                                    <div class="small mt-1"><i class="bi bi-tag me-1"></i>${r.danhSachChanDoan}</div>
                                </c:if>
                                <div class="small opacity-75 mt-1">
                                    <fmt:formatDate value="${r.ngayTao}" pattern="dd/MM/yyyy HH:mm" />
                                </div>
                            </a>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center text-muted py-4">Không tìm thấy hồ sơ bệnh án nào.</div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Chi tiết bệnh án -->
    <div class="col-lg-7">
        <c:choose>
            <c:when test="${not empty selectedRecord}">
                <div class="card card-custom p-4">
                    <div class="d-flex justify-content-between align-items-start border-bottom pb-3 mb-3">
                        <div>
                            <span class="badge bg-primary mb-1">${selectedRecord.maBenhAn}</span>
                            <h4 class="fw-bold mb-1">${selectedRecord.tenBenhNhan} <small class="text-muted fs-6">(${selectedRecord.maBenhNhan})</small></h4>
                            <div class="small text-muted">
                                Bác sĩ khám: <strong>${selectedRecord.hocVi} ${selectedRecord.tenBacSi}</strong> •
                                Ngày lập: <fmt:formatDate value="${selectedRecord.ngayTao}" pattern="dd/MM/yyyy HH:mm" />
                            </div>
                        </div>
                        <a href="${pageContext.request.contextPath}/doctor/examination?benhAnId=${selectedRecord.benhAnId}"
                           class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-pencil-square me-1"></i>Mở trong phòng khám
                        </a>
                    </div>

                    <!-- Sinh hiệu -->
                    <div class="row g-2 text-center mb-4">
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Mạch</div><strong>${selectedRecord.mach != null ? selectedRecord.mach : '-'}</strong></div></div>
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Nhiệt độ</div><strong>${selectedRecord.nhietDo != null ? selectedRecord.nhietDo : '-'}°C</strong></div></div>
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Huyết áp</div><strong>${not empty selectedRecord.huyetAp ? selectedRecord.huyetAp : '-'}</strong></div></div>
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Nhịp thở</div><strong>${selectedRecord.nhipTho != null ? selectedRecord.nhipTho : '-'}</strong></div></div>
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Cân nặng</div><strong>${selectedRecord.canNang != null ? selectedRecord.canNang : '-'} kg</strong></div></div>
                        <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Chiều cao</div><strong>${selectedRecord.chieuCao != null ? selectedRecord.chieuCao : '-'} cm</strong></div></div>
                    </div>

                    <div class="mb-3">
                        <h6 class="fw-bold text-primary">Thông tin lâm sàng</h6>
                        <p class="small mb-1"><strong>Tiền sử bệnh:</strong> ${not empty selectedRecord.tienSuBenh ? selectedRecord.tienSuBenh : 'Không ghi nhận'}</p>
                        <p class="small mb-1"><strong>Tiền sử dị ứng:</strong> <span class="text-danger">${not empty selectedRecord.tienSuDiUng ? selectedRecord.tienSuDiUng : 'Không'}</span></p>
                        <p class="small mb-1"><strong>Triệu chứng:</strong> ${selectedRecord.trieuChung}</p>
                        <p class="small mb-1"><strong>Kết quả khám:</strong> ${selectedRecord.ketQuaKham}</p>
                        <p class="small mb-0"><strong>Hướng điều trị:</strong> ${selectedRecord.huongDieuTri}</p>
                    </div>

                    <div class="mb-3">
                        <h6 class="fw-bold text-primary">Chẩn đoán ICD-10</h6>
                        <c:choose>
                            <c:when test="${not empty selectedRecord.diagnoses}">
                                <ul class="list-unstyled mb-0 small">
                                    <c:forEach var="d" items="${selectedRecord.diagnoses}">
                                        <li class="mb-1">
                                            <span class="badge bg-dark">${d.maChanDoan}</span>
                                            <strong>${d.tenChanDoan}</strong>
                                            <span class="badge ${d.loaiChanDoan == 'CHINH' ? 'bg-danger' : 'bg-secondary'} ms-1">${d.loaiChanDoan}</span>
                                            <c:if test="${not empty d.ghiChu}"> — ${d.ghiChu}</c:if>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:when>
                            <c:otherwise><div class="small text-muted">Chưa có chẩn đoán.</div></c:otherwise>
                        </c:choose>
                    </div>

                    <div class="mb-3">
                        <h6 class="fw-bold text-success">Đơn thuốc</h6>
                        <c:choose>
                            <c:when test="${not empty selectedRecord.prescription && not empty selectedRecord.prescription.items}">
                                <div class="small text-muted mb-2">Mã đơn: <strong>${selectedRecord.prescription.maDonThuoc}</strong> • Lời dặn: ${selectedRecord.prescription.loiDan}</div>
                                <table class="table table-sm table-bordered small mb-0">
                                    <thead class="table-light"><tr><th>Thuốc</th><th>SL</th><th>Liều dùng</th><th>Hướng dẫn</th></tr></thead>
                                    <tbody>
                                        <c:forEach var="it" items="${selectedRecord.prescription.items}">
                                            <tr>
                                                <td><strong>${it.tenThuoc}</strong> (${it.hamLuong})</td>
                                                <td>${it.soLuong} ${it.donViTinh}</td>
                                                <td>${it.lieuDung}</td>
                                                <td>${it.huongDan}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise><div class="small text-muted">Không có đơn thuốc.</div></c:otherwise>
                        </c:choose>
                    </div>

                    <div>
                        <h6 class="fw-bold text-info">Kết quả Xét nghiệm</h6>
                        <c:choose>
                            <c:when test="${not empty selectedRecord.labOrders}">
                                <c:forEach var="lab" items="${selectedRecord.labOrders}">
                                    <div class="border rounded p-2 mb-2 small bg-light">
                                        <strong>${lab.tenXetNghiem}</strong> <span class="badge bg-secondary ms-1">${lab.trangThai}</span>
                                        <c:if test="${lab.trangThai == 'CO_KET_QUA'}">
                                            <div class="mt-1">Giá trị: <strong>${lab.giaTri} ${lab.donVi}</strong> — Kết luận: ${lab.ketLuan}</div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise><div class="small text-muted">Không có chỉ định xét nghiệm.</div></c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card card-custom p-5 text-center text-muted">
                    Chọn một hồ sơ bệnh án ở cột bên trái để xem chi tiết.
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
