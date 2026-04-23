<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="m" required="true" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${m == 1}">янв</c:when>
    <c:when test="${m == 2}">фев</c:when>
    <c:when test="${m == 3}">мар</c:when>
    <c:when test="${m == 4}">апр</c:when>
    <c:when test="${m == 5}">май</c:when>
    <c:when test="${m == 6}">июн</c:when>
    <c:when test="${m == 7}">июл</c:when>
    <c:when test="${m == 8}">авг</c:when>
    <c:when test="${m == 9}">сен</c:when>
    <c:when test="${m == 10}">окт</c:when>
    <c:when test="${m == 11}">ноя</c:when>
    <c:otherwise>дек</c:otherwise>
</c:choose>
