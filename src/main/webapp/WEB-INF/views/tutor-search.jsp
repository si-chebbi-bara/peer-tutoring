<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Find a tutor</title>
</head>
<body>
<h1>Find a tutor</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/student/search">
    <p>
        <label for="subjectId">Subject</label>
        <select id="subjectId" name="subjectId" required>
            <option value="">-- choose --</option>
            <c:forEach var="s" items="${subjects}">
                <option value="${s.id}"<c:if test="${selectedSubjectId == s.id.toString()}"> selected</c:if>><c:out value="${s.name}"/></option>
            </c:forEach>
        </select>
    </p>
    <p>
        <label for="day">Day</label>
        <select id="day" name="day">
            <option value="">Any day</option>
            <c:forEach var="d" items="${days}">
                <option value="${d}"<c:if test="${selectedDay == d.toString()}"> selected</c:if>><c:out value="${d}"/></option>
            </c:forEach>
        </select>
    </p>
    <button type="submit">Search</button>
</form>

<c:if test="${results != null}">
    <h2>Results</h2>
    <c:choose>
        <c:when test="${empty results}">
            <p>No tutors found.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <tr>
                    <th>Name</th>
                    <th>Rate per hour</th>
                    <th>Bio</th>
                    <th></th>
                </tr>
                <c:forEach var="t" items="${results}">
                    <tr>
                        <td><c:out value="${t.user.fullName}"/></td>
                        <td><c:out value="${t.hourlyRate}"/></td>
                        <td><c:out value="${t.bio}"/></td>
                        <td><a href="${pageContext.request.contextPath}/student/request?tutorId=${t.id}">Request</a></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</c:if>

<p><a href="${pageContext.request.contextPath}/subjects">Back to subjects</a></p>
</body>
</html>
