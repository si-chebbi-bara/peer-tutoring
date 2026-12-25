<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Subjects · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>Subjects</h1>
    <div class="card">
        <p class="muted">Subjects you can learn or teach on PeerTutor.</p>
        <ul class="pill-list">
            <c:forEach var="subject" items="${subjects}">
                <li><c:out value="${subject.name}"/></li>
            </c:forEach>
        </ul>
    </div>
</main>
</body>
</html>
