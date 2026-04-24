<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Редактирование профиля"/>
<c:set var="u" value="${sessionScope.currentUser}"/>
<jsp:include page="../common/header.jsp"/>

<section class="container narrow">
    <div class="card reveal">
        <h1>Редактирование профиля</h1>

        <form method="post" action="${pageContext.request.contextPath}/profile/edit"
              enctype="multipart/form-data" class="form form-grid">

            <div class="field span-2 avatar-upload">
                <span>Аватар</span>
                <div class="avatar-upload-row">
                    <div class="avatar-preview" id="avatarPreview">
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
                    <div class="avatar-upload-ctrl">
                        <label class="btn btn-ghost">
                            📁 Выбрать файл
                            <input type="file" name="avatarFile" accept="image/png,image/jpeg,image/gif,image/webp"
                                   onchange="previewAvatar(this)" hidden>
                        </label>
                        <small class="muted">JPG, PNG, GIF, WebP · до 3 МБ</small>
                        <small class="muted" id="avatarFileName"></small>
                    </div>
                </div>
            </div>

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
                <span>Email (нельзя изменить)</span>
                <input type="text" value="${u.email}" disabled>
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

<script>
  function previewAvatar(input) {
    const file = input.files[0];
    if (!file) return;
    const nameEl = document.getElementById('avatarFileName');
    nameEl.textContent = '✓ ' + file.name;

    const reader = new FileReader();
    reader.onload = e => {
        const preview = document.getElementById('avatarPreview');
        preview.innerHTML = '<img src="' + e.target.result + '" alt="">';
    };
    reader.readAsDataURL(file);
  }
</script>

<jsp:include page="../common/footer.jsp"/>
