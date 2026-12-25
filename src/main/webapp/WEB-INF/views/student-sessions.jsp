<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My sessions · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <div class="page-head">
        <h1>My sessions</h1>
        <a class="btn" href="${pageContext.request.contextPath}/student/search">Find a tutor</a>
    </div>

    <c:if test="${param.requested == '1'}">
        <p class="alert success">Request sent.</p>
    </c:if>
    <c:if test="${param.done == '1'}">
        <p class="alert success">Done.</p>
    </c:if>
    <c:if test="${not empty param.reviewed}">
        <p class="alert success">Review saved.</p>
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
                        <td><span class="badge badge-${s.status}"><c:out value="${s.status}"/></span></td>
                        <td>
                            <c:if test="${s.status == 'REQUESTED' or s.status == 'ACCEPTED'}">
                                <form method="post" action="${pageContext.request.contextPath}/sessions/action">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="action" value="cancel">
                                    <button type="submit" class="danger small">Cancel</button>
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
                                        <span class="muted">Reviewed</span>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn small" href="${pageContext.request.contextPath}/student/review?sessionId=${s.id}">Leave a review</a>
                                    </c:otherwise>
                                </c:choose>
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
