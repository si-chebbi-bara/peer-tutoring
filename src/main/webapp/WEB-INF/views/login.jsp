<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Log in · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <div class="card">
        <h1 class="auth-title">Welcome back</h1>
        <p class="auth-sub">Log in to find a tutor or manage your sessions.</p>

        <c:if test="${param.registered == '1'}">
            <p class="alert success">Account created. Please log in.</p>
        </c:if>
        <c:if test="${not empty error}">
            <p class="alert error"><c:out value="${error}"/></p>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <p>
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required autofocus
                       value="<c:out value='${email}'/>">
            </p>
            <p>
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required>
            </p>
            <button type="submit" class="btn-block">Log in</button>
        </form>
        <p class="auth-foot">No account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
    </div>
</main>
</body>
</html>
