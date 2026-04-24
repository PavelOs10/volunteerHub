<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Главная"/>
<jsp:include page="common/header.jsp"/>

<section class="hero">
    <div class="hero-bg-grid"></div>
    <div class="hero-blob hero-blob-1"></div>
    <div class="hero-blob hero-blob-2"></div>
    <div class="container hero-inner">
        <div class="hero-badge reveal">🌱 Дипломный проект · Java Servlets + JSP + PostgreSQL</div>
        <h1 class="hero-title reveal">
            Делай <span class="gradient-text">добрые дела</span><br/>
            вместе с&nbsp;тысячами волонтёров
        </h1>
        <p class="hero-sub reveal">
            Проверенные благотворительные фонды, открытая статистика сборов,
            события, рейтинг, достижения и чат в реальном времени — всё в одном месте.
        </p>
        <div class="hero-cta reveal">
            <a href="${pageContext.request.contextPath}/projects" class="btn btn-primary btn-lg">Найти проект</a>
            <a href="${pageContext.request.contextPath}/map" class="btn btn-ghost btn-lg">🗺️ Карта проектов</a>
        </div>

        <div class="stats-row">
            <div class="stat reveal">
                <span class="stat-num" data-count="${statUsers}">0</span>
                <span class="stat-label">волонтёров</span>
            </div>
            <div class="stat reveal">
                <span class="stat-num" data-count="${statOrgs}">0</span>
                <span class="stat-label">организаций</span>
            </div>
            <div class="stat reveal">
                <span class="stat-num" data-count="${statProjects}">0</span>
                <span class="stat-label">проектов</span>
            </div>
            <div class="stat reveal">
                <span class="stat-num" data-count="${statCollected.intValue()}">0</span>
                <span class="stat-label">собрано ₽</span>
            </div>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head">
            <h2>Активные проекты</h2>
            <a href="${pageContext.request.contextPath}/projects" class="link-arrow">Все проекты →</a>
        </div>

        <div class="cards-grid">
            <c:forEach var="p" items="${topProjects}">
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
                    </div>
                    <div class="project-card-body">
                        <span class="org-name"><c:out value="${p.organizationName}"/></span>
                        <h3><c:out value="${p.title}"/></h3>
                        <p><c:out value="${p.shortDesc}"/></p>
                        <div class="progress">
                            <div class="progress-bar" style="--w:${p.progressPercent()}%"></div>
                        </div>
                        <div class="progress-stats">
                            <span><strong><fmt:formatNumber value="${p.collected}" maxFractionDigits="0"/> ₽</strong> из <fmt:formatNumber value="${p.goalAmount}" maxFractionDigits="0"/> ₽</span>
                            <span class="percent">${p.progressPercent()}%</span>
                        </div>
                    </div>
                </a>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section section-alt">
    <div class="container two-col">
        <div class="col">
            <h2>🏆 Топ волонтёров</h2>
            <p class="muted">Рейтинг формируется по XP за пожертвования, события и активность на форуме.</p>
            <ol class="leaderboard">
                <c:forEach var="v" items="${topVolunteers}" varStatus="s">
                    <li class="leader-item reveal">
                        <span class="rank rank-${s.index + 1}">${s.index + 1}</span>
                        <span class="avatar avatar-sm">${fn:substring(v.username, 0, 1)}</span>
                        <div class="leader-info">
                            <strong><c:out value="${v.username}"/></strong>
                            <small>LVL ${v.level} · <c:out value="${v.city}"/></small>
                        </div>
                        <span class="xp-pill">${v.xp} XP</span>
                    </li>
                </c:forEach>
            </ol>
        </div>
        <div class="col">
            <h2>📅 Ближайшие события</h2>
            <p class="muted">Зарегистрируйся и получи XP за участие.</p>
            <div class="events-list">
                <c:forEach var="e" items="${upcomingEvents}">
                    <div class="event-item reveal">
                        <div class="event-date">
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
                        <div class="event-body">
                            <h4><c:out value="${e.title}"/></h4>
                            <small>📍 <c:out value="${e.location}"/> · 🎁 +${e.xpReward} XP</small>
                        </div>
                    </div>
                </c:forEach>
            </div>
            <a href="${pageContext.request.contextPath}/events" class="btn btn-ghost">Все события →</a>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <h2>Почему VolunteerHub?</h2>
        <div class="features-grid">
            <div class="feature-card reveal">
                <div class="feature-icon">🎮</div>
                <h3>Геймификация</h3>
                <p>XP за пожертвования и события, уровни, 10 достижений и рейтинг волонтёров.</p>
            </div>
            <div class="feature-card reveal">
                <div class="feature-icon">🗺️</div>
                <h3>Карта проектов</h3>
                <p>Интерактивная карта показывает, где именно нужна помощь в вашем городе.</p>
            </div>
            <div class="feature-card reveal">
                <div class="feature-icon">💬</div>
                <h3>Чат в реальном времени</h3>
                <p>WebSocket-чат для быстрой коммуникации между волонтёрами.</p>
            </div>
            <div class="feature-card reveal">
                <div class="feature-icon">✅</div>
                <h3>Проверенные фонды</h3>
                <p>Организации с галочкой верификации прошли модерацию.</p>
            </div>
            <div class="feature-card reveal">
                <div class="feature-icon">🔒</div>
                <h3>Безопасность</h3>
                <p>Пароли шифруются BCrypt, сессии защищены HttpOnly-куками.</p>
            </div>
            <div class="feature-card reveal">
                <div class="feature-icon">📊</div>
                <h3>Прозрачность</h3>
                <p>Открытая статистика сборов: видно сколько собрано и куда ушло.</p>
            </div>
        </div>
    </div>
</section>

<jsp:include page="common/footer.jsp"/>
