<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Организации"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin" >Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users" >Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations" class="active">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects" >Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events" >События</a>
            <a href="${pageContext.request.contextPath}/admin/news" >Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum" >Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews" >Отзывы</a>
        </nav>
    </div>

    <div class="card reveal">
        <details class="acc-item">
            <summary class="acc-head"><span>➕ Добавить организацию</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="create">

                    <div class="field span-2 avatar-upload">
                        <span>Логотип</span>
                        <div class="avatar-upload-row">
                            <div class="avatar-preview square" id="newLogoPreview">🏢</div>
                            <div class="avatar-upload-ctrl">
                                <label class="btn btn-ghost">
                                    📁 Загрузить логотип
                                    <input type="file" name="logoFile" accept="image/*"
                                           onchange="previewImg(this, 'newLogoPreview', 'newLogoName')" hidden>
                                </label>
                                <small class="muted">JPG, PNG, GIF, WebP · до 3 МБ</small>
                                <small class="muted" id="newLogoName"></small>
                            </div>
                        </div>
                    </div>

                    <label class="field"><span>Название *</span><input name="name" required></label>
                    <label class="field"><span>Категория</span>
                        <select name="category">
                            <option value="дети">дети</option>
                            <option value="экология">экология</option>
                            <option value="пожилые">пожилые</option>
                            <option value="поиск">поиск</option>
                            <option value="помощь">помощь</option>
                            <option value="медицина">медицина</option>
                        </select>
                    </label>
                    <label class="field span-2"><span>Описание</span><textarea name="description" rows="2"></textarea></label>
                    <label class="field"><span>Сайт</span><input name="website" placeholder="https://..."></label>
                    <label class="field"><span>Email</span><input name="email" type="email"></label>
                    <label class="field"><span>Телефон</span><input name="phone"></label>
                    <label class="field"><span>Адрес</span><input name="address"></label>
                    <label class="field check"><input type="checkbox" name="verified"> ✓ Проверенная</label>
                    <button class="btn btn-primary span-2">Создать</button>
                </form>
            </div>
        </details>
    </div>

    <div class="orgs-grid">
        <c:forEach var="o" items="${organizations}">
            <div class="card reveal">
                <details>
                    <summary>
                        <strong><c:out value="${o.name}"/></strong>
                        <c:if test="${o.verified}"><span class="verified">✓</span></c:if>
                        <small> · ${o.category}</small>
                    </summary>
                    <form method="post" class="form form-grid" enctype="multipart/form-data" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${o.id}">

                        <div class="field span-2 avatar-upload">
                            <span>Логотип</span>
                            <div class="avatar-upload-row">
                                <div class="avatar-preview square" id="logoPreview_${o.id}">
                                    <c:choose>
                                        <c:when test="${not empty o.logoUrl and fn:startsWith(o.logoUrl, '/')}">
                                            <img src="${pageContext.request.contextPath}${o.logoUrl}" alt="">
                                        </c:when>
                                        <c:when test="${not empty o.logoUrl}">
                                            <img src="${o.logoUrl}" alt="">
                                        </c:when>
                                        <c:otherwise>${fn:substring(o.name, 0, 1)}</c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="avatar-upload-ctrl">
                                    <label class="btn btn-ghost btn-sm">
                                        📁 Заменить логотип
                                        <input type="file" name="logoFile" accept="image/*"
                                               onchange="previewImg(this, 'logoPreview_${o.id}', 'logoName_${o.id}')" hidden>
                                    </label>
                                    <small class="muted" id="logoName_${o.id}"></small>
                                </div>
                            </div>
                        </div>

                        <label class="field"><span>Название</span><input name="name" value="${o.name}"></label>
                        <label class="field"><span>Категория</span><input name="category" value="${o.category}"></label>
                        <label class="field span-2"><span>Описание</span><textarea name="description" rows="2"><c:out value="${o.description}"/></textarea></label>
                        <label class="field"><span>Сайт</span><input name="website" value="${o.website}"></label>
                        <label class="field"><span>Email</span><input name="email" value="${o.email}"></label>
                        <label class="field"><span>Телефон</span><input name="phone" value="${o.phone}"></label>
                        <label class="field"><span>Адрес</span><input name="address" value="${o.address}"></label>
                        <label class="field check">
                            <input type="checkbox" name="verified" <c:if test="${o.verified}">checked</c:if>> ✓ Проверенная
                        </label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>
                    <form method="post" enctype="multipart/form-data" onsubmit="return confirm('Удалить организацию и все её проекты?')" style="margin-top:8px">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${o.id}">
                        <button class="btn btn-danger btn-sm">Удалить</button>
                    </form>
                </details>
            </div>
        </c:forEach>
    </div>
</section>

<script>
  function previewImg(input, previewId, nameId) {
    const file = input.files[0];
    if (!file) return;
    if (nameId) document.getElementById(nameId).textContent = '✓ ' + file.name;
    const reader = new FileReader();
    reader.onload = e => {
        document.getElementById(previewId).innerHTML = '<img src="' + e.target.result + '" alt="">';
    };
    reader.readAsDataURL(file);
  }
</script>

<jsp:include page="../common/footer.jsp"/>
