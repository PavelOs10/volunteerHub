<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Организации"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations" class="active">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects">Проекты</a>
        </nav>
    </div>

    <div class="card reveal">
        <details class="acc-item">
            <summary class="acc-head"><span>➕ Добавить организацию</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid">
                    <input type="hidden" name="action" value="create">
                    <label class="field"><span>Название *</span><input name="name" required></label>
                    <label class="field"><span>Категория</span>
                        <select name="category">
                            <option value="дети">дети</option>
                            <option value="экология">экология</option>
                            <option value="пожилые">пожилые</option>
                            <option value="поиск">поиск</option>
                            <option value="помощь">помощь</option>
                            <option value="медицина">медицина</option>
                        </select>
                    </label>
                    <label class="field span-2"><span>Описание</span><textarea name="description" rows="2"></textarea></label>
                    <label class="field"><span>Сайт</span><input name="website" placeholder="https://..."></label>
                    <label class="field"><span>Email</span><input name="email" type="email"></label>
                    <label class="field"><span>Телефон</span><input name="phone"></label>
                    <label class="field"><span>Адрес</span><input name="address"></label>
                    <label class="field check"><input type="checkbox" name="verified"> ✓ Проверенная</label>
                    <button class="btn btn-primary span-2">Создать</button>
                </form>
            </div>
        </details>
    </div>

    <div class="orgs-grid">
        <c:forEach var="o" items="${organizations}">
            <div class="card reveal">
                <details>
                    <summary>
                        <strong><c:out value="${o.name}"/></strong>
                        <c:if test="${o.verified}"><span class="verified">✓</span></c:if>
                        <small> · ${o.category}</small>
                    </summary>
                    <form method="post" class="form form-grid" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${o.id}">
                        <label class="field"><span>Название</span><input name="name" value="${o.name}"></label>
                        <label class="field"><span>Категория</span><input name="category" value="${o.category}"></label>
                        <label class="field span-2"><span>Описание</span><textarea name="description" rows="2"><c:out value="${o.description}"/></textarea></label>
                        <label class="field"><span>Сайт</span><input name="website" value="${o.website}"></label>
                        <label class="field"><span>Email</span><input name="email" value="${o.email}"></label>
                        <label class="field"><span>Телефон</span><input name="phone" value="${o.phone}"></label>
                        <label class="field"><span>Адрес</span><input name="address" value="${o.address}"></label>
                        <label class="field check">
                            <input type="checkbox" name="verified" <c:if test="${o.verified}">checked</c:if>> ✓ Проверенная
                        </label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>
                    <form method="post" onsubmit="return confirm('Удалить организацию и все её проекты?')" style="margin-top:8px">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${o.id}">
                        <button class="btn btn-danger btn-sm">Удалить</button>
                    </form>
                </details>
            </div>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
