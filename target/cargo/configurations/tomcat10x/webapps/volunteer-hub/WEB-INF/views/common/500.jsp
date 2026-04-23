<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="500"/>
<jsp:include page="header.jsp"/>

<section class="container center-col">
    <div class="err-huge">500</div>
    <h1>Что-то пошло не так</h1>
    <p class="muted">На сервере произошла ошибка. Мы уже разбираемся.</p>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary">На главную</a>
</section>

<jsp:include page="footer.jsp"/>
