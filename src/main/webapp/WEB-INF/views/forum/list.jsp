<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Форум"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>💬 Форум</h1>
        <p class="muted">Обсуждения, вопросы новичков, поиск единомышленников</p>
        <c:if test="${sessionScope.currentUser != null}">
            <a href="${pageContext.request.contextPath}/forum/create" class="btn btn-primary">+ Новая тема</a>
        </c:if>
    </div>

    <div class="topics-list">
        <c:forEach var="t" items="${topics}">
            <a href="${pageContext.request.contextPath}/forum/${t.id}" class="topic-item reveal ${t.pinned ? 'pinned' : ''}">
                <span class="avatar avatar-sm">${fn:substring(t.authorName, 0, 1)}</span>
                <div class="topic-main">
                    <h3>
                        <c:if test="${t.pinned}"><span class="pin">📌</span></c:if>
                        <c:out value="${t.title}"/>
                    </h3>
                    <small><c:out value="${t.authorName}"/> · <c:out value="${t.category}"/> · ${t.createdAt.dayOfMonth}.${t.createdAt.monthValue}</small>
                </div>
                <div class="topic-stats">
                    <span>💬 ${t.repliesCount}</span>
                    <span>👁 ${t.views}</span>
                </div>
            </a>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
