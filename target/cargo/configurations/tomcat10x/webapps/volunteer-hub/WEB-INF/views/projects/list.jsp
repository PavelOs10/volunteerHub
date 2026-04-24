<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Проекты"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>Благотворительные проекты</h1>
        <p class="muted">Выберите, кому хотите помочь</p>
    </div>

    <form class="filter-bar reveal" method="get" action="${pageContext.request.contextPath}/projects">
        <label>
            Категория:
            <select name="category" onchange="this.form.submit()">
                <option value="">Все</option>
                <c:forEach var="cat" items="${['дети','экология','пожилые','поиск','помощь']}">
                    <option value="${cat}" <c:if test="${filterCategory == cat}">selected</c:if>>${cat}</option>
                </c:forEach>
            </select>
        </label>
        <label>
            Статус:
            <select name="status" onchange="this.form.submit()">
                <option value="">Все</option>
                <option value="ACTIVE"   <c:if test="${filterStatus == 'ACTIVE'}">selected</c:if>>Активные</option>
                <option value="FINISHED" <c:if test="${filterStatus == 'FINISHED'}">selected</c:if>>Завершённые</option>
                <option value="PAUSED"   <c:if test="${filterStatus == 'PAUSED'}">selected</c:if>>На паузе</option>
            </select>
        </label>
        <a href="${pageContext.request.contextPath}/projects" class="btn btn-ghost">Сбросить</a>
    </form>

    <div class="cards-grid">
        <c:forEach var="p" items="${projects}">
            <a href="${pageContext.request.contextPath}/projects/${p.id}" class="project-card reveal">
                <div class="project-card-img">
                    <c:choose>
                        <c:when test="${not empty p.imageUrl}"><img src="${fn:startsWith(p.imageUrl, '/') ? pageContext.request.contextPath : ''}${p.imageUrl}" alt=""></c:when>
                        <c:otherwise>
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
                        </c:otherwise>
                    </c:choose>
                    <span class="chip chip-cat">${p.category}</span>
                    <c:if test="${p.status != 'ACTIVE'}">
                        <span class="chip chip-status">
                            <c:choose>
                                <c:when test="${p.status == 'FINISHED'}">✓ завершён</c:when>
                                <c:otherwise>⏸ на паузе</c:otherwise>
                            </c:choose>
                        </span>
                    </c:if>
                </div>
                <div class="project-card-body">
                    <span class="org-name"><c:out value="${p.organizationName}"/></span>
                    <h3><c:out value="${p.title}"/></h3>
                    <p><c:out value="${p.shortDesc}"/></p>
                    <div class="progress">
                        <div class="progress-bar" style="--w:${p.progressPercent()}%"></div>
                    </div>
                    <div class="progress-stats">
                        <span><strong><fmt:formatNumber value="${p.collected}" maxFractionDigits="0"/> ₽</strong>
                              из <fmt:formatNumber value="${p.goalAmount}" maxFractionDigits="0"/> ₽</span>
                        <span class="percent">${p.progressPercent()}%</span>
                    </div>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty projects}">
            <div class="empty">Нет проектов по выбранным фильтрам</div>
        </c:if>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
