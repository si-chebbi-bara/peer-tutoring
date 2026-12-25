<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register</title>
</head>
<body>
<h1>Create an account</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/register">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <p>
        <label for="fullName">Full name</label><br>
        <input type="text" id="fullName" name="fullName" required
               value="<c:out value='${fullName}'/>">
        <c:if test="${not empty fieldErrors.fullName}">
            <br><span style="color: red;"><c:out value="${fieldErrors.fullName}"/></span>
        </c:if>
    </p>
    <p>
        <label for="email">Email</label><br>
        <input type="email" id="email" name="email" required
               value="<c:out value='${email}'/>">
        <c:if test="${not empty fieldErrors.email}">
            <br><span style="color: red;"><c:out value="${fieldErrors.email}"/></span>
        </c:if>
    </p>
    <p>
        <label for="password">Password</label><br>
        <input type="password" id="password" name="password" required minlength="8">
        <c:if test="${not empty fieldErrors.password}">
            <br><span style="color: red;"><c:out value="${fieldErrors.password}"/></span>
        </c:if>
    </p>
    <p>
        <label for="role">Role</label><br>
        <select id="role" name="role">
            <option value="STUDENT">Student</option>
            <option value="TUTOR">Tutor</option>
        </select>
        <c:if test="${not empty fieldErrors.role}">
            <br><span style="color: red;"><c:out value="${fieldErrors.role}"/></span>
        </c:if>
    </p>
    <p>
        <button type="submit">Register</button>
    </p>
</form>

<p>Already have an account? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
</body>
</html>
