<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="События"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>📅 Волонтёрские события</h1>
        <p class="muted">Приходите, помогайте и получайте XP за участие</p>
        <div class="view-toggle">
            <button class="btn btn-ghost active" onclick="switchView('list')">📋 Список</button>
            <button class="btn btn-ghost" onclick="switchView('cal')">📆 Календарь</button>
        </div>
    </div>

    <div id="view-list">
        <div class="events-grid">
            <c:forEach var="e" items="${events}">
                <div class="event-card reveal">
                    <div class="event-card-date">
                        <strong>${e.eventDate.dayOfMonth}</strong>
                        <small>
                            <c:choose>
                                <c:when test="${e.eventDate.monthValue == 1}">янв</c:when>
                                <c:when test="${e.eventDate.monthValue == 2}">фев</c:when>
                                <c:when test="${e.eventDate.monthValue == 3}">мар</c:when>
                                <c:when test="${e.eventDate.monthValue == 4}">апр</c:when>
                                <c:when test="${e.eventDate.monthValue == 5}">май</c:when>
                                <c:when test="${e.eventDate.monthValue == 6}">июн</c:when>
                                <c:when test="${e.eventDate.monthValue == 7}">июл</c:when>
                                <c:when test="${e.eventDate.monthValue == 8}">авг</c:when>
                                <c:when test="${e.eventDate.monthValue == 9}">сен</c:when>
                                <c:when test="${e.eventDate.monthValue == 10}">окт</c:when>
                                <c:when test="${e.eventDate.monthValue == 11}">ноя</c:when>
                                <c:otherwise>дек</c:otherwise>
                            </c:choose>
                        </small>
                    </div>
                    <div class="event-card-body">
                        <h3><c:out value="${e.title}"/></h3>
                        <p><c:out value="${e.description}"/></p>
                        <p class="event-meta">
                            📍 <c:out value="${e.location}"/><br/>
                            🕒 ${e.eventDate.hour}:${e.eventDate.minute < 10 ? '0' : ''}${e.eventDate.minute}
                            <c:if test="${not empty e.organizationName}"> · <c:out value="${e.organizationName}"/></c:if>
                        </p>
                        <div class="event-card-foot">
                            <span class="xp-pill">+${e.xpReward} XP</span>
                            <span class="muted">👥 ${e.participantsCount}<c:if test="${e.maxParticipants != null}"> / ${e.maxParticipants}</c:if></span>
                            <c:choose>
                                <c:when test="${sessionScope.currentUser == null}">
                                    <a href="${pageContext.request.contextPath}/login" class="btn btn-ghost btn-sm">Войдите</a>
                                </c:when>
                                <c:when test="${e.currentUserJoined}">
                                    <form method="post" action="${pageContext.request.contextPath}/events/leave" style="display:inline">
                                        <input type="hidden" name="eventId" value="${e.id}">
                                        <button class="btn btn-ghost btn-sm">✓ Вы записаны · отменить</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/events/join" style="display:inline">
                                        <input type="hidden" name="eventId" value="${e.id}">
                                        <button class="btn btn-primary btn-sm">Записаться</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>

    <div id="view-cal" style="display:none">
        <div class="card reveal">
            <div class="cal-head">
                <button onclick="calPrev()">←</button>
                <h2 id="calTitle"></h2>
                <button onclick="calNext()">→</button>
            </div>
            <div class="cal-names" id="calNames"></div>
            <div class="cal-grid" id="calGrid"></div>
        </div>
    </div>
</section>

<script>
    // Подготовка данных событий для календаря
    window.__EVENTS = [
        <c:forEach var="e" items="${events}" varStatus="s">
          { id: ${e.id},
            title: "<c:out value="${fn:replace(e.title, '\"', '\\\"')}"/>",
            year: ${e.eventDate.year},
            month: ${e.eventDate.monthValue},
            day: ${e.eventDate.dayOfMonth}
          }<c:if test="${!s.last}">,</c:if>
        </c:forEach>
    ];
</script>

<jsp:include page="../common/footer.jsp"/>
