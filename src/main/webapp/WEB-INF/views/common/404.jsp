<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="404"/>
<jsp:include page="header.jsp"/>

<section class="container center-col">
    <div class="err-huge">404</div>
    <h1>Страница не найдена</h1>
    <p class="muted">Кажется, такого адреса нет. Возможно, вы перешли по устаревшей ссылке.</p>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary">На главную</a>
</section>

<jsp:include page="footer.jsp"/>
