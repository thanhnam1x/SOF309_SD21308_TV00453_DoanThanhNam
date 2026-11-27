<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Hồ sơ bệnh án | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="patient-records" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Hồ sơ bệnh án điện tử của tôi</h3>
        <p class="text-muted mb-0">Xem lại toàn bộ lịch sử khám bệnh, chẩn đoán bác sĩ, đơn thuốc và kết quả xét nghiệm.</p>
    </div>
    <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary btn-sm">
        <i class="bi bi-calendar-plus me-1"></i>Đặt lịch tái khám
    </a>
</div>

<c:choose>
    <c:when test="${empty records}">
        <div class="card card-custom p-5 text-center">
            <i class="bi bi-journal-medical fs-1 text-primary opacity-50 mb-3"></i>
            <h5 class="fw-bold">Bạn chưa có hồ sơ bệnh án nào</h5>
            <p class="text-muted">Sau khi bạn hoàn thành lượt khám với bác sĩ tại Apollo Clinic, hồ sơ bệnh án và đơn thuốc sẽ được hiển thị tại đây.</p>
            <div>
                <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary">Đặt lịch khám ngay</a>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="row g-4">
            <!-- Cột trái: Danh sách lần khám -->
            <div class="col-lg-4">
                <div class="card card-custom p-3">
                    <h6 class="fw-bold mb-3 px-2">Lịch sử khám bệnh (${records.size()} lần)</h6>
                    <div class="list-group list-group-flush">
                        <c:forEach var="r" items="${records}">
                            <a href="${pageContext.request.contextPath}/patient/medical-records?benhAnId=${r.benhAnId}"
                               class="list-group-item list-group-item-action ${selectedRecord != null && selectedRecord.benhAnId == r.benhAnId ? 'active' : ''}">
                                <div class="d-flex justify-content-between align-items-center mb-1">
                                    <strong>${r.maBenhAn}</strong>
                                    <span class="badge ${selectedRecord != null && selectedRecord.benhAnId == r.benhAnId ? 'bg-light text-primary' : (r.trangThaiLuotKham == 'HOAN_THANH' ? 'bg-success' : 'bg-warning text-dark')}">
                                        ${r.trangThaiLuotKham == 'HOAN_THANH' ? 'Hoàn thành' : 'Đang khám'}
                                    </span>
                                </div>
                                <div class="small"><i class="bi bi-person-badge me-1"></i>${r.hocVi} ${r.tenBacSi}</div>
                                <c:if test="${not empty r.danhSachChanDoan}">
                                    <div class="small mt-1 fw-medium">${r.danhSachChanDoan}</div>
                                </c:if>
                                <div class="small opacity-75 mt-1 d-flex justify-content-between">
                                    <span><fmt:formatDate value="${r.ngayTao}" pattern="dd/MM/yyyy" /></span>
                                    <span>${r.soThuoc} thuốc • ${r.soXetNghiem} XN</span>
                                </div>
                            </a>
                        </c:forEach>
                    </div>
                </div>
            </div>

            <!-- Cột phải: Chi tiết bệnh án & đơn thuốc -->
            <div class="col-lg-8">
                <c:if test="${not empty selectedRecord}">
                    <div class="card card-custom p-4 mb-4">
                        <div class="d-flex flex-wrap justify-content-between align-items-start border-bottom pb-3 mb-3 gap-2">
                            <div>
                                <span class="badge bg-primary mb-1">${selectedRecord.maBenhAn}</span>
                                <h4 class="fw-bold mb-1">Phiếu Khám Bệnh &amp; Hồ Sơ Bệnh Án</h4>
                                <div class="small text-muted">
                                    Bác sĩ điều trị: <strong>${selectedRecord.hocVi} ${selectedRecord.tenBacSi}</strong> •
                                    Ngày khám: <fmt:formatDate value="${selectedRecord.ngayTao}" pattern="dd/MM/yyyy HH:mm" />
                                </div>
                            </div>
                            <button type="button" class="btn btn-sm btn-outline-secondary" onclick="window.print()">
                                <i class="bi bi-printer me-1"></i>In hồ sơ / Đơn thuốc
                            </button>
                        </div>

                        <!-- Sinh hiệu -->
                        <h6 class="fw-bold text-primary mb-2">1. Chỉ số sinh hiệu</h6>
                        <div class="row g-2 text-center mb-4">
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Mạch</div><strong>${selectedRecord.mach != null ? selectedRecord.mach : '-'}</strong></div></div>
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Nhiệt độ</div><strong>${selectedRecord.nhietDo != null ? selectedRecord.nhietDo : '-'}°C</strong></div></div>
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Huyết áp</div><strong>${not empty selectedRecord.huyetAp ? selectedRecord.huyetAp : '-'}</strong></div></div>
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Nhịp thở</div><strong>${selectedRecord.nhipTho != null ? selectedRecord.nhipTho : '-'}</strong></div></div>
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Cân nặng</div><strong>${selectedRecord.canNang != null ? selectedRecord.canNang : '-'} kg</strong></div></div>
                            <div class="col-4 col-md-2"><div class="border rounded p-2 bg-light"><div class="small text-muted">Chiều cao</div><strong>${selectedRecord.chieuCao != null ? selectedRecord.chieuCao : '-'} cm</strong></div></div>
                        </div>

                        <!-- Chẩn đoán & Kết quả khám -->
                        <h6 class="fw-bold text-primary mb-2">2. Kết quả khám &amp; Chẩn đoán</h6>
                        <div class="bg-light rounded p-3 mb-4 small">
                            <p class="mb-2"><strong>Triệu chứng:</strong> ${not empty selectedRecord.trieuChung ? selectedRecord.trieuChung : '-'}</p>
                            <p class="mb-2"><strong>Kết quả khám:</strong> ${not empty selectedRecord.ketQuaKham ? selectedRecord.ketQuaKham : '-'}</p>
                            <p class="mb-2"><strong>Chẩn đoán (ICD-10):</strong>
                                <c:choose>
                                    <c:when test="${not empty selectedRecord.diagnoses}">
                                        <c:forEach var="d" items="${selectedRecord.diagnoses}">
                                            <span class="badge bg-dark me-1">${d.maChanDoan}</span><strong>${d.tenChanDoan}</strong>
                                            <c:if test="${not empty d.ghiChu}"> (${d.ghiChu})</c:if>;
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>Đang cập nhật</c:otherwise>
                                </c:choose>
                            </p>
                            <p class="mb-0"><strong>Hướng điều trị &amp; Lời dặn:</strong> ${not empty selectedRecord.huongDieuTri ? selectedRecord.huongDieuTri : '-'}</p>
                        </div>

                        <!-- Đơn thuốc -->
                        <h6 class="fw-bold text-success mb-2">3. Đơn thuốc bác sĩ kê</h6>
                        <c:choose>
                            <c:when test="${not empty selectedRecord.prescription && not empty selectedRecord.prescription.items}">
                                <div class="table-responsive mb-2">
                                    <table class="table table-sm table-bordered align-middle small">
                                        <thead class="table-light">
                                            <tr>
                                                <th>STT</th>
                                                <th>Tên thuốc / Hàm lượng</th>
                                                <th>Số lượng</th>
                                                <th>Liều dùng &amp; Cách dùng</th>
                                                <th>Số ngày</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="it" items="${selectedRecord.prescription.items}" varStatus="st">
                                                <tr>
                                                    <td>${st.index + 1}</td>
                                                    <td>
                                                        <div class="fw-bold">${it.tenThuoc}</div>
                                                        <small class="text-muted">${it.hamLuong}</small>
                                                    </td>
                                                    <td><strong>${it.soLuong}</strong> ${it.donViTinh}</td>
                                                    <td>
                                                        <div>${it.lieuDung} • ${it.tanSuat} (${it.duongDung})</div>
                                                        <c:if test="${not empty it.huongDan}">
                                                            <small class="text-muted">${it.huongDan}</small>
                                                        </c:if>
                                                    </td>
                                                    <td>${it.soNgayDung} ngày</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <c:if test="${not empty selectedRecord.prescription.loiDan}">
                                    <div class="alert alert-success py-2 small mb-4">
                                        <i class="bi bi-info-circle me-1"></i><strong>Lời dặn bác sĩ:</strong> ${selectedRecord.prescription.loiDan}
                                    </div>
                                </c:if>
                            </c:when>
                            <c:otherwise>
                                <div class="text-muted small mb-4">Không có đơn thuốc cho lần khám này.</div>
                            </c:otherwise>
                        </c:choose>

                        <!-- Kết quả xét nghiệm -->
                        <h6 class="fw-bold text-info mb-2">4. Kết quả Xét nghiệm / Cận lâm sàng</h6>
                        <c:choose>
                            <c:when test="${not empty selectedRecord.labOrders}">
                                <c:forEach var="lab" items="${selectedRecord.labOrders}">
                                    <div class="border rounded p-3 mb-2 small">
                                        <div class="d-flex justify-content-between align-items-center">
                                            <strong>${lab.tenXetNghiem} <small class="text-muted">(${lab.maChiDinh})</small></strong>
                                            <span class="badge ${lab.trangThai == 'CO_KET_QUA' ? 'bg-success' : 'bg-warning text-dark'}">${lab.trangThai}</span>
                                        </div>
                                        <c:if test="${lab.trangThai == 'CO_KET_QUA'}">
                                            <div class="mt-2 pt-2 border-top">
                                                <div><strong>Giá trị đo:</strong> ${lab.giaTri} ${lab.donVi}
                                                    <c:if test="${not empty lab.khoangThamChieu}">(Tham chiếu: ${lab.khoangThamChieu})</c:if>
                                                </div>
                                                <div><strong>Kết luận:</strong> ${lab.ketLuan}</div>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="text-muted small">Không có chỉ định xét nghiệm.</div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:if>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
