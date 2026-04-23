<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Организации"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>Благотворительные организации</h1>
        <p class="muted">Проверенные и начинающие фонды на платформе</p>
    </div>

    <div class="orgs-grid">
        <c:forEach var="o" items="${organizations}">
            <a href="${pageContext.request.contextPath}/organizations/${o.id}" class="org-card reveal">
                <div class="org-card-head">
                    <div class="org-logo"><c:out value="${o.name.substring(0, 1)}"/></div>
                    <div>
                        <h3>
                            <c:out value="${o.name}"/>
                            <c:if test="${o.verified}"><span class="verified">✓</span></c:if>
                        </h3>
                        <c:if test="${not empty o.category}"><span class="chip chip-cat">${o.category}</span></c:if>
                    </div>
                </div>
                <p><c:out value="${o.description}"/></p>
                <div class="org-card-foot">
                    <span>📁 ${o.projectsCount} проект(ов)</span>
                    <c:if test="${not empty o.address}"><span>📍 <c:out value="${o.address}"/></span></c:if>
                </div>
            </a>
        </c:forEach>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
