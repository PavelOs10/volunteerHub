<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Чат"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>💬 Чат волонтёров</h1>
        <p class="muted">Общайся с единомышленниками в реальном времени · <span id="onlineCount">...</span> онлайн</p>
    </div>

    <c:choose>
        <c:when test="${u == null}">
            <div class="card reveal">
                <p>Войдите, чтобы участвовать в чате.</p>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Войти</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="chat-box reveal">
                <div class="chat-messages" id="chatMessages">
                    <c:forEach var="m" items="${history}">
                        <div class="chat-msg ${m.userId == u.id ? 'chat-msg-me' : ''}">
                            <span class="avatar avatar-sm">${fn:substring(m.username, 0, 1)}</span>
                            <div>
                                <div class="chat-msg-head">
                                    <strong><c:out value="${m.username}"/></strong>
                                    <small>${m.createdAt.hour}:${m.createdAt.minute < 10 ? '0' : ''}${m.createdAt.minute}</small>
                                </div>
                                <div class="chat-msg-text"><c:out value="${m.content}"/></div>
                            </div>
                        </div>
                    </c:forEach>
                </div>

                <form class="chat-form" onsubmit="return sendChat(event)">
                    <input type="text" id="chatInput" maxlength="500" autocomplete="off" placeholder="Напишите сообщение и нажмите Enter..." required>
                    <button type="submit" class="btn btn-primary">Отправить →</button>
                </form>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<c:if test="${u != null}">
<script>
    window.__CHAT = {
        wsUrl: (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + '${pageContext.request.contextPath}/ws/chat',
        myId: ${u.id},
        myName: '<c:out value="${u.username}"/>'
    };
</script>
</c:if>

<jsp:include page="../common/footer.jsp"/>
