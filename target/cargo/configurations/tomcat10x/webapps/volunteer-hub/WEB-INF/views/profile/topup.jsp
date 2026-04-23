<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Пополнение баланса"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <div class="card reveal">
        <h1>💰 Пополнение баланса</h1>
        <p class="muted">Это имитация платёжной системы для демонстрации. Реальные деньги не списываются.</p>

        <div class="balance-big">
            <span>Текущий баланс</span>
            <strong><fmt:formatNumber value="${u.balance}" maxFractionDigits="0"/> ₽</strong>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/topup" class="form">
            <div class="amount-presets">
                <button type="button" class="preset" onclick="setAmount(100)">100 ₽</button>
                <button type="button" class="preset" onclick="setAmount(500)">500 ₽</button>
                <button type="button" class="preset" onclick="setAmount(1000)">1 000 ₽</button>
                <button type="button" class="preset" onclick="setAmount(5000)">5 000 ₽</button>
                <button type="button" class="preset" onclick="setAmount(10000)">10 000 ₽</button>
            </div>
            <label class="field">
                <span>Произвольная сумма</span>
                <input type="number" id="amount" name="amount" min="1" max="100000" required placeholder="Введите сумму">
            </label>

            <div class="card-sim">
                <div class="card-sim-inner">
                    <div class="card-sim-logo">VISA</div>
                    <div class="card-sim-number">•••• •••• •••• 4242</div>
                    <div class="card-sim-row">
                        <small>CARD HOLDER</small>
                        <small>EXP</small>
                    </div>
                    <div class="card-sim-row">
                        <strong>DEMO USER</strong>
                        <strong>12/29</strong>
                    </div>
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-full">Пополнить →</button>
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

<jsp:include page="../common/footer.jsp"/>
