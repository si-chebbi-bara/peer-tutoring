<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Request a session · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>Request a session</h1>

    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <c:if test="${tutor != null}">
        <div class="card">
            <h2 style="margin-top:0"><c:out value="${tutor.user.fullName}"/></h2>
            <p class="muted"><c:out value="${tutor.hourlyRate}"/> per hour</p>
            <p><strong>Available every week</strong></p>
            <ul class="pill-list">
                <c:forEach var="a" items="${slots}">
                    <li><c:out value="${a.dayOfWeek}"/> <c:out value="${a.startTime}"/>–<c:out value="${a.endTime}"/></li>
                </c:forEach>
            </ul>
        </div>

        <div class="card">
            <form method="post" action="${pageContext.request.contextPath}/student/request">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="tutorId" value="${tutor.id}">
                <p>
                    <label for="subjectId">Subject</label>
                    <select id="subjectId" name="subjectId" required>
                        <c:forEach var="s" items="${tutor.subjects}">
                            <option value="${s.id}"><c:out value="${s.name}"/></option>
                        </c:forEach>
                    </select>
                </p>
                <div class="row">
                    <p>
                        <label for="date">Date</label>
                        <input type="date" id="date" name="date" required>
                    </p>
                    <p>
                        <label for="start">From</label>
                        <input type="time" id="start" name="start" required>
                    </p>
                    <p>
                        <label for="end">To</label>
                        <input type="time" id="end" name="end" required>
                    </p>
                </div>
                <button type="submit">Send request</button>
            </form>
        </div>
    </c:if>

    <p><a href="${pageContext.request.contextPath}/student/search">← Back to search</a></p>
</main>
</body>
</html>
