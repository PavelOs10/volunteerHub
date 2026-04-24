<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Пользователи"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin" >Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users" class="active">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations" >Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects" >Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events" >События</a>
            <a href="${pageContext.request.contextPath}/admin/news" >Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum" >Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews" >Отзывы</a>
        </nav>
    </div>

    <div class="card reveal">
        <table class="tbl tbl-admin">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Логин</th>
                    <th>Email</th>
                    <th>Роль</th>
                    <th>LVL · XP</th>
                    <th>Баланс</th>
                    <th>Пожертв.</th>
                    <th>Статус</th>
                    <th>Действия</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td>${u.id}</td>
                        <td><strong><c:out value="${u.username}"/></strong></td>
                        <td><c:out value="${u.email}"/></td>
                        <td><span class="chip ${u.admin ? 'chip-admin' : ''}">${u.role}</span></td>
                        <td>${u.level} · ${u.xp}</td>
                        <td><fmt:formatNumber value="${u.balance}" maxFractionDigits="0"/> ₽</td>
                        <td><fmt:formatNumber value="${u.totalDonated}" maxFractionDigits="0"/> ₽</td>
                        <td>
                            <c:choose>
                                <c:when test="${u.blocked}"><span class="chip chip-danger">🔒 заблокирован</span></c:when>
                                <c:otherwise><span class="chip chip-ok">✓ активен</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td class="actions">
                            <c:choose>
                                <c:when test="${u.blocked}">
                                    <form method="post" style="display:inline">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <input type="hidden" name="action" value="unblock">
                                        <button class="btn btn-sm btn-ghost">Разблок.</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${!u.admin}">
                                        <form method="post" style="display:inline" onsubmit="return confirm('Заблокировать?')">
                                            <input type="hidden" name="userId" value="${u.id}">
                                            <input type="hidden" name="action" value="block">
                                            <button class="btn btn-sm btn-danger">Блок.</button>
                                        </form>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>
                            <form method="post" style="display:inline-flex;gap:4px">
                                <input type="hidden" name="userId" value="${u.id}">
                                <input type="hidden" name="action" value="topup">
                                <input type="number" name="amount" placeholder="₽" min="1" style="width:80px;padding:6px;border-radius:8px;border:1px solid var(--border)">
                                <button class="btn btn-sm btn-ghost">+ ₽</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
