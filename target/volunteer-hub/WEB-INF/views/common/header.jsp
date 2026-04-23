<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="user" value="${sessionScope.currentUser}" />

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle != null ? pageTitle : 'VolunteerHub'}"/> · VolunteerHub</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&family=Unbounded:wght@600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
          integrity="sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=" crossorigin=""/>
    <link rel="stylesheet" href="${ctx}/assets/css/main.css">
    <link rel="icon" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Ctext y='.9em' font-size='90'%3E💚%3C/text%3E%3C/svg%3E">
</head>
<body>

<header class="site-header">
    <div class="container nav">
        <a href="${ctx}/" class="logo">
            <span class="logo-icon">💚</span>
            <span class="logo-text">Volunteer<em>Hub</em></span>
        </a>

        <nav class="main-nav">
            <a href="${ctx}/projects">Проекты</a>
            <a href="${ctx}/organizations">Организации</a>
            <a href="${ctx}/events">События</a>
            <a href="${ctx}/news">Новости</a>
            <a href="${ctx}/forum">Форум</a>
            <a href="${ctx}/map">Карта</a>
            <a href="${ctx}/chat">Чат</a>
            <a href="${ctx}/reviews">Отзывы</a>
        </nav>

        <div class="nav-right">
            <c:choose>
                <c:when test="${user != null}">
                    <a href="${ctx}/topup" class="balance-pill" title="Пополнить баланс">
                        <span>💰</span>
                        <fmt:formatNumber value="${user.balance}" type="currency" currencySymbol="₽" maxFractionDigits="0"/>
                    </a>
                    <div class="user-menu">
                        <button class="user-btn" onclick="toggleUserMenu(event)">
                            <span class="avatar">
                                <c:choose>
                                    <c:when test="${not empty user.avatarUrl and fn:startsWith(user.avatarUrl, '/')}">
                                        <img src="${ctx}${user.avatarUrl}" alt="">
                                    </c:when>
                                    <c:when test="${not empty user.avatarUrl}">
                                        <img src="${user.avatarUrl}" alt="">
                                    </c:when>
                                    <c:otherwise>
                                        ${fn:substring(user.username, 0, 1)}
                                    </c:otherwise>
                                </c:choose>
                            </span>
                            <span class="lvl-badge">LVL ${user.level}</span>
                        </button>
                        <div class="user-dropdown" id="userDropdown">
                            <div class="dd-head">
                                <strong><c:out value="${user.username}"/></strong>
                                <small><c:out value="${user.email}"/></small>
                            </div>
                            <a href="${ctx}/profile">👤 Профиль</a>
                            <a href="${ctx}/profile/edit">✏️ Редактировать</a>
                            <a href="${ctx}/topup">💰 Пополнить баланс</a>
                            <c:if test="${user.admin}">
                                <a href="${ctx}/admin" class="admin-link">⚙️ Админ-панель</a>
                            </c:if>
                            <a href="${ctx}/logout" class="danger">🚪 Выйти</a>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/login" class="btn btn-ghost">Войти</a>
                    <a href="${ctx}/register" class="btn btn-primary">Регистрация</a>
                </c:otherwise>
            </c:choose>
            <button class="burger" onclick="document.querySelector('.main-nav').classList.toggle('open')">☰</button>
        </div>
    </div>
</header>

<c:if test="${not empty sessionScope.flashSuccess}">
    <div class="toast toast-success" data-autohide>
        <span>✅</span> <c:out value="${sessionScope.flashSuccess}"/>
        <button onclick="this.parentElement.remove()">×</button>
    </div>
    <c:remove var="flashSuccess" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashError}">
    <div class="toast toast-error" data-autohide>
        <span>⚠️</span> <c:out value="${sessionScope.flashError}"/>
        <button onclick="this.parentElement.remove()">×</button>
    </div>
    <c:remove var="flashError" scope="session"/>
</c:if>

<main class="main-content">
