<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>My availability</title>
</head>
<body>
<h1>My weekly availability</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty slots}">
        <p>No slots yet.</p>
    </c:when>
    <c:otherwise>
        <table border="1">
            <tr>
                <th>Day</th>
                <th>From</th>
                <th>To</th>
                <th></th>
            </tr>
            <c:forEach var="slot" items="${slots}">
                <tr>
                    <td><c:out value="${slot.dayOfWeek}"/></td>
                    <td><c:out value="${slot.startTime}"/></td>
                    <td><c:out value="${slot.endTime}"/></td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/tutor/availability">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${slot.id}">
                            <button type="submit">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<h2>Add a slot</h2>

<form method="post" action="${pageContext.request.contextPath}/tutor/availability">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="action" value="add">

    <p>
        <label for="day">Day</label><br>
        <select id="day" name="day">
            <c:forEach var="d" items="${days}">
                <option value="${d}"><c:out value="${d}"/></option>
            </c:forEach>
        </select>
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
        <button type="submit">Add slot</button>
    </p>
</form>

<p><a href="${pageContext.request.contextPath}/tutor/profile">Back to my profile</a></p>
</body>
</html>
