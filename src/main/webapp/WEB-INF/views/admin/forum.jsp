<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Форум"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects">Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events">События</a>
            <a href="${pageContext.request.contextPath}/admin/news">Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum" class="active">Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews">Отзывы</a>
        </nav>
    </div>

    <h2>Темы форума</h2>
    <p class="muted">Создание тем происходит пользователями. Админ может редактировать, закреплять, закрывать и удалять темы.</p>

    <div class="cards-grid">
        <c:forEach var="t" items="${topics}">
            <div class="card reveal">
                <details>
                    <summary style="cursor:pointer">
                        <strong>
                            <c:if test="${t.pinned}"><span style="color:var(--warn)">📌</span></c:if>
                            <c:if test="${t.closed}"><span style="color:var(--danger)">🔒</span></c:if>
                            <c:out value="${t.title}"/>
                        </strong>
                        <small><br/>✍️ <c:out value="${t.authorName}"/> · 📁 <c:out value="${t.category}"/> · 👁 ${t.views} · 💬 ${t.repliesCount}</small>
                    </summary>

                    <form method="post" class="form form-grid" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${t.id}">
                        <label class="field span-2"><span>Заголовок</span><input name="title" value="${t.title}"></label>
                        <label class="field"><span>Категория</span>
                            <select name="category">
                                <option value="общее"        <c:if test="${t.category == 'общее'}">selected</c:if>>общее</option>
                                <option value="новички"      <c:if test="${t.category == 'новички'}">selected</c:if>>новички</option>
                                <option value="мероприятия"  <c:if test="${t.category == 'мероприятия'}">selected</c:if>>мероприятия</option>
                                <option value="помощь"       <c:if test="${t.category == 'помощь'}">selected</c:if>>помощь</option>
                                <option value="объявления"   <c:if test="${t.category == 'объявления'}">selected</c:if>>объявления</option>
                            </select>
                        </label>
                        <div class="field">
                            <span>Флаги</span>
                            <label class="check"><input type="checkbox" name="pinned" <c:if test="${t.pinned}">checked</c:if>> 📌 Закреплено</label>
                            <label class="check"><input type="checkbox" name="closed" <c:if test="${t.closed}">checked</c:if>> 🔒 Закрыто (нельзя отвечать)</label>
                        </div>
                        <label class="field span-2"><span>Содержание</span><textarea name="content" rows="6"><c:out value="${t.content}"/></textarea></label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>

                    <div style="margin-top:10px;display:flex;gap:6px;flex-wrap:wrap">
                        <form method="post" style="display:inline">
                            <input type="hidden" name="action" value="pin">
                            <input type="hidden" name="id" value="${t.id}">
                            <button class="btn btn-ghost btn-sm">${t.pinned ? '📌 Открепить' : '📌 Закрепить'}</button>
                        </form>
                        <form method="post" style="display:inline">
                            <input type="hidden" name="action" value="close">
                            <input type="hidden" name="id" value="${t.id}">
                            <button class="btn btn-ghost btn-sm">${t.closed ? '🔓 Открыть' : '🔒 Закрыть'}</button>
                        </form>
                        <a href="${pageContext.request.contextPath}/forum/${t.id}" class="btn btn-ghost btn-sm" target="_blank">👁 Посмотреть</a>
                        <form method="post" onsubmit="return confirm('Удалить тему вместе со всеми ответами?')" style="display:inline">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${t.id}">
                            <button class="btn btn-danger btn-sm">🗑 Удалить</button>
                        </form>
                    </div>
                </details>
            </div>
        </c:forEach>
        <c:if test="${empty topics}">
            <p class="muted">Тем ещё нет.</p>
        </c:if>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
