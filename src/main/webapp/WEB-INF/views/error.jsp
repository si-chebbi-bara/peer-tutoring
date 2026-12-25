<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
    <div class="card empty">
        <div class="stat"><c:out value="${empty code ? 'Error' : code}"/></div>
        <c:choose>
            <c:when test="${code == 403}">
                <h1>Not allowed</h1>
                <p>You are not allowed to do this.</p>
            </c:when>
            <c:when test="${code == 404}">
                <h1>Page not found</h1>
                <p>The page you asked for does not exist.</p>
            </c:when>
            <c:when test="${code == 409}">
                <h1>Changed by someone else</h1>
                <p>Someone else changed this. Reload and try again.</p>
            </c:when>
            <c:otherwise>
                <h1>Something went wrong</h1>
                <p>Please try again.</p>
            </c:otherwise>
        </c:choose>
        <a class="btn" href="${pageContext.request.contextPath}/dashboard">Back to dashboard</a>
    </div>
</main>
</body>
</html>
