<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Мой профиль"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container profile-page">

    <div class="profile-hero reveal">
        <div class="profile-hero-bg"></div>
        <div class="profile-avatar-xxl">
            <c:choose>
                <c:when test="${not empty u.avatarUrl and fn:startsWith(u.avatarUrl, '/')}">
                    <img src="${pageContext.request.contextPath}${u.avatarUrl}" alt="">
                </c:when>
                <c:when test="${not empty u.avatarUrl}">
                    <img src="${u.avatarUrl}" alt="">
                </c:when>
                <c:otherwise>${fn:substring(u.username, 0, 1)}</c:otherwise>
            </c:choose>
        </div>
        <div class="profile-hero-info">
            <h1><c:out value="${empty u.fullName ? u.username : u.fullName}"/></h1>
            <p class="muted">@<c:out value="${u.username}"/> · <c:out value="${u.email}"/><c:if test="${not empty u.city}"> · 📍 <c:out value="${u.city}"/></c:if></p>
            <c:if test="${not empty u.bio}"><p class="bio"><c:out value="${u.bio}"/></p></c:if>

            <div class="level-bar">
                <div class="level-bar-top">
                    <span class="level-num">Уровень ${u.level}</span>
                    <span class="level-xp">${u.xp} XP · до ${u.level * 500} XP</span>
                </div>
                <div class="progress progress-lg">
                    <div class="progress-bar progress-bar-gradient" style="--w:${u.levelProgressPercent()}%"></div>
                </div>
            </div>

            <div class="profile-actions">
                <a href="${pageContext.request.contextPath}/profile/edit" class="btn btn-ghost">✏️ Редактировать</a>
                <a href="${pageContext.request.contextPath}/topup" class="btn btn-primary">💰 Пополнить баланс</a>
            </div>
        </div>
    </div>

    <div class="profile-stats">
        <div class="pstat reveal">
            <span class="pstat-icon">💰</span>
            <span class="pstat-num"><fmt:formatNumber value="${u.balance}" maxFractionDigits="0"/> ₽</span>
            <span class="pstat-lbl">Баланс</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">❤️</span>
            <span class="pstat-num"><fmt:formatNumber value="${u.totalDonated}" maxFractionDigits="0"/> ₽</span>
            <span class="pstat-lbl">Всего пожертвовано</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">🏆</span>
            <span class="pstat-num">${unlockedCount} / ${totalAchievements}</span>
            <span class="pstat-lbl">Достижений</span>
        </div>
        <div class="pstat reveal">
            <span class="pstat-icon">⏱</span>
            <span class="pstat-num">${u.volunteerHours}</span>
            <span class="pstat-lbl">Часов волонтёрства</span>
        </div>
    </div>

    <div class="accordion">
        <!-- Достижения -->
        <div class="acc-item acc-open">
            <button class="acc-head"><span>🏆 Достижения</span><span class="acc-chev">▾</span></button>
            <div class="acc-body">
                <div class="ach-grid">
                    <c:forEach var="a" items="${achievements}">
                        <div class="ach-card ${a.unlocked ? 'ach-unlocked' : 'ach-locked'}">
                            <div class="ach-icon">${a.icon}</div>
                            <h4><c:out value="${a.title}"/></h4>
                            <small><c:out value="${a.description}"/></small>
                            <span class="ach-xp">+${a.xpReward} XP</span>
                            <c:if test="${!a.unlocked}"><span class="ach-lock">🔒</span></c:if>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- Мои пожертвования -->
        <div class="acc-item">
            <button class="acc-head"><span>❤️ Мои пожертвования</span><span class="acc-chev">▾</span></button>
            <div class="acc-body">
                <c:choose>
                    <c:when test="${empty myDonations}">
                        <p class="muted">Вы ещё не сделали ни одного пожертвования.
                            <a href="${pageContext.request.contextPath}/projects">Найти проект →</a></p>
                    </c:when>
                    <c:otherwise>
                        <table class="tbl">
                            <thead><tr><th>Дата</th><th>Проект</th><th>Сумма</th></tr></thead>
                            <tbody>
                                <c:forEach var="d" items="${myDonations}">
                                    <tr>
                                        <td><small>${d.createdAt.dayOfMonth}.${d.createdAt.monthValue}.${d.createdAt.year}</small></td>
                                        <td><c:out value="${d.projectTitle}"/></td>
                                        <td><strong><fmt:formatNumber value="${d.amount}" maxFractionDigits="0"/> ₽</strong></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- Мои события -->
        <div class="acc-item">
            <button class="acc-head"><span>📅 Мои события</span><span class="acc-chev">▾</span></button>
            <div class="acc-body">
                <c:choose>
                    <c:when test="${empty myEvents}">
                        <p class="muted">Нет записей на события.
                            <a href="${pageContext.request.contextPath}/events">Посмотреть события →</a></p>
                    </c:when>
                    <c:otherwise>
                        <ul class="evt-list">
                            <c:forEach var="e" items="${myEvents}">
                                <li>
                                    <strong><c:out value="${e.title}"/></strong>
                                    <small>${e.eventDate.dayOfMonth}.${e.eventDate.monthValue} · 📍 <c:out value="${e.location}"/> · +${e.xpReward} XP</small>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
