<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>My sessions (tutor)</title>
</head>
<body>
<h1>Sessions with my students</h1>

<c:if test="${param.done == '1'}">
    <p style="color: green;">Done.</p>
</c:if>
<c:if test="${not empty param.error}">
    <p style="color: red;"><c:out value="${param.error}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty sessions}">
        <p>No sessions yet.</p>
    </c:when>
    <c:otherwise>
        <table border="1">
            <tr>
                <th>Date</th>
                <th>From</th>
                <th>To</th>
                <th>Student</th>
                <th>Subject</th>
                <th>Status</th>
                <th></th>
            </tr>
            <c:forEach var="s" items="${sessions}">
                <tr>
                    <td><c:out value="${s.sessionDate}"/></td>
                    <td><c:out value="${s.startTime}"/></td>
                    <td><c:out value="${s.endTime}"/></td>
                    <td><c:out value="${s.student.fullName}"/></td>
                    <td><c:out value="${s.subject.name}"/></td>
                    <td><c:out value="${s.status}"/></td>
                    <td>
                        <c:if test="${s.status == 'REQUESTED'}">
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="accept">
                                <button type="submit">Accept</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="decline">
                                <button type="submit">Decline</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="cancel">
                                <button type="submit">Cancel</button>
                            </form>
                        </c:if>
                        <c:if test="${s.status == 'ACCEPTED'}">
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="complete">
                                <button type="submit">Mark completed</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="cancel">
                                <button type="submit">Cancel</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/tutor/profile">Back to my profile</a></p>
</body>
</html>
