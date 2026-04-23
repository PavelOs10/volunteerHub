<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Отзывы"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>⭐ Отзывы о платформе</h1>
        <p class="muted">Средняя оценка: <strong><fmt:formatNumber value="${averageRating}" maxFractionDigits="1"/></strong> / 5.0 · всего отзывов: ${fn:length(reviews)}</p>
    </div>

    <c:if test="${sessionScope.currentUser != null}">
        <div class="card reveal">
            <h2>Оставить отзыв</h2>
            <form method="post" action="${pageContext.request.contextPath}/reviews/create" class="form">
                <div class="star-rating">
                    <c:forEach var="i" begin="1" end="5">
                        <input type="radio" name="rating" id="r${i}" value="${i}" required>
                        <label for="r${i}">★</label>
                    </c:forEach>
                </div>
                <label class="field">
                    <span>Ваш отзыв *</span>
                    <textarea name="content" rows="4" required minlength="5" maxlength="1000"
                              placeholder="Что вам понравилось, что хотелось бы улучшить..."></textarea>
                </label>
                <button type="submit" class="btn btn-primary">Опубликовать отзыв</button>
            </form>
        </div>
    </c:if>

    <div class="reviews-grid">
        <c:forEach var="r" items="${reviews}">
            <div class="review-card reveal">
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
            </div>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
