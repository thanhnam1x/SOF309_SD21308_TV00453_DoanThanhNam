<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty param.hideFooter or param.hideFooter != 'true'}">
    <!-- Footer -->
    <footer class="app-footer">
        <div class="container text-center">
            &copy; 2026 Apollo Clinic - Hệ thống quản lý phòng khám đa khoa. Phát triển bởi nhóm sinh viên JAV102 - FPT Polytechnic.
        </div>
    </footer>
</c:if>

<!-- Global Toast Container -->
<div id="apolloToastContainer" class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1095;"></div>
<c:if test="${not empty message or not empty error}">
    <div id="apolloServerFlash" class="d-none"
         data-message="<c:out value='${message}'/>"
         data-error="<c:out value='${error}'/>"></div>
</c:if>

<!-- Global Branded Confirm Modal -->
<div class="modal fade" id="apolloConfirmModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content border-0 shadow-lg rounded-4 overflow-hidden">
            <div class="modal-header border-0 pb-0 pt-4 px-4">
                <h6 class="modal-title fw-bold d-flex align-items-center gap-2" id="apolloConfirmTitle">
                    <i class="bi bi-shield-exclamation text-warning fs-5"></i>Xác nhận thao tác
                </h6>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <div class="modal-body px-4 py-3 text-muted small" id="apolloConfirmMessage">
                Bạn có chắc chắn muốn thực hiện thao tác này?
            </div>
            <div class="modal-footer border-0 pt-0 pb-3 px-4">
                <button type="button" class="btn btn-light btn-sm px-3" data-bs-dismiss="modal">Hủy bỏ</button>
                <button type="button" class="btn btn-danger btn-sm px-4 fw-semibold" id="apolloConfirmOkBtn">Xác nhận</button>
            </div>
        </div>
    </div>
</div>

<!-- Bootstrap 5 JS Bundle & Apollo UI Suite -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/apollo-ui.js?v=20261125_1"></script>
