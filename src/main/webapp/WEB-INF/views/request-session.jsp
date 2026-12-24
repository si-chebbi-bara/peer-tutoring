<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Request a session</title>
</head>
<body>
<h1>Request a session</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<c:if test="${tutor != null}">
    <p>Tutor: <c:out value="${tutor.user.fullName}"/> (<c:out value="${tutor.hourlyRate}"/> per hour)</p>

    <h2>Available every week</h2>
    <ul>
        <c:forEach var="a" items="${slots}">
            <li><c:out value="${a.dayOfWeek}"/> <c:out value="${a.startTime}"/>–<c:out value="${a.endTime}"/></li>
        </c:forEach>
    </ul>

    <form method="post" action="${pageContext.request.contextPath}/student/request">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="tutorId" value="${tutor.id}">

        <p>
            <label for="subjectId">Subject</label><br>
            <select id="subjectId" name="subjectId" required>
                <c:forEach var="s" items="${tutor.subjects}">
                    <option value="${s.id}"><c:out value="${s.name}"/></option>
                </c:forEach>
            </select>
        </p>
        <p>
            <label for="date">Date</label><br>
            <input type="date" id="date" name="date" required>
        </p>
        <p>
            <label for="start">From</label><br>
            <input type="time" id="start" name="start" required>
        </p>
        <p>
            <label for="end">To</label><br>
            <input type="time" id="end" name="end" required>
        </p>

        <p>
            <button type="submit">Send request</button>
        </p>
    </form>
</c:if>

<p><a href="${pageContext.request.contextPath}/student/search">Back to search</a></p>
</body>
</html>
