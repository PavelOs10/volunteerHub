<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${project.title}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container project-detail">
    <a href="${pageContext.request.contextPath}/projects" class="back-link">← Все проекты</a>

    <div class="project-head reveal">
        <span class="chip chip-cat">${project.category}</span>
        <h1><c:out value="${project.title}"/></h1>
        <p class="muted">
            Организация:
            <a href="${pageContext.request.contextPath}/organizations/${project.organizationId}">
                <strong><c:out value="${project.organizationName}"/></strong>
            </a>
            <c:if test="${not empty project.locationName}"> · 📍 <c:out value="${project.locationName}"/></c:if>
        </p>
    </div>

    <div class="project-grid">
        <div class="project-main">
            <div class="card reveal">
                <c:if test="${not empty project.imageUrl}">
                    <img src="${fn:startsWith(project.imageUrl, '/') ? pageContext.request.contextPath : ''}${project.imageUrl}" alt="" class="project-hero-img">
                </c:if>
                <h2>О проекте</h2>
                <p class="project-desc"><c:out value="${project.fullDesc}"/></p>
            </div>

            <div class="card reveal">
                <h2>Последние пожертвования</h2>
                <c:choose>
                    <c:when test="${empty donations}">
                        <p class="muted">Пока никто не пожертвовал. Станьте первым! 🌱</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="donate-list">
                            <c:forEach var="d" items="${donations}">
                                <li>
                                    <span class="donate-user">👤 <c:out value="${d.userName}"/></span>
                                    <strong class="donate-amt"><fmt:formatNumber value="${d.amount}" maxFractionDigits="0"/> ₽</strong>
                                    <c:if test="${not empty d.message}">
                                        <em class="donate-msg">«<c:out value="${d.message}"/>»</em>
                                    </c:if>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <aside class="project-aside">
            <div class="card stick reveal">
                <div class="big-progress">
                    <div class="big-progress-num">${project.progressPercent()}%</div>
                    <div class="progress progress-lg">
                        <div class="progress-bar progress-bar-gradient" style="--w:${project.progressPercent()}%"></div>
                    </div>
                    <div class="big-progress-stats">
                        <div>
                            <small>Собрано</small>
                            <strong><fmt:formatNumber value="${project.collected}" maxFractionDigits="0"/> ₽</strong>
                        </div>
                        <div>
                            <small>Цель</small>
                            <strong><fmt:formatNumber value="${project.goalAmount}" maxFractionDigits="0"/> ₽</strong>
                        </div>
                    </div>
                </div>

                <c:if test="${project.deadline != null}">
                    <p class="deadline">⏳ Дедлайн: ${project.deadline.dayOfMonth}.${project.deadline.monthValue}.${project.deadline.year}</p>
                </c:if>

                <c:choose>
                    <c:when test="${project.status == 'ACTIVE'}">
                        <a href="${pageContext.request.contextPath}/donate?projectId=${project.id}"
                           class="btn btn-primary btn-full btn-lg">❤️ Поддержать</a>
                    </c:when>
                    <c:otherwise>
                        <button disabled class="btn btn-ghost btn-full">Сбор завершён</button>
                    </c:otherwise>
                </c:choose>
            </div>
        </aside>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
