<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="${topic.title}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <a href="${pageContext.request.contextPath}/forum" class="back-link">← Все темы</a>

    <article class="card topic-header reveal">
        <div class="topic-meta">
            <span class="avatar">${fn:substring(topic.authorName, 0, 1)}</span>
            <div>
                <strong><c:out value="${topic.authorName}"/></strong>
                <small><c:out value="${topic.category}"/> · ${topic.createdAt.dayOfMonth}.${topic.createdAt.monthValue}.${topic.createdAt.year}</small>
            </div>
        </div>
        <h1>
            <c:if test="${topic.pinned}"><span class="pin">📌</span></c:if>
            <c:out value="${topic.title}"/>
        </h1>
        <div class="topic-content">
            <c:forEach var="para" items="${fn:split(topic.content, '\n')}">
                <p><c:out value="${para}"/></p>
            </c:forEach>
        </div>
    </article>

    <h2 class="mt">Ответы (${fn:length(replies)})</h2>

    <div class="replies">
        <c:forEach var="r" items="${replies}">
            <div class="reply-item reveal">
                <span class="avatar avatar-sm">${fn:substring(r.authorName, 0, 1)}</span>
                <div class="reply-body">
                    <header><strong><c:out value="${r.authorName}"/></strong>
                        <small>${r.createdAt.dayOfMonth}.${r.createdAt.monthValue} в ${r.createdAt.hour}:${r.createdAt.minute < 10 ? '0' : ''}${r.createdAt.minute}</small>
                    </header>
                    <p><c:out value="${r.content}"/></p>
                </div>
            </div>
        </c:forEach>
        <c:if test="${empty replies}">
            <p class="muted">Пока нет ответов. Будьте первым!</p>
        </c:if>
    </div>

    <c:if test="${sessionScope.currentUser != null and !topic.closed}">
        <form method="post" action="${pageContext.request.contextPath}/forum/reply" class="form card reveal">
            <h3>Ваш ответ</h3>
            <input type="hidden" name="topicId" value="${topic.id}">
            <textarea name="content" rows="4" required placeholder="Напишите ответ..."></textarea>
            <button type="submit" class="btn btn-primary">Ответить</button>
        </form>
    </c:if>
</section>

<jsp:include page="../common/footer.jsp"/>
