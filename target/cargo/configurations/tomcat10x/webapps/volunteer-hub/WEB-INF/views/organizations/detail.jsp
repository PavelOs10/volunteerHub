<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${org.name}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <a href="${pageContext.request.contextPath}/organizations" class="back-link">← Все организации</a>

    <div class="card reveal">
        <div class="org-header">
            <div class="org-logo big"><c:out value="${org.name.substring(0, 1)}"/></div>
            <div>
                <h1>
                    <c:out value="${org.name}"/>
                    <c:if test="${org.verified}"><span class="verified big">✓ Проверено</span></c:if>
                </h1>
                <c:if test="${not empty org.category}"><span class="chip chip-cat">${org.category}</span></c:if>
                <p class="org-contacts">
                    <c:if test="${not empty org.website}">🌐 <a href="${org.website}" target="_blank" rel="noopener"><c:out value="${org.website}"/></a> · </c:if>
                    <c:if test="${not empty org.email}">📧 <a href="mailto:${org.email}"><c:out value="${org.email}"/></a></c:if>
                    <c:if test="${not empty org.phone}"> · 📞 <c:out value="${org.phone}"/></c:if>
                </p>
                <c:if test="${not empty org.address}"><p>📍 <c:out value="${org.address}"/></p></c:if>
            </div>
        </div>
        <p class="org-desc"><c:out value="${org.description}"/></p>
    </div>

    <h2 class="mt">Проекты организации</h2>
    <div class="cards-grid">
        <c:forEach var="p" items="${projects}">
            <a href="${pageContext.request.contextPath}/projects/${p.id}" class="project-card reveal">
                <div class="project-card-img">
                    <div class="project-card-placeholder">
                        <c:choose>
                            <c:when test="${p.category == 'дети'}">👶</c:when>
                            <c:when test="${p.category == 'экология'}">🌿</c:when>
                            <c:when test="${p.category == 'пожилые'}">👵</c:when>
                            <c:when test="${p.category == 'поиск'}">🔎</c:when>
                            <c:when test="${p.category == 'помощь'}">🤝</c:when>
                            <c:otherwise>💚</c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="project-card-body">
                    <h3><c:out value="${p.title}"/></h3>
                    <p><c:out value="${p.shortDesc}"/></p>
                    <div class="progress"><div class="progress-bar" style="--w:${p.progressPercent()}%"></div></div>
                    <div class="progress-stats">
                        <span><fmt:formatNumber value="${p.collected}" maxFractionDigits="0"/> / <fmt:formatNumber value="${p.goalAmount}" maxFractionDigits="0"/> ₽</span>
                        <span class="percent">${p.progressPercent()}%</span>
                    </div>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty projects}">
            <p class="muted">У этой организации пока нет активных проектов.</p>
        </c:if>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
