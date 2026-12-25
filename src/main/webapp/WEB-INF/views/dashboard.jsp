<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Dashboard</title>
</head>
<body>
<h1>Dashboard</h1>

<p>Welcome, <c:out value="${sessionScope.fullName}"/> (<c:out value="${sessionScope.role}"/>)</p>

<c:choose>
    <c:when test="${sessionScope.role == 'STUDENT'}">
        <ul>
            <li><a href="${pageContext.request.contextPath}/student/search">Find a tutor</a></li>
            <li><a href="${pageContext.request.contextPath}/student/sessions">My sessions</a></li>
        </ul>
    </c:when>
    <c:when test="${sessionScope.role == 'TUTOR'}">
        <ul>
            <li><a href="${pageContext.request.contextPath}/tutor/profile">My profile</a></li>
            <li><a href="${pageContext.request.contextPath}/tutor/availability">Availability</a></li>
            <li><a href="${pageContext.request.contextPath}/tutor/sessions">My sessions</a></li>
        </ul>
        <c:choose>
            <c:when test="${ratingCount > 0}">
                <p>Your rating: <c:out value="${ratingAverage}"/> / 5 (<c:out value="${ratingCount}"/> reviews)</p>
            </c:when>
            <c:otherwise>
                <p>Your rating: no reviews yet</p>
            </c:otherwise>
        </c:choose>
    </c:when>
    <c:when test="${sessionScope.role == 'ADMIN'}">
        <p>Tutors waiting: <c:out value="${pendingCount}"/></p>
        <p><a href="${pageContext.request.contextPath}/admin/tutors">Approve tutors</a></p>
    </c:when>
</c:choose>

<c:if test="${sessionScope.role == 'STUDENT' or sessionScope.role == 'TUTOR'}">
    <h2>Upcoming sessions</h2>

    <c:set var="hasUpcoming" value="false"/>
    <c:forEach var="s" items="${sessions}">
        <c:if test="${(s.status == 'REQUESTED' or s.status == 'ACCEPTED') and s.sessionDate >= today}">
            <c:set var="hasUpcoming" value="true"/>
        </c:if>
    </c:forEach>

    <c:choose>
        <c:when test="${not hasUpcoming}">
            <p>No upcoming sessions.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <tr>
                    <th>Date</th>
                    <th>From</th>
                    <th>To</th>
                    <th>${sessionScope.role == 'STUDENT' ? 'Tutor' : 'Student'}</th>
                    <th>Subject</th>
                    <th>Status</th>
                </tr>
                <c:forEach var="s" items="${sessions}">
                    <c:if test="${(s.status == 'REQUESTED' or s.status == 'ACCEPTED') and s.sessionDate >= today}">
                        <tr>
                            <td><c:out value="${s.sessionDate}"/></td>
                            <td><c:out value="${s.startTime}"/></td>
                            <td><c:out value="${s.endTime}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${sessionScope.role == 'STUDENT'}">
                                        <c:out value="${s.tutor.user.fullName}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${s.student.fullName}"/>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${s.subject.name}"/></td>
                            <td><c:out value="${s.status}"/></td>
                        </tr>
                    </c:if>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/logout">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <button type="submit">Log out</button>
</form>
</body>
</html>
