<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Редактирование профиля"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <div class="card reveal">
        <h1>Редактирование профиля</h1>
        <form method="post" action="${pageContext.request.contextPath}/profile/edit" class="form form-grid">
            <label class="field">
                <span>Полное имя</span>
                <input type="text" name="fullName" value="${u.fullName}">
            </label>
            <label class="field">
                <span>Телефон</span>
                <input type="text" name="phone" value="${u.phone}" placeholder="+7 ...">
            </label>
            <label class="field">
                <span>Город</span>
                <input type="text" name="city" value="${u.city}">
            </label>
            <label class="field">
                <span>URL аватара</span>
                <input type="text" name="avatarUrl" value="${u.avatarUrl}" placeholder="https://...">
            </label>
            <label class="field span-2">
                <span>О себе</span>
                <textarea name="bio" rows="4" placeholder="Расскажите, почему вы здесь..."><c:out value="${u.bio}"/></textarea>
            </label>
            <div class="span-2 form-actions">
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-ghost">Отмена</a>
                <button type="submit" class="btn btn-primary">Сохранить</button>
            </div>
        </form>
    </div>
</section>

<jsp:include page="../common/footer.jsp"/>
