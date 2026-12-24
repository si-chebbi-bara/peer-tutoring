<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>My sessions</title>
</head>
<body>
<h1>My sessions</h1>

<c:if test="${param.requested == '1'}">
    <p style="color: green;">Request sent.</p>
</c:if>
<c:if test="${param.done == '1'}">
    <p style="color: green;">Done.</p>
</c:if>
<c:if test="${not empty param.reviewed}">
    <p style="color: green;">Review saved.</p>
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
                <th>Tutor</th>
                <th>Subject</th>
                <th>Status</th>
                <th></th>
            </tr>
            <c:forEach var="s" items="${sessions}">
                <tr>
                    <td><c:out value="${s.sessionDate}"/></td>
                    <td><c:out value="${s.startTime}"/></td>
                    <td><c:out value="${s.endTime}"/></td>
                    <td><c:out value="${s.tutor.user.fullName}"/></td>
                    <td><c:out value="${s.subject.name}"/></td>
                    <td><c:out value="${s.status}"/></td>
                    <td>
                        <c:if test="${s.status == 'REQUESTED' or s.status == 'ACCEPTED'}">
                            <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="action" value="cancel">
                                <button type="submit">Cancel</button>
                            </form>
                        </c:if>
                        <c:if test="${s.status == 'COMPLETED'}">
                            <c:set var="reviewed" value="false"/>
                            <c:forEach var="rid" items="${reviewedIds}">
                                <c:if test="${rid == s.id}">
                                    <c:set var="reviewed" value="true"/>
                                </c:if>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${reviewed}">
                                    Reviewed
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/student/review?sessionId=${s.id}">Leave a review</a>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/student/search">Find a tutor</a></p>
<p><a href="${pageContext.request.contextPath}/subjects">Back to subjects</a></p>
</body>
</html>
