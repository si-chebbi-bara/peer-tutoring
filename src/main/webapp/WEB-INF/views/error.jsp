<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Error</title>
</head>
<body>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>

<h1>Error<c:if test="${not empty code}"> <c:out value="${code}"/></c:if></h1>

<c:choose>
    <c:when test="${code == 403}">
        <p>You are not allowed to do this.</p>
    </c:when>
    <c:when test="${code == 404}">
        <p>Page not found.</p>
    </c:when>
    <c:when test="${code == 409}">
        <p>Someone else changed this. Reload and try again.</p>
    </c:when>
    <c:otherwise>
        <p>Something went wrong.</p>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/dashboard">Back to dashboard</a></p>
</body>
</html>
