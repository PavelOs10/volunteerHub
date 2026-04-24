<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Новости"/>
<jsp:include page="../common/header.jsp"/>

<section class="container admin">
    <div class="admin-head reveal">
        <h1>⚙️ Админ-панель</h1>
        <nav class="admin-nav">
            <a href="${pageContext.request.contextPath}/admin">Обзор</a>
            <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
            <a href="${pageContext.request.contextPath}/admin/organizations">Организации</a>
            <a href="${pageContext.request.contextPath}/admin/projects">Проекты</a>
            <a href="${pageContext.request.contextPath}/admin/events">События</a>
            <a href="${pageContext.request.contextPath}/admin/news" class="active">Новости</a>
            <a href="${pageContext.request.contextPath}/admin/forum">Форум</a>
            <a href="${pageContext.request.contextPath}/admin/reviews">Отзывы</a>
        </nav>
    </div>

    <div class="card reveal">
        <details>
            <summary class="acc-head"><span>➕ Добавить новость</span><span class="acc-chev">▾</span></summary>
            <div class="acc-body">
                <form method="post" class="form form-grid" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="create">

                    <div class="field span-2 avatar-upload">
                        <span>Обложка</span>
                        <div class="avatar-upload-row">
                            <div class="avatar-preview cover" id="newNewsPreview">📰</div>
                            <div class="avatar-upload-ctrl">
                                <label class="btn btn-ghost">
                                    📁 Загрузить обложку
                                    <input type="file" name="imageFile" accept="image/*"
                                           onchange="previewImg(this, 'newNewsPreview', 'newNewsName')" hidden>
                                </label>
                                <small class="muted">JPG, PNG, GIF, WebP · до 5 МБ</small>
                                <small class="muted" id="newNewsName"></small>
                            </div>
                        </div>
                    </div>

                    <label class="field span-2"><span>Заголовок *</span><input name="title" required maxlength="200"></label>
                    <label class="field span-2"><span>Текст новости *</span><textarea name="content" rows="8" required placeholder="Переносы строк сохраняются..."></textarea></label>
                    <button class="btn btn-primary span-2">Опубликовать</button>
                </form>
            </div>
        </details>
    </div>

    <h2 class="mt">Все новости</h2>
    <div class="cards-grid">
        <c:forEach var="n" items="${news}">
            <div class="card reveal">
                <details>
                    <summary style="display:flex;gap:10px;align-items:center;cursor:pointer">
                        <c:if test="${not empty n.imageUrl}">
                            <div class="avatar-preview cover-thumb">
                                <c:choose>
                                    <c:when test="${fn:startsWith(n.imageUrl, '/')}"><img src="${pageContext.request.contextPath}${n.imageUrl}" alt=""></c:when>
                                    <c:otherwise><img src="${n.imageUrl}" alt=""></c:otherwise>
                                </c:choose>
                            </div>
                        </c:if>
                        <div>
                            <strong><c:out value="${n.title}"/></strong>
                            <small><br/>✍️ <c:out value="${n.authorName}"/> · 👁 ${n.views} · ❤️ ${n.likesCount}</small>
                        </div>
                    </summary>
                    <form method="post" class="form form-grid" enctype="multipart/form-data" style="margin-top:12px">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${n.id}">

                        <div class="field span-2 avatar-upload">
                            <span>Обложка</span>
                            <div class="avatar-upload-row">
                                <div class="avatar-preview cover" id="newsPreview_${n.id}">
                                    <c:choose>
                                        <c:when test="${not empty n.imageUrl and fn:startsWith(n.imageUrl, '/')}">
                                            <img src="${pageContext.request.contextPath}${n.imageUrl}" alt="">
                                        </c:when>
                                        <c:when test="${not empty n.imageUrl}">
                                            <img src="${n.imageUrl}" alt="">
                                        </c:when>
                                        <c:otherwise>📰</c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="avatar-upload-ctrl">
                                    <label class="btn btn-ghost btn-sm">
                                        📁 Заменить обложку
                                        <input type="file" name="imageFile" accept="image/*"
                                               onchange="previewImg(this, 'newsPreview_${n.id}', 'newsName_${n.id}')" hidden>
                                    </label>
                                    <small class="muted" id="newsName_${n.id}"></small>
                                </div>
                            </div>
                        </div>

                        <label class="field span-2"><span>Заголовок</span><input name="title" value="${n.title}"></label>
                        <label class="field span-2"><span>Текст</span><textarea name="content" rows="8"><c:out value="${n.content}"/></textarea></label>
                        <div class="span-2 form-actions">
                            <button class="btn btn-primary btn-sm">Сохранить</button>
                        </div>
                    </form>
                    <form method="post" enctype="multipart/form-data" onsubmit="return confirm('Удалить новость?')" style="margin-top:8px">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${n.id}">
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
