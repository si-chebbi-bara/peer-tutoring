<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Log in</title>
</head>
<body>
<h1>Log in</h1>

<c:if test="${param.registered == '1'}">
    <p style="color: green;">Account created. Please log in.</p>
</c:if>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/login">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

    <p>
        <label for="email">Email</label><br>
        <input type="email" id="email" name="email" required
               value="<c:out value='${email}'/>">
    </p>
    <p>
        <label for="password">Password</label><br>
        <input type="password" id="password" name="password" required>
    </p>
    <p>
        <button type="submit">Log in</button>
    </p>
</form>

<p>No account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
</body>
</html>
