<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <div class="card">
        <h1 class="auth-title">Create an account</h1>
        <p class="auth-sub">Students book sessions. Tutors offer them.</p>

        <c:if test="${not empty error}">
            <p class="alert error"><c:out value="${error}"/></p>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <p>
                <label for="fullName">Full name</label>
                <input type="text" id="fullName" name="fullName" required
                       value="<c:out value='${fullName}'/>">
                <c:if test="${not empty fieldErrors.fullName}"><span class="field-error"><c:out value="${fieldErrors.fullName}"/></span></c:if>
            </p>
            <p>
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${email}'/>">
                <c:if test="${not empty fieldErrors.email}"><span class="field-error"><c:out value="${fieldErrors.email}"/></span></c:if>
            </p>
            <p>
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required minlength="8">
                <c:if test="${not empty fieldErrors.password}"><span class="field-error"><c:out value="${fieldErrors.password}"/></span></c:if>
            </p>
            <p>
                <label for="role">I am a</label>
                <select id="role" name="role">
                    <option value="STUDENT">Student</option>
                    <option value="TUTOR">Tutor</option>
                </select>
                <c:if test="${not empty fieldErrors.role}"><span class="field-error"><c:out value="${fieldErrors.role}"/></span></c:if>
            </p>
            <button type="submit" class="btn-block">Create account</button>
        </form>
        <p class="auth-foot">Already have an account? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
    </div>
</main>
</body>
</html>
