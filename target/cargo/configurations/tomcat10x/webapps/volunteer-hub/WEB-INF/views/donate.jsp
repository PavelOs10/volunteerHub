<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Пожертвование"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="common/header.jsp"/>

<section class="container narrow">
    <div class="card reveal">
        <h1>❤️ Поддержать проект</h1>
        <div class="donate-head">
            <h2><c:out value="${project.title}"/></h2>
            <p class="muted"><c:out value="${project.organizationName}"/></p>
        </div>

        <div class="balance-big small">
            <span>Ваш баланс</span>
            <strong><fmt:formatNumber value="${u.balance}" maxFractionDigits="0"/> ₽</strong>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/donate" class="form">
            <input type="hidden" name="projectId" value="${project.id}">

            <div class="amount-presets">
                <button type="button" class="preset" onclick="setAmount(100)">100 ₽</button>
                <button type="button" class="preset" onclick="setAmount(300)">300 ₽</button>
                <button type="button" class="preset" onclick="setAmount(500)">500 ₽</button>
                <button type="button" class="preset" onclick="setAmount(1000)">1 000 ₽</button>
                <button type="button" class="preset" onclick="setAmount(3000)">3 000 ₽</button>
            </div>

            <label class="field">
                <span>Сумма пожертвования *</span>
                <input type="number" id="amount" name="amount" min="1" max="${u.balance}" required placeholder="Сумма в ₽">
                <small>За каждые 10 ₽ — +1 XP к уровню волонтёра</small>
            </label>

            <label class="field">
                <span>Сообщение (необязательно)</span>
                <textarea name="message" rows="2" maxlength="500" placeholder="Слова поддержки организаторам..."></textarea>
            </label>

            <label class="check">
                <input type="checkbox" name="anonymous"> Пожертвовать анонимно
            </label>

            <button type="submit" class="btn btn-primary btn-full btn-lg">Сделать пожертвование</button>
        </form>
    </div>
</section>

<script>
  function setAmount(v) {
    document.getElementById('amount').value = v;
    document.getElementById('amount').classList.add('pulse');
    setTimeout(()=>document.getElementById('amount').classList.remove('pulse'), 400);
  }
</script>

<jsp:include page="common/footer.jsp"/>
