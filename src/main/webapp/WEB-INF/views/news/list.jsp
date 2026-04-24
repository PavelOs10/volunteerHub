<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Новости"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>📰 Лента новостей</h1>
        <p class="muted">Новости платформы, фондов и акций</p>
    </div>

    <div class="news-list">
        <c:forEach var="n" items="${news}">
            <article class="news-card reveal">
                <header class="news-head">
                    <span class="avatar avatar-sm">${fn:substring(n.authorName, 0, 1)}</span>
                    <div>
                        <strong><c:out value="${n.authorName}"/></strong>
                        <small>${n.createdAt.dayOfMonth}.${n.createdAt.monthValue}.${n.createdAt.year}</small>
                    </div>
                </header>
                <h2><a href="${pageContext.request.contextPath}/news/${n.id}"><c:out value="${n.title}"/></a></h2>
                <c:if test="${not empty n.imageUrl}">
                    <img src="${fn:startsWith(n.imageUrl, '/') ? pageContext.request.contextPath : ''}${n.imageUrl}" alt="" class="news-img">
                </c:if>
                <p class="news-content">
                    <c:out value="${fn:length(n.content) > 300 ? fn:substring(n.content, 0, 300).concat('...') : n.content}"/>
                </p>
                <footer class="news-foot">
                    <button class="like-btn ${n.likedByCurrentUser ? 'liked' : ''}"
                            data-id="${n.id}" onclick="toggleLike(this)">
                        <span class="heart">❤️</span>
                        <span class="cnt">${n.likesCount}</span>
                    </button>
                    <span class="views">👁 ${n.views}</span>
                    <a href="${pageContext.request.contextPath}/news/${n.id}" class="link-arrow">Читать →</a>
                </footer>
            </article>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
