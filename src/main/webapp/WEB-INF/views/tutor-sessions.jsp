<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sessions · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>Sessions with my students</h1>

    <c:if test="${param.done == '1'}">
        <p class="alert success">Done.</p>
    </c:if>
    <c:if test="${not empty param.error}">
        <p class="alert error"><c:out value="${param.error}"/></p>
    </c:if>

    <c:choose>
        <c:when test="${empty sessions}">
            <div class="card empty">No sessions yet.</div>
        </c:when>
        <c:otherwise>
            <table class="table">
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
                        <td><span class="badge badge-${s.status}"><c:out value="${s.status}"/></span></td>
                        <td>
                            <c:if test="${s.status == 'REQUESTED'}">
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="accept">
                                    <button type="submit" class="small">Accept</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="decline">
                                    <button type="submit" class="danger small">Decline</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="cancel">
                                    <button type="submit" class="secondary small">Cancel</button>
                                </form>
                            </c:if>
                            <c:if test="${s.status == 'ACCEPTED'}">
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="complete">
                                    <button type="submit" class="small">Mark completed</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="cancel">
                                    <button type="submit" class="secondary small">Cancel</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
