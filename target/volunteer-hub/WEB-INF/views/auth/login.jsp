<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Вход"/>
<jsp:include page="../common/header.jsp"/>

<section class="auth-section">
    <div class="auth-card reveal">
        <div class="auth-head">
            <img class="auth-logo" src="${pageContext.request.contextPath}/assets/img/logo-full.png" alt="VolunteerHub">
            <h1>Рады видеть снова</h1>
            <p class="muted">Войди, чтобы продолжить делать добро</p>
        </div>

        <c:if test="${not empty error}">
            <div class="form-error">⚠️ <c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" class="form" autocomplete="on">
            <label class="field">
                <span>Email</span>
                <input type="email" name="email" value="${email}" required placeholder="you@example.com">
            </label>
            <label class="field">
                <span>Пароль</span>
                <input type="password" name="password" required minlength="6" placeholder="••••••••">
            </label>
            <button type="submit" class="btn btn-primary btn-full">Войти →</button>
        </form>

        <p class="auth-footer">
            Ещё нет аккаунта?
            <a href="${pageContext.request.contextPath}/register">Зарегистрируйся</a>
        </p>

        <div class="demo-hint">
            <strong>Демо-доступ:</strong><br/>
            admin@vhub.ru / password123 (админ)<br/>
            demo@mail.ru / password123 (пользователь)
        </div>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
