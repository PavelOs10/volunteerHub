<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="${newsItem.title}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <a href="${pageContext.request.contextPath}/news" class="back-link">← К ленте</a>
    <article class="card news-detail reveal">
        <header class="news-head">
            <span class="avatar">${fn:substring(newsItem.authorName, 0, 1)}</span>
            <div>
                <strong><c:out value="${newsItem.authorName}"/></strong>
                <small>${newsItem.createdAt.dayOfMonth}.${newsItem.createdAt.monthValue}.${newsItem.createdAt.year} · 👁 ${newsItem.views}</small>
            </div>
        </header>
        <h1><c:out value="${newsItem.title}"/></h1>
        <c:if test="${not empty newsItem.imageUrl}">
            <img src="${newsItem.imageUrl}" alt="" class="news-img">
        </c:if>
        <div class="news-body">
            <c:forEach var="para" items="${fn:split(newsItem.content, '\n')}">
                <p><c:out value="${para}"/></p>
            </c:forEach>
        </div>
        <footer class="news-foot">
            <button class="like-btn ${newsItem.likedByCurrentUser ? 'liked' : ''}"
                    data-id="${newsItem.id}" onclick="toggleLike(this)">
                <span class="heart">❤️</span>
                <span class="cnt">${newsItem.likesCount}</span>
            </button>
        </footer>
    </article>
</section>

<jsp:include page="../common/footer.jsp"/>
