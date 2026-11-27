<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 
    Trang điều hướng khởi đầu của ứng dụng Apollo Clinic (welcome-file trong web.xml).
    - Nếu đã đăng nhập: Chuyển hướng về trang chủ (/home).
    - Nếu chưa đăng nhập: Chuyển hướng về trang đăng nhập (/auth/login).
--%>
<c:choose>
    <c:when test="${not empty sessionScope.currentUser or not empty sessionScope.user}">
        <c:redirect url="/home" />
    </c:when>
    <c:otherwise>
        <c:redirect url="/auth/login" />
    </c:otherwise>
</c:choose>
