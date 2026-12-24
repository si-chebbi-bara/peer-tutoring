<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>My tutor profile</title>
</head>
<body>
<h1>My tutor profile</h1>

<c:if test="${param.saved == '1'}">
    <p style="color: green;">Profile saved.</p>
</c:if>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<c:if test="${hasProfile}">
    <p>Status:
        <c:choose>
            <c:when test="${approved}">Approved</c:when>
            <c:otherwise>Waiting for admin approval</c:otherwise>
        </c:choose>
    </p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/tutor/profile">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

    <p>
        <label for="bio">Bio</label><br>
        <textarea id="bio" name="bio" rows="5" cols="50" maxlength="1000"><c:out value="${bio}"/></textarea>
    </p>
    <p>
        <label for="hourlyRate">Hourly rate</label><br>
        <input type="number" id="hourlyRate" name="hourlyRate" step="0.01" min="1" max="1000" required
               value="<c:out value='${hourlyRate}'/>">
    </p>

    <p>Subjects I teach:</p>
    <c:forEach var="subject" items="${subjects}">
        <label>
            <input type="checkbox" name="subjectIds" value="${subject.id}"<c:if test="${selectedIds.contains(subject.id)}"> checked</c:if>>
            <c:out value="${subject.name}"/>
        </label><br>
    </c:forEach>

    <p>
        <button type="submit">Save profile</button>
    </p>
</form>

<p><a href="${pageContext.request.contextPath}/subjects">Back to subjects</a></p>
</body>
</html>
