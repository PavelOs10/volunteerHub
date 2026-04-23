<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Карта проектов"/>
<jsp:include page="../common/header.jsp"/>

<section class="container">
    <div class="page-head reveal">
        <h1>🗺️ Карта проектов и событий</h1>
        <p class="muted">Где нужна помощь — прямо сейчас</p>
        <div class="map-legend">
            <span class="legend-item"><span class="dot dot-green"></span> Проекты</span>
            <span class="legend-item"><span class="dot dot-orange"></span> События</span>
        </div>
    </div>

    <div class="card reveal">
        <div id="map" style="height: 600px; border-radius: 20px; overflow: hidden;"></div>
    </div>
</section>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"
        integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo="
        crossorigin=""></script>
<script>
    window.__MAP = {
        jsonUrl: '${pageContext.request.contextPath}/map?format=json'
    };
</script>

<jsp:include page="../common/footer.jsp"/>
