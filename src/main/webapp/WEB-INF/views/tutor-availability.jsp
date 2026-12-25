<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Availability · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>My weekly availability</h1>

    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <div class="card">
        <h2 style="margin-top:0">Add a slot</h2>
        <form method="post" action="${pageContext.request.contextPath}/tutor/availability" class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="add">
            <p>
                <label for="day">Day</label>
                <select id="day" name="day">
                    <c:forEach var="d" items="${days}">
                        <option value="${d}"><c:out value="${d}"/></option>
                    </c:forEach>
                </select>
            </p>
            <p>
                <label for="start">From</label>
                <input type="time" id="start" name="start" required>
            </p>
            <p>
                <label for="end">To</label>
                <input type="time" id="end" name="end" required>
            </p>
            <button type="submit">Add slot</button>
        </form>
    </div>

    <c:choose>
        <c:when test="${empty slots}">
            <div class="card empty">No slots yet.</div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <tr>
                    <th>Day</th>
                    <th>From</th>
                    <th>To</th>
                    <th></th>
                </tr>
                <c:forEach var="slot" items="${slots}">
                    <tr>
                        <td><strong><c:out value="${slot.dayOfWeek}"/></strong></td>
                        <td><c:out value="${slot.startTime}"/></td>
                        <td><c:out value="${slot.endTime}"/></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/tutor/availability">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${slot.id}">
                                <button type="submit" class="danger small">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
