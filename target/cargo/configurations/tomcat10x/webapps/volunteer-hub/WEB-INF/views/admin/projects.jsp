<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Проекты"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin" >Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users" >Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations" >Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="active">Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events" >События</a>
            <a href="${pageContext.request.contextPath}/admin/news" >Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum" >Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews" >Отзывы</a>
        </nav>
    </div>

    <div class="card reveal">
        <details>
            <summary class="acc-head"><span>➕ Добавить проект</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="create">

                    <div class="field span-2 avatar-upload">
                        <span>Обложка проекта</span>
                        <div class="avatar-upload-row">
                            <div class="avatar-preview cover" id="newCoverPreview">🖼️</div>
                            <div class="avatar-upload-ctrl">
                                <label class="btn btn-ghost">
                                    📁 Загрузить обложку
                                    <input type="file" name="coverFile" accept="image/*"
                                           onchange="previewImg(this, 'newCoverPreview', 'newCoverName')" hidden>
                                </label>
                                <small class="muted">JPG, PNG, GIF, WebP · до 5 МБ</small>
                                <small class="muted" id="newCoverName"></small>
                            </div>
                        </div>
                    </div>

                    <label class="field"><span>Организация *</span>
                        <select name="organizationId" required>
                            <c:forEach var="o" items="${organizations}">
                                <option value="${o.id}"><c:out value="${o.name}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field"><span>Категория</span>
                        <select name="category">
                            <option>дети</option><option>экология</option><option>пожилые</option>
                            <option>поиск</option><option>помощь</option><option>медицина</option>
                        </select>
                    </label>
                    <label class="field span-2"><span>Заголовок *</span><input name="title" required></label>
                    <label class="field span-2"><span>Краткое описание</span><input name="shortDesc"></label>
                    <label class="field span-2"><span>Полное описание</span><textarea name="fullDesc" rows="3"></textarea></label>
                    <label class="field"><span>Цель (₽)</span><input name="goalAmount" type="number" min="0"></label>
                    <label class="field"><span>Дедлайн</span><input name="deadline" type="date"></label>
                    <label class="field"><span>Город</span><input name="locationName" placeholder="Москва"></label>
                    <label class="field"><span>Широта (lat)</span><input name="latitude" type="number" step="0.0000001" placeholder="55.7558"></label>
                    <label class="field"><span>Долгота (lng)</span><input name="longitude" type="number" step="0.0000001" placeholder="37.6173"></label>
                    <label class="field"><span>Статус</span>
                        <select name="status">
                            <option value="ACTIVE">ACTIVE</option>
                            <option value="PAUSED">PAUSED</option>
                            <option value="FINISHED">FINISHED</option>
                        </select>
                    </label>
                    <button class="btn btn-primary span-2">Создать</button>
                </form>
            </div>
        </details>
    </div>

    <h2 class="mt">Существующие проекты</h2>
    <div class="cards-grid">
        <c:forEach var="p" items="${projects}">
            <div class="card reveal">
                <details>
                    <summary style="display:flex;gap:10px;align-items:center;cursor:pointer">
                        <c:if test="${not empty p.imageUrl}">
                            <div class="avatar-preview cover-thumb">
                                <c:choose>
                                    <c:when test="${fn:startsWith(p.imageUrl, '/')}">
                                        <img src="${pageContext.request.contextPath}${p.imageUrl}" alt="">
                                    </c:when>
                                    <c:otherwise><img src="${p.imageUrl}" alt=""></c:otherwise>
                                </c:choose>
                            </div>
                        </c:if>
                        <div>
                            <strong><c:out value="${p.title}"/></strong>
                            <small><br/><c:out value="${p.organizationName}"/> · ${p.status} · ${p.progressPercent}%</small>
                        </div>
                    </summary>
                    <form method="post" class="form form-grid" enctype="multipart/form-data" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${p.id}">

                        <div class="field span-2 avatar-upload">
                            <span>Обложка</span>
                            <div class="avatar-upload-row">
                                <div class="avatar-preview cover" id="coverPreview_${p.id}">
                                    <c:choose>
                                        <c:when test="${not empty p.imageUrl and fn:startsWith(p.imageUrl, '/')}">
                                            <img src="${pageContext.request.contextPath}${p.imageUrl}" alt="">
                                        </c:when>
                                        <c:when test="${not empty p.imageUrl}">
                                            <img src="${p.imageUrl}" alt="">
                                        </c:when>
                                        <c:otherwise>🖼️</c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="avatar-upload-ctrl">
                                    <label class="btn btn-ghost btn-sm">
                                        📁 Заменить обложку
                                        <input type="file" name="coverFile" accept="image/*"
                                               onchange="previewImg(this, 'coverPreview_${p.id}', 'coverName_${p.id}')" hidden>
                                    </label>
                                    <small class="muted" id="coverName_${p.id}"></small>
                                </div>
                            </div>
                        </div>

                        <label class="field"><span>Организация</span>
                            <select name="organizationId">
                                <c:forEach var="o" items="${organizations}">
                                    <option value="${o.id}" <c:if test="${o.id == p.organizationId}">selected</c:if>>
                                        <c:out value="${o.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </label>
                        <label class="field"><span>Категория</span><input name="category" value="${p.category}"></label>
                        <label class="field span-2"><span>Заголовок</span><input name="title" value="${p.title}"></label>
                        <label class="field span-2"><span>Краткое описание</span><input name="shortDesc" value="${p.shortDesc}"></label>
                        <label class="field span-2"><span>Полное описание</span><textarea name="fullDesc" rows="3"><c:out value="${p.fullDesc}"/></textarea></label>
                        <label class="field"><span>Цель (₽)</span><input name="goalAmount" type="number" value="${p.goalAmount}"></label>
                        <label class="field"><span>Дедлайн</span><input name="deadline" type="date" value="${p.deadline}"></label>
                        <label class="field"><span>Город</span><input name="locationName" value="${p.locationName}"></label>
                        <label class="field"><span>Статус</span>
                            <select name="status">
                                <option value="ACTIVE"   <c:if test="${p.status == 'ACTIVE'}">selected</c:if>>ACTIVE</option>
                                <option value="PAUSED"   <c:if test="${p.status == 'PAUSED'}">selected</c:if>>PAUSED</option>
                                <option value="FINISHED" <c:if test="${p.status == 'FINISHED'}">selected</c:if>>FINISHED</option>
                            </select>
                        </label>
                        <label class="field"><span>Широта</span><input name="latitude" type="number" step="0.0000001" value="${p.latitude}"></label>
                        <label class="field"><span>Долгота</span><input name="longitude" type="number" step="0.0000001" value="${p.longitude}"></label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>
                    <form method="post" enctype="multipart/form-data" onsubmit="return confirm('Удалить проект и все его пожертвования?')" style="margin-top:8px">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${p.id}">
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
