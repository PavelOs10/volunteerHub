<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
</main>

<footer class="site-footer">
    <div class="container footer-grid">
        <div class="footer-brand">
            <img class="logo-icon" src="${pageContext.request.contextPath}/assets/img/logo-small.png" alt="VolunteerHub">
            <h3>VolunteerHub</h3>
            <p>Платформа добрых дел. Помогай проектам, участвуй в событиях, прокачивай уровень волонтёра.</p>
        </div>
        <div>
            <h4>Разделы</h4>
            <a href="${pageContext.request.contextPath}/projects">Проекты</a>
            <a href="${pageContext.request.contextPath}/organizations">Организации</a>
            <a href="${pageContext.request.contextPath}/events">События</a>
            <a href="${pageContext.request.contextPath}/news">Новости</a>
        </div>
        <div>
            <h4>Сообщество</h4>
            <a href="${pageContext.request.contextPath}/forum">Форум</a>
            <a href="${pageContext.request.contextPath}/chat">Чат</a>
            <a href="${pageContext.request.contextPath}/reviews">Отзывы</a>
            <a href="${pageContext.request.contextPath}/map">Карта проектов</a>
        </div>
        <div>
            <h4>О платформе</h4>
            <p><small>Дипломный проект<br/>Java Servlets + JSP + PostgreSQL + WebSocket</small></p>
        </div>
    </div>
    <div class="container footer-bottom">
        <span>© 2026 VolunteerHub · Все добрые дела защищены ❤️</span>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
