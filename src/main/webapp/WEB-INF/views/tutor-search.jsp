<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Find a tutor · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>Find a tutor</h1>

    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <div class="card">
        <form method="get" action="${pageContext.request.contextPath}/student/search" class="inline-form">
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
    </div>

    <c:if test="${results != null}">
        <h2>Results</h2>
        <c:choose>
            <c:when test="${empty results}">
                <div class="card empty">No tutors found.</div>
            </c:when>
            <c:otherwise>
                <table class="table">
                    <tr>
                        <th>Name</th>
                        <th>Rate per hour</th>
                        <th>Bio</th>
                        <th></th>
                    </tr>
                    <c:forEach var="t" items="${results}">
                        <tr>
                            <td><strong><c:out value="${t.user.fullName}"/></strong></td>
                            <td><c:out value="${t.hourlyRate}"/></td>
                            <td class="muted"><c:out value="${t.bio}"/></td>
                            <td><a class="btn small" href="${pageContext.request.contextPath}/student/request?tutorId=${t.id}">Request</a></td>
                        </tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
    </c:if>
</main>
</body>
</html>
