<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Админ-панель"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin" class="active">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users" >Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations" >Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects" >Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events" >События</a>
            <a href="${pageContext.request.contextPath}/admin/news" >Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum" >Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews" >Отзывы</a>
        </nav>
    </div>

    <div class="admin-stats">
        <div class="pstat reveal">
            <span class="pstat-icon">👥</span>
            <span class="pstat-num">${statUsers}</span>
            <span class="pstat-lbl">Пользователей</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">🏢</span>
            <span class="pstat-num">${statOrgs}</span>
            <span class="pstat-lbl">Организаций</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">📁</span>
            <span class="pstat-num">${statProjects}</span>
            <span class="pstat-lbl">Проектов</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">💰</span>
            <span class="pstat-num"><fmt:formatNumber value="${statCollected}" maxFractionDigits="0"/> ₽</span>
            <span class="pstat-lbl">Собрано</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">❤️</span>
            <span class="pstat-num"><fmt:formatNumber value="${statDonations}" maxFractionDigits="0"/> ₽</span>
            <span class="pstat-lbl">Суммарно пожертвовано</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">⭐</span>
            <span class="pstat-num">${statReviews}</span>
            <span class="pstat-lbl">Отзывов</span>
        </div>
    </div>

    <div class="admin-quick-links">
        <a href="${pageContext.request.contextPath}/admin/users" class="card reveal">
            <h3>👥 Пользователи</h3>
            <p>Блокировка, пополнение баланса, статистика</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/organizations" class="card reveal">
            <h3>🏢 Организации</h3>
            <p>Добавление, верификация, логотипы</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/projects" class="card reveal">
            <h3>📁 Проекты</h3>
            <p>Управление сборами, обложки</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/events" class="card reveal">
            <h3>📅 События</h3>
            <p>Создание и редактирование волонтёрских событий</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/news" class="card reveal">
            <h3>📰 Новости</h3>
            <p>Публикация, редактирование, обложки</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/forum" class="card reveal">
            <h3>💬 Форум</h3>
            <p>Модерация тем, закрепление, удаление</p>
        </a>
        <a href="${pageContext.request.contextPath}/admin/reviews" class="card reveal">
            <h3>⭐ Отзывы</h3>
            <p>Одобрение, скрытие, удаление отзывов</p>
        </a>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
