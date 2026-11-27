<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty param.pageTitle ? param.pageTitle : (not empty param.title ? param.title : 'Apollo Clinic - Hệ Thống Quản Lý Phòng Khám')}" /></title>
    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Cdefs%3E%3ClinearGradient id='g' x1='0' y1='0' x2='1' y2='1'%3E%3Cstop offset='0%25' stop-color='%231d63d8'/%3E%3Cstop offset='100%25' stop-color='%230ea5e9'/%3E%3C/linearGradient%3E%3C/defs%3E%3Crect width='64' height='64' rx='16' fill='url(%23g)'/%3E%3Cpath d='M26 14h12v12h12v12H38v12H26V38H14V26h12z' fill='%23ffffff' opacity='0.96'/%3E%3Cpath d='M18 32h7l3.5-7 5 14 3.5-7h9' fill='none' stroke='%231d63d8' stroke-width='3.2' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E">
    <!-- Google Fonts: Plus Jakarta Sans & Inter -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <!-- Bootstrap 5 CSS & Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <!-- Apollo Clinic Modular CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/variables.css?v=20261125_5">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/base.css?v=20261125_5">
    <c:if test="${param.includeLayout != 'false'}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/layout.css?v=20261125_5">
    </c:if>
    <c:if test="${param.authCss == 'true'}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css?v=20261125_5">
    </c:if>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/responsive.css?v=20261125_5">
</head>
