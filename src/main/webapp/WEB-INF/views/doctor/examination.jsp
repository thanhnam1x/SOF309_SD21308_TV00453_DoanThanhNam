<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Phòng khám bệnh | Apollo Clinic" />
</jsp:include>
<jsp:include page="/WEB-INF/views/common/sidebar.jsp">
    <jsp:param name="active" value="doctor-examination" />
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
    <div>
        <h3 class="fw-bold mb-1">Phòng khám bệnh &amp; Bệnh án điện tử</h3>
        <p class="text-muted mb-0">Ghi nhận sinh hiệu, chẩn đoán ICD-10, chỉ định xét nghiệm và kê đơn thuốc.</p>
    </div>
    <div class="d-flex gap-2 align-items-center">
        <c:if test="${not empty recentEncounters}">
            <form method="GET" action="${pageContext.request.contextPath}/doctor/examination" class="d-flex gap-2">
                <select name="benhAnId" class="form-select form-select-sm" onchange="this.form.submit()" style="min-width: 240px;">
                    <c:forEach var="enc" items="${recentEncounters}">
                        <option value="${enc.benhAnId}" ${record != null && record.benhAnId == enc.benhAnId ? 'selected' : ''}>
                            ${enc.maBenhAn} - ${enc.tenBenhNhan} (${enc.trangThaiLuotKham})
                        </option>
                    </c:forEach>
                </select>
            </form>
        </c:if>
        <a href="${pageContext.request.contextPath}/doctor/queue" class="btn btn-sm btn-outline-secondary">
            <i class="bi bi-arrow-left me-1"></i>Hàng đợi
        </a>
    </div>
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

<c:choose>
    <c:when test="${empty record}">
        <div class="card card-custom p-5 text-center">
            <i class="bi bi-clipboard2-pulse fs-1 text-primary opacity-50 mb-3"></i>
            <h5 class="fw-bold">Chưa có phiên khám bệnh nào được chọn</h5>
            <p class="text-muted">Vui lòng vào Hàng đợi khám bệnh và bấm "Khám" trên một bệnh nhân để bắt đầu.</p>
            <div>
                <a href="${pageContext.request.contextPath}/doctor/queue" class="btn btn-primary">Đi tới Hàng đợi khám</a>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <c:set var="isCompleted" value="${record.trangThaiLuotKham == 'HOAN_THANH'}" />

        <!-- Patient Banner -->
        <div class="card card-custom p-4 mb-4">
            <div class="row align-items-center g-3">
                <div class="col-md-8">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <span class="badge bg-primary">${record.maBenhAn}</span>
                        <span class="badge ${isCompleted ? 'bg-success' : 'bg-warning text-dark'}">
                            ${isCompleted ? 'ĐÃ HOÀN THÀNH' : 'ĐANG KHÁM'}
                        </span>
                        <span class="text-muted small">Lịch hẹn: <strong>${record.maLichHen}</strong></span>
                    </div>
                    <h4 class="fw-bold mb-1">${record.tenBenhNhan} <small class="text-muted fs-6">(${record.maBenhNhan})</small></h4>
                    <div class="small text-muted d-flex flex-wrap gap-3">
                        <span><i class="bi bi-gender-ambiguous me-1"></i>${record.gioiTinh}</span>
                        <span><i class="bi bi-cake me-1"></i>${record.ngaySinh}</span>
                        <span><i class="bi bi-telephone me-1"></i>${record.sdtBenhNhan}</span>
                        <span><i class="bi bi-chat-left-text me-1"></i>Lý do: <strong>${record.lyDoKham}</strong></span>
                        <c:if test="${not empty record.tienSuDiUng}">
                            <span class="badge bg-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>Dị ứng: ${record.tienSuDiUng}</span>
                        </c:if>
                    </div>
                </div>
                <div class="col-md-4 text-md-end">
                    <c:if test="${not isCompleted}">
                        <form action="${pageContext.request.contextPath}/doctor/examination" method="POST"
                              data-confirm-title="Xác nhận Hoàn tất khám"
                              data-confirm-variant="success"
                              data-confirm="Bạn chắc chắn muốn hoàn tất khám và chốt hồ sơ bệnh án cho bệnh nhân ${record.tenBenhNhan}? Sau khi chốt, bệnh án sẽ được khóa và đơn thuốc sẽ phát hành.">
                            <input type="hidden" name="action" value="completeExam" />
                            <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                            <button type="submit" class="btn btn-success px-4 fw-semibold shadow-sm">
                                <i class="bi bi-check2-all me-1"></i>Hoàn tất khám
                            </button>
                        </form>
                    </c:if>
                    <c:if test="${isCompleted}">
                        <span class="text-success fw-semibold"><i class="bi bi-lock-fill me-1"></i>Bệnh án đã chốt</span>
                    </c:if>
                </div>
            </div>
            <!-- Quick Anchor Navigation -->
            <div class="d-flex flex-wrap gap-2 mt-3 pt-3 border-top">
                <a href="#vitalsSection" class="btn btn-sm btn-light border"><i class="bi bi-activity text-danger me-1"></i>1. Sinh hiệu</a>
                <a href="#diagnosisSection" class="btn btn-sm btn-light border"><i class="bi bi-bandaid text-primary me-1"></i>2. ICD-10</a>
                <a href="#prescriptionSection" class="btn btn-sm btn-light border"><i class="bi bi-capsule text-success me-1"></i>3. Kê đơn thuốc</a>
                <a href="#labSection" class="btn btn-sm btn-light border"><i class="bi bi-eyedropper text-info me-1"></i>4. Cận lâm sàng</a>
            </div>
        </div>

        <!-- 1. Sinh hiệu & Bệnh án -->
        <div class="card card-custom p-4 mb-4" id="vitalsSection">
            <h5 class="fw-bold mb-3"><i class="bi bi-activity text-danger me-2"></i>1. Sinh hiệu &amp; Thông tin lâm sàng</h5>
            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST">
                <input type="hidden" name="action" value="saveRecord" />
                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />

                <div class="row g-3 mb-3">
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Mạch (l/p)</label>
                        <input type="number" class="form-control form-control-sm" name="mach" value="${record.mach}" placeholder="75" />
                    </div>
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Nhiệt độ (°C)</label>
                        <input type="number" step="0.1" class="form-control form-control-sm" name="nhietDo" value="${record.nhietDo}" placeholder="36.8" />
                    </div>
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Huyết áp</label>
                        <input type="text" class="form-control form-control-sm" name="huyetAp" value="${record.huyetAp}" placeholder="120/80" />
                    </div>
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Nhịp thở (l/p)</label>
                        <input type="number" class="form-control form-control-sm" name="nhipTho" value="${record.nhipTho}" placeholder="18" />
                    </div>
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Cân nặng (kg)</label>
                        <input type="number" step="0.1" class="form-control form-control-sm" name="canNang" value="${record.canNang}" placeholder="60.0" />
                    </div>
                    <div class="col-6 col-md-2">
                        <label class="form-label small fw-semibold">Chiều cao (cm)</label>
                        <input type="number" step="0.1" class="form-control form-control-sm" name="chieuCao" value="${record.chieuCao}" placeholder="170.0" />
                    </div>
                </div>

                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Tiền sử bệnh</label>
                        <textarea class="form-control form-control-sm" name="tienSuBenh" rows="2">${record.tienSuBenh}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold text-danger">Tiền sử dị ứng</label>
                        <textarea class="form-control form-control-sm" name="tienSuDiUng" rows="2">${record.tienSuDiUng}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Triệu chứng lâm sàng</label>
                        <textarea class="form-control form-control-sm" name="trieuChung" rows="3">${record.trieuChung}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Kết quả khám thực thể</label>
                        <textarea class="form-control form-control-sm" name="ketQuaKham" rows="3">${record.ketQuaKham}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Hướng điều trị</label>
                        <textarea class="form-control form-control-sm" name="huongDieuTri" rows="2">${record.huongDieuTri}</textarea>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Ghi chú bác sĩ</label>
                        <textarea class="form-control form-control-sm" name="ghiChu" rows="2">${record.ghiChu}</textarea>
                    </div>
                </div>

                <div class="mt-3 text-end">
                    <button type="submit" class="btn btn-primary btn-sm px-4">
                        <i class="bi bi-save me-1"></i>Lưu sinh hiệu &amp; Bệnh án
                    </button>
                </div>
            </form>
        </div>

        <!-- 2. Chẩn đoán ICD-10 -->
        <div class="card card-custom p-4 mb-4" id="diagnosisSection">
            <h5 class="fw-bold mb-3"><i class="bi bi-bandaid text-primary me-2"></i>2. Chẩn đoán bệnh (ICD-10)</h5>
            <div class="table-responsive mb-3">
                <table class="table table-sm table-bordered align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 110px;">Mã ICD-10</th>
                            <th>Tên chẩn đoán</th>
                            <th style="width: 110px;">Phân loại</th>
                            <th>Ghi chú</th>
                            <th style="width: 70px;" class="text-center">Xóa</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty record.diagnoses}">
                                <c:forEach var="d" items="${record.diagnoses}">
                                    <tr>
                                        <td><span class="badge bg-dark">${d.maChanDoan}</span></td>
                                        <td class="fw-semibold">${d.tenChanDoan}</td>
                                        <td>
                                            <span class="badge ${d.loaiChanDoan == 'CHINH' ? 'bg-danger' : 'bg-secondary'}">
                                                ${d.loaiChanDoan == 'CHINH' ? 'Chính' : 'Phụ'}
                                            </span>
                                        </td>
                                        <td>${d.ghiChu}</td>
                                        <td class="text-center">
                                            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="removeDiagnosis" />
                                                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                                                <input type="hidden" name="chanDoanId" value="${d.chanDoanId}" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger py-0 px-2"><i class="bi bi-trash"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr><td colspan="5" class="text-center text-muted py-3">Chưa có chẩn đoán nào được gắn.</td></tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>

            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="row g-2 align-items-end">
                <input type="hidden" name="action" value="addDiagnosis" />
                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                <div class="col-md-5">
                    <label class="form-label small fw-semibold">Chọn bệnh theo mã ICD-10</label>
                    <select class="form-select form-select-sm" name="chanDoanId" required>
                        <option value="">-- Chọn chẩn đoán --</option>
                        <c:forEach var="cd" items="${allDiagnoses}">
                            <option value="${cd.chanDoanId}">[${cd.maChanDoan}] ${cd.tenChanDoan}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Loại</label>
                    <select class="form-select form-select-sm" name="loaiChanDoan">
                        <option value="CHINH">Chẩn đoán chính</option>
                        <option value="PHU">Chẩn đoán phụ</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Ghi chú chẩn đoán</label>
                    <input type="text" class="form-control form-control-sm" name="ghiChuChanDoan" placeholder="Chi tiết vị trí/mức độ..." />
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-sm btn-outline-primary w-100"><i class="bi bi-plus-circle me-1"></i>Thêm</button>
                </div>
            </form>
        </div>

        <!-- 3. Đơn thuốc -->
        <div class="card card-custom p-4 mb-4" id="prescriptionSection">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0"><i class="bi bi-capsule text-success me-2"></i>3. Kê đơn thuốc</h5>
                <c:if test="${not empty record.prescription}">
                    <div>
                        <span class="badge bg-dark me-1">${record.prescription.maDonThuoc}</span>
                        <span class="badge ${record.prescription.trangThai == 'DA_PHAT_HANH' ? 'bg-success' : 'bg-warning text-dark'}">
                            ${record.prescription.trangThai == 'DA_PHAT_HANH' ? 'Đã phát hành' : 'Bản nháp'}
                        </span>
                    </div>
                </c:if>
            </div>

            <div class="table-responsive mb-3">
                <table class="table table-sm table-bordered align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Tên thuốc</th>
                            <th>Số lượng</th>
                            <th>Liều dùng</th>
                            <th>Tần suất / Đường dùng</th>
                            <th>Số ngày</th>
                            <th>Hướng dẫn</th>
                            <th style="width: 60px;" class="text-center">Xóa</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty record.prescription && not empty record.prescription.items}">
                                <c:forEach var="item" items="${record.prescription.items}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${item.tenThuoc}</div>
                                            <small class="text-muted">${item.hamLuong}</small>
                                        </td>
                                        <td><strong>${item.soLuong}</strong> ${item.donViTinh}</td>
                                        <td>${item.lieuDung}</td>
                                        <td><small>${item.tanSuat} (${item.duongDung})</small></td>
                                        <td>${item.soNgayDung} ngày</td>
                                        <td><small>${item.huongDan}</small></td>
                                        <td class="text-center">
                                            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="removeMedicine" />
                                                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                                                <input type="hidden" name="chiTietDonThuocId" value="${item.chiTietDonThuocId}" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger py-0 px-2"><i class="bi bi-trash"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr><td colspan="7" class="text-center text-muted py-3">Chưa kê thuốc nào trong đơn.</td></tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>

            <!-- Form thêm thuốc + Gợi ý liều dùng nhanh -->
            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="row g-2 align-items-end mb-3 p-3 rounded-3 bg-light border">
                <input type="hidden" name="action" value="addMedicine" />
                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                <div class="col-md-4">
                    <label class="form-label small fw-semibold">Thuốc *</label>
                    <input type="text" class="form-control form-control-sm mb-1" id="rxFilterInput" placeholder="Gõ để lọc nhanh tên thuốc..." />
                    <select class="form-select form-select-sm" name="thuocId" id="rxSelect" required>
                        <option value="">-- Chọn thuốc --</option>
                        <c:forEach var="m" items="${activeMedicines}">
                            <option value="${m.thuocId}">${m.tenThuoc} (${m.hamLuong} - ${m.donViTinh})</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Số lượng *</label>
                    <input type="number" step="0.5" min="0.5" class="form-control form-control-sm" id="rxQty" name="soLuong" value="10" required />
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Liều dùng *</label>
                    <input type="text" class="form-control form-control-sm" id="rxDose" name="lieuDung" placeholder="Uống 1 viên / lần" required />
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Tần suất</label>
                    <input type="text" class="form-control form-control-sm" id="rxFreq" name="tanSuat" placeholder="Sáng &amp; tối sau ăn" />
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Đường dùng</label>
                    <input type="text" class="form-control form-control-sm" name="duongDung" value="Uống" />
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Số ngày</label>
                    <input type="number" min="1" class="form-control form-control-sm" id="rxDays" name="soNgayDung" value="5" />
                </div>
                <div class="col-md-5">
                    <label class="form-label small fw-semibold">Hướng dẫn sử dụng</label>
                    <input type="text" class="form-control form-control-sm" id="rxNote" name="huongDan" placeholder="Uống nhiều nước, không bỏ liều..." />
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-sm btn-success w-100 fw-semibold"><i class="bi bi-plus-lg me-1"></i>Thêm thuốc</button>
                </div>
                <div class="col-12 pt-1">
                    <small class="text-muted me-1">Mẫu liều nhanh:</small>
                    <button type="button" class="btn btn-sm btn-white bg-white border py-0 px-2 small me-1"
                            onclick="applyRxPreset('Uống 1 viên / lần', 'Sáng - Tối sau ăn', 5, 10)">1v x 2 lần (5 ngày)</button>
                    <button type="button" class="btn btn-sm btn-white bg-white border py-0 px-2 small me-1"
                            onclick="applyRxPreset('Uống 1 viên / lần', 'Sáng - Trưa - Tối sau ăn', 7, 21)">1v x 3 lần (7 ngày)</button>
                    <button type="button" class="btn btn-sm btn-white bg-white border py-0 px-2 small"
                            onclick="applyRxPreset('Uống 1 viên khi đau/sốt', 'Cách nhau ít nhất 4-6 giờ', 3, 6)">Khi sốt / đau</button>
                </div>
            </form>
            <script>
                function applyRxPreset(dose, freq, days, qty) {
                    document.getElementById('rxDose').value = dose;
                    document.getElementById('rxFreq').value = freq;
                    document.getElementById('rxDays').value = days;
                    document.getElementById('rxQty').value = qty;
                }
                (function () {
                    const filter = document.getElementById('rxFilterInput');
                    const select = document.getElementById('rxSelect');
                    if (!filter || !select) return;
                    filter.addEventListener('input', () => {
                        const q = filter.value.trim().toLowerCase();
                        Array.from(select.options).forEach((opt, idx) => {
                            if (idx === 0) return;
                            opt.hidden = q.length > 0 && !opt.textContent.toLowerCase().includes(q);
                        });
                    });
                })();
            </script>

            <!-- Lời dặn & Phát hành đơn -->
            <c:if test="${not empty record.prescription}">
                <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="border-top pt-3">
                    <input type="hidden" name="action" value="publishPrescription" />
                    <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                    <input type="hidden" name="donThuocId" value="${record.prescription.donThuocId}" />
                    <div class="row g-2 align-items-end">
                        <div class="col-md-9">
                            <label class="form-label small fw-semibold">Lời dặn chung của Bác sĩ cho đơn thuốc</label>
                            <input type="text" class="form-control form-control-sm" name="loiDan"
                                   value="${record.prescription.loiDan}" placeholder="Tái khám sau 7 ngày, kiêng đồ cay nóng..." />
                        </div>
                        <div class="col-md-3">
                            <button type="submit" class="btn btn-sm btn-primary w-100">
                                <i class="bi bi-send-check me-1"></i>Phát hành đơn thuốc
                            </button>
                        </div>
                    </div>
                </form>
            </c:if>
        </div>

        <!-- 4. Chỉ định & Kết quả Xét nghiệm -->
        <div class="card card-custom p-4 mb-4" id="labSection">
            <h5 class="fw-bold mb-3"><i class="bi bi-eyedropper text-info me-2"></i>4. Chỉ định Cận lâm sàng &amp; Kết quả Xét nghiệm</h5>

            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="row g-2 align-items-end mb-3">
                <input type="hidden" name="action" value="createLabOrder" />
                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                <div class="col-md-4">
                    <label class="form-label small fw-semibold">Tên xét nghiệm / Cận lâm sàng *</label>
                    <input type="text" class="form-control form-control-sm" name="tenXetNghiem"
                           placeholder="VD: Tổng phân tích tế bào máu (CBC), Siêu âm bụng..." required />
                </div>
                <div class="col-md-6">
                    <label class="form-label small fw-semibold">Yêu cầu / Mô tả chỉ định</label>
                    <input type="text" class="form-control form-control-sm" name="moTaXetNghiem" placeholder="Kiểm tra bạch cầu, tiểu cầu..." />
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-sm btn-info text-white w-100"><i class="bi bi-plus-circle me-1"></i>Chỉ định</button>
                </div>
            </form>

            <c:choose>
                <c:when test="${not empty record.labOrders}">
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="lab" items="${record.labOrders}">
                            <div class="border rounded p-3 bg-light">
                                <div class="d-flex flex-wrap justify-content-between align-items-center mb-2">
                                    <div>
                                        <span class="badge bg-dark me-1">${lab.maChiDinh}</span>
                                        <strong>${lab.tenXetNghiem}</strong>
                                        <c:if test="${not empty lab.moTa}">
                                            <small class="text-muted ms-2">(${lab.moTa})</small>
                                        </c:if>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="badge ${lab.trangThai == 'CO_KET_QUA' ? 'bg-success' : (lab.trangThai == 'DA_HUY' ? 'bg-secondary' : 'bg-warning text-dark')}">
                                            ${lab.trangThai}
                                        </span>
                                        <c:if test="${lab.trangThai == 'CHO_THUC_HIEN'}">
                                            <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="d-inline">
                                                <input type="hidden" name="action" value="cancelLabOrder" />
                                                <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                                                <input type="hidden" name="chiDinhId" value="${lab.chiDinhId}" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger py-0 px-2">Hủy</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </div>

                                <c:choose>
                                    <c:when test="${lab.trangThai == 'CO_KET_QUA'}">
                                        <div class="bg-white border rounded p-2 small">
                                            <div><strong>Giá trị:</strong> ${lab.giaTri} ${lab.donVi}
                                                <c:if test="${not empty lab.khoangThamChieu}">
                                                    <span class="text-muted">(Tham chiếu: ${lab.khoangThamChieu})</span>
                                                </c:if>
                                            </div>
                                            <div><strong>Kết luận:</strong> ${lab.ketLuan}</div>
                                        </div>
                                    </c:when>
                                    <c:when test="${lab.trangThai != 'DA_HUY'}">
                                        <form action="${pageContext.request.contextPath}/doctor/examination" method="POST" class="row g-2 mt-1">
                                            <input type="hidden" name="action" value="saveLabResult" />
                                            <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                                            <input type="hidden" name="chiDinhId" value="${lab.chiDinhId}" />
                                            <div class="col-md-3">
                                                <input type="text" class="form-control form-control-sm" name="giaTri" placeholder="Giá trị kết quả *" required />
                                            </div>
                                            <div class="col-md-2">
                                                <input type="text" class="form-control form-control-sm" name="donVi" placeholder="Đơn vị" />
                                            </div>
                                            <div class="col-md-2">
                                                <input type="text" class="form-control form-control-sm" name="khoangThamChieu" placeholder="Tham chiếu" />
                                            </div>
                                            <div class="col-md-3">
                                                <input type="text" class="form-control form-control-sm" name="ketLuan" placeholder="Kết luận" />
                                            </div>
                                            <div class="col-md-2">
                                                <button type="submit" class="btn btn-sm btn-success w-100">Trả kết quả</button>
                                            </div>
                                        </form>
                                    </c:when>
                                </c:choose>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="text-muted small">Chưa có chỉ định xét nghiệm nào cho bệnh án này.</div>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Khu vực chốt ca khám cuối trang (Chỉ hiển thị bên trong trang Khám bệnh để tránh ấn nhầm) -->
        <c:if test="${not isCompleted}">
            <div class="card card-custom p-4 mb-4 bg-white">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div>
                        <h5 class="fw-bold text-primary mb-1"><i class="bi bi-clipboard2-check me-2"></i>Kết thúc phiên khám bệnh</h5>
                        <p class="text-muted small mb-0">
                            Vui lòng kiểm tra kỹ <strong>Sinh hiệu</strong>, <strong>Chẩn đoán ICD-10</strong> và <strong>Đơn thuốc</strong> trước khi bấm xác nhận.
                        </p>
                    </div>
                    <form action="${pageContext.request.contextPath}/doctor/examination" method="POST"
                          data-confirm-title="Xác nhận Hoàn tất khám"
                          data-confirm-variant="success"
                          data-confirm="Bạn chắc chắn muốn hoàn tất khám và chốt hồ sơ bệnh án cho bệnh nhân ${record.tenBenhNhan}? Sau khi chốt, bệnh án sẽ được khóa và đơn thuốc sẽ phát hành.">
                        <input type="hidden" name="action" value="completeExam" />
                        <input type="hidden" name="benhAnId" value="${record.benhAnId}" />
                        <button type="submit" class="btn btn-success btn-lg px-4 fw-semibold shadow-sm">
                            <i class="bi bi-check2-all me-2"></i>Hoàn tất khám
                        </button>
                    </form>
                </div>
            </div>
        </c:if>

        <!-- 5. Nhật ký truy cập & thay đổi bệnh án -->
        <div class="card card-custom p-4">
            <h6 class="fw-bold mb-3"><i class="bi bi-clock-history text-secondary me-2"></i>5. Nhật ký thao tác Bệnh án (Audit Log)</h6>
            <div class="table-responsive">
                <table class="table table-sm table-hover mb-0 small">
                    <thead class="table-light">
                        <tr>
                            <th>Thời gian</th>
                            <th>Người thực hiện</th>
                            <th>Hành động</th>
                            <th>Địa chỉ IP</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty record.auditLogs}">
                                <c:forEach var="log" items="${record.auditLogs}">
                                    <tr>
                                        <td><fmt:formatDate value="${log.thoiGian}" pattern="dd/MM/yyyy HH:mm:ss" /></td>
                                        <td>${log.nguoiThucHien}</td>
                                        <td><span class="badge bg-light text-dark border">${log.hanhDong}</span></td>
                                        <td><code>${log.diaChiIp}</code></td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr><td colspan="4" class="text-muted text-center">Chưa có nhật ký thay đổi.</td></tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
