<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Проекты"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="active">Проекты</a>
        </nav>
    </div>

    <div class="card reveal">
        <details>
            <summary class="acc-head"><span>➕ Добавить проект</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid">
                    <input type="hidden" name="action" value="create">
                    <label class="field"><span>Организация *</span>
                        <select name="organizationId" required>
                            <c:forEach var="o" items="${organizations}">
                                <option value="${o.id}"><c:out value="${o.name}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field"><span>Категория</span>
                        <select name="category">
                            <option>дети</option><option>экология</option><option>пожилые</option>
                            <option>поиск</option><option>помощь</option><option>медицина</option>
                        </select>
                    </label>
                    <label class="field span-2"><span>Заголовок *</span><input name="title" required></label>
                    <label class="field span-2"><span>Краткое описание</span><input name="shortDesc"></label>
                    <label class="field span-2"><span>Полное описание</span><textarea name="fullDesc" rows="3"></textarea></label>
                    <label class="field"><span>Цель (₽)</span><input name="goalAmount" type="number" min="0"></label>
                    <label class="field"><span>Дедлайн</span><input name="deadline" type="date"></label>
                    <label class="field"><span>Город</span><input name="locationName" placeholder="Москва"></label>
                    <label class="field"><span>URL картинки</span><input name="imageUrl"></label>
                    <label class="field"><span>Широта (lat)</span><input name="latitude" type="number" step="0.0000001" placeholder="55.7558"></label>
                    <label class="field"><span>Долгота (lng)</span><input name="longitude" type="number" step="0.0000001" placeholder="37.6173"></label>
                    <label class="field"><span>Статус</span>
                        <select name="status">
                            <option value="ACTIVE">ACTIVE</option>
                            <option value="PAUSED">PAUSED</option>
                            <option value="FINISHED">FINISHED</option>
                        </select>
                    </label>
                    <button class="btn btn-primary span-2">Создать</button>
                </form>
            </div>
        </details>
    </div>

    <div class="card reveal">
        <table class="tbl tbl-admin">
            <thead>
                <tr><th>ID</th><th>Название</th><th>Организация</th><th>Категория</th><th>Сбор</th><th>Статус</th><th>Действия</th></tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${projects}">
                    <tr>
                        <td>${p.id}</td>
                        <td><c:out value="${p.title}"/></td>
                        <td><c:out value="${p.organizationName}"/></td>
                        <td>${p.category}</td>
                        <td>
                            <fmt:formatNumber value="${p.collected}" maxFractionDigits="0"/> /
                            <fmt:formatNumber value="${p.goalAmount}" maxFractionDigits="0"/> ₽
                            <small>(${p.progressPercent()}%)</small>
                        </td>
                        <td><span class="chip">${p.status}</span></td>
                        <td>
                            <form method="post" onsubmit="return confirm('Удалить проект и все его пожертвования?')" style="display:inline">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${p.id}">
                                <button class="btn btn-sm btn-danger">Удалить</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
