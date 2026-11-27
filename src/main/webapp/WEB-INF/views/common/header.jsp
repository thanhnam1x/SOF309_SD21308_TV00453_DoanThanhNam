<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<jsp:include page="/WEB-INF/views/layout/head.jsp">
    <jsp:param name="pageTitle" value="${param.title}" />
</jsp:include>
<body>
    <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />
    <div class="app-wrapper">
