<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="События"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects">Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events" class="active">События</a>
            <a href="${pageContext.request.contextPath}/admin/news">Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum">Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews">Отзывы</a>
        </nav>
    </div>

    <div class="card reveal">
        <details>
            <summary class="acc-head"><span>➕ Добавить событие</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid">
                    <input type="hidden" name="action" value="create">
                    <label class="field span-2"><span>Название *</span><input name="title" required></label>
                    <label class="field span-2"><span>Описание</span><textarea name="description" rows="3"></textarea></label>
                    <label class="field"><span>Организация</span>
                        <select name="organizationId">
                            <option value="">— без организации —</option>
                            <c:forEach var="o" items="${organizations}">
                                <option value="${o.id}"><c:out value="${o.name}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field"><span>Дата и время *</span><input name="eventDate" type="datetime-local" required></label>
                    <label class="field"><span>Место</span><input name="location" placeholder="Парк Горького, Москва"></label>
                    <label class="field"><span>Макс. участников</span><input name="maxParticipants" type="number" min="1"></label>
                    <label class="field"><span>Широта</span><input name="latitude" type="number" step="0.0000001" placeholder="55.7558"></label>
                    <label class="field"><span>Долгота</span><input name="longitude" type="number" step="0.0000001" placeholder="37.6173"></label>
                    <label class="field"><span>XP за участие</span><input name="xpReward" type="number" min="10" value="50"></label>
                    <button class="btn btn-primary span-2">Создать</button>
                </form>
            </div>
        </details>
    </div>

    <h2 class="mt">Все события</h2>
    <div class="cards-grid">
        <c:forEach var="e" items="${events}">
            <div class="card reveal">
                <details>
                    <summary style="cursor:pointer">
                        <strong><c:out value="${e.title}"/></strong>
                        <small><br/>📅 ${e.eventDate.dayOfMonth}.${e.eventDate.monthValue}.${e.eventDate.year} · 📍 <c:out value="${e.location}"/> · 👥 ${e.participantsCount}</small>
                    </summary>
                    <form method="post" class="form form-grid" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${e.id}">
                        <label class="field span-2"><span>Название</span><input name="title" value="${e.title}"></label>
                        <label class="field span-2"><span>Описание</span><textarea name="description" rows="3"><c:out value="${e.description}"/></textarea></label>
                        <label class="field"><span>Организация</span>
                            <select name="organizationId">
                                <option value="">— без организации —</option>
                                <c:forEach var="o" items="${organizations}">
                                    <option value="${o.id}" <c:if test="${o.id == e.organizationId}">selected</c:if>>
                                        <c:out value="${o.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </label>
                        <label class="field"><span>Дата и время</span>
                            <input name="eventDate" type="datetime-local"
                                   value="${e.eventDate.year}-${e.eventDate.monthValue < 10 ? '0' : ''}${e.eventDate.monthValue}-${e.eventDate.dayOfMonth < 10 ? '0' : ''}${e.eventDate.dayOfMonth}T${e.eventDate.hour < 10 ? '0' : ''}${e.eventDate.hour}:${e.eventDate.minute < 10 ? '0' : ''}${e.eventDate.minute}">
                        </label>
                        <label class="field"><span>Место</span><input name="location" value="${e.location}"></label>
                        <label class="field"><span>Макс. участников</span><input name="maxParticipants" type="number" value="${e.maxParticipants}"></label>
                        <label class="field"><span>Широта</span><input name="latitude" type="number" step="0.0000001" value="${e.latitude}"></label>
                        <label class="field"><span>Долгота</span><input name="longitude" type="number" step="0.0000001" value="${e.longitude}"></label>
                        <label class="field"><span>XP за участие</span><input name="xpReward" type="number" min="10" value="${e.xpReward}"></label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>
                    <form method="post" onsubmit="return confirm('Удалить событие?')" style="margin-top:8px">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${e.id}">
                        <button class="btn btn-danger btn-sm">Удалить</button>
                    </form>
                </details>
            </div>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
