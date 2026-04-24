<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Регистрация"/>
<jsp:include page="../common/header.jsp"/>

<section class="auth-section">
    <div class="auth-card auth-card-wide reveal">
        <div class="auth-head">
            <img class="auth-logo" src="${pageContext.request.contextPath}/assets/img/logo-full.png" alt="VolunteerHub">
            <h1>Присоединяйтесь</h1>
            <p class="muted">Бонус новичку: <strong>500 ₽</strong> стартового демо-баланса</p>
        </div>

        <c:if test="${not empty error}">
            <div class="form-error">⚠️ <c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register" class="form form-grid">
            <label class="field">
                <span>Логин *</span>
                <input type="text" name="username" value="${username}" required minlength="3"
                       pattern="[a-zA-Z0-9_]+" placeholder="ivan_petrov">
                <small>латинские буквы, цифры и _</small>
            </label>
            <label class="field">
                <span>Email *</span>
                <input type="email" name="email" value="${email}" required placeholder="you@example.com">
            </label>
            <label class="field">
                <span>Полное имя</span>
                <input type="text" name="fullName" value="${fullName}" placeholder="Иван Петров">
            </label>
            <label class="field">
                <span>Город</span>
                <input type="text" name="city" value="${city}" placeholder="Москва">
            </label>
            <label class="field">
                <span>Пароль *</span>
                <input type="password" name="password" required minlength="6" placeholder="не менее 6 символов">
            </label>
            <label class="field">
                <span>Повторите пароль *</span>
                <input type="password" name="confirm" required minlength="6" placeholder="ещё раз">
            </label>
            <button type="submit" class="btn btn-primary btn-full span-2">Создать аккаунт</button>
        </form>

        <p class="auth-footer">
            Уже есть аккаунт?
            <a href="${pageContext.request.contextPath}/login">Войти</a>
        </p>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
