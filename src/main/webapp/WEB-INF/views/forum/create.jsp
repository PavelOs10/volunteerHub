<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Новая тема"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <a href="${pageContext.request.contextPath}/forum" class="back-link">← Все темы</a>
    <div class="card reveal">
        <h1>Новая тема</h1>
        <form method="post" action="${pageContext.request.contextPath}/forum/create" class="form">
            <label class="field">
                <span>Заголовок *</span>
                <input type="text" name="title" required maxlength="200" placeholder="О чём хотите поговорить?">
            </label>
            <label class="field">
                <span>Категория</span>
                <select name="category">
                    <option value="общее">общее</option>
                    <option value="новички">новички</option>
                    <option value="мероприятия">мероприятия</option>
                    <option value="помощь">помощь</option>
                    <option value="объявления">объявления</option>
                </select>
            </label>
            <label class="field">
                <span>Содержание *</span>
                <textarea name="content" rows="8" required placeholder="Ваш вопрос или сообщение..."></textarea>
            </label>
            <div class="form-actions">
                <a href="${pageContext.request.contextPath}/forum" class="btn btn-ghost">Отмена</a>
                <button type="submit" class="btn btn-primary">Опубликовать</button>
            </div>
        </form>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
