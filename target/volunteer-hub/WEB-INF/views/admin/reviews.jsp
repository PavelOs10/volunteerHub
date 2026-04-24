<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Отзывы"/>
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
            <a href="${pageContext.request.contextPath}/admin/forum">Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews" class="active">Отзывы</a>
        </nav>
    </div>

    <h2>Модерация отзывов</h2>
    <p class="muted">Одобренные отзывы показываются в публичном разделе «Отзывы».</p>

    <div class="reviews-grid">
        <c:forEach var="r" items="${reviews}">
            <div class="review-card reveal ${r.approved ? '' : 'review-hidden'}">
                <div class="review-head">
                    <span class="avatar avatar-sm">${fn:substring(r.userName, 0, 1)}</span>
                    <div>
                        <strong><c:out value="${r.userName}"/></strong>
                        <small>${r.createdAt.dayOfMonth}.${r.createdAt.monthValue}.${r.createdAt.year}</small>
                    </div>
                    <div class="rating-stars">
                        <c:forEach var="i" begin="1" end="5">
                            <span class="${i <= r.rating ? 'on' : 'off'}">★</span>
                        </c:forEach>
                    </div>
                </div>
                <p><c:out value="${r.content}"/></p>

                <div class="form-actions" style="margin-top:14px; gap:6px; flex-wrap:wrap; justify-content:flex-start">
                    <c:choose>
                        <c:when test="${r.approved}">
                            <span class="chip chip-ok">✓ Одобрен</span>
                            <form method="post" style="display:inline">
                                <input type="hidden" name="action" value="hide">
                                <input type="hidden" name="id" value="${r.id}">
                                <button class="btn btn-ghost btn-sm">👁‍🗨 Скрыть</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <span class="chip chip-danger">🔒 Скрыт</span>
                            <form method="post" style="display:inline">
                                <input type="hidden" name="action" value="approve">
                                <input type="hidden" name="id" value="${r.id}">
                                <button class="btn btn-primary btn-sm">✓ Одобрить</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <form method="post" onsubmit="return confirm('Удалить отзыв?')" style="display:inline">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${r.id}">
                        <button class="btn btn-danger btn-sm">🗑 Удалить</button>
                    </form>
                </div>
            </div>
        </c:forEach>
        <c:if test="${empty reviews}">
            <p class="muted">Отзывов пока нет.</p>
        </c:if>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
