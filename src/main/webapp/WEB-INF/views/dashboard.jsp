<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <div class="page-head">
        <div>
            <h1>Hello, <c:out value="${sessionScope.fullName}"/></h1>
            <p class="muted">Here is what is happening today.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${sessionScope.role == 'STUDENT'}">
            <div class="tiles">
                <a class="tile" href="${pageContext.request.contextPath}/student/search">
                    <strong>Find a tutor</strong><span>Search by subject and day</span>
                </a>
                <a class="tile" href="${pageContext.request.contextPath}/student/sessions">
                    <strong>My sessions</strong><span>Requests, bookings and reviews</span>
                </a>
            </div>
        </c:when>
        <c:when test="${sessionScope.role == 'TUTOR'}">
            <div class="tiles">
                <div class="tile">
                    <span>Your rating</span>
                    <c:choose>
                        <c:when test="${ratingCount > 0}">
                            <div class="stat"><c:out value="${ratingAverage}"/> / 5</div>
                            <span><c:out value="${ratingCount}"/> reviews</span>
                        </c:when>
                        <c:otherwise>
                            <div class="stat">-</div>
                            <span>no reviews yet</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <a class="tile" href="${pageContext.request.contextPath}/tutor/profile">
                    <strong>My profile</strong><span>Bio, rate and subjects</span>
                </a>
                <a class="tile" href="${pageContext.request.contextPath}/tutor/availability">
                    <strong>Availability</strong><span>Your weekly slots</span>
                </a>
                <a class="tile" href="${pageContext.request.contextPath}/tutor/sessions">
                    <strong>Sessions</strong><span>Accept, decline, complete</span>
                </a>
            </div>
        </c:when>
        <c:when test="${sessionScope.role == 'ADMIN'}">
            <div class="tiles">
                <div class="tile">
                    <span>Tutors waiting</span>
                    <div class="stat"><c:out value="${pendingCount}"/></div>
                </div>
                <a class="tile" href="${pageContext.request.contextPath}/admin/tutors">
                    <strong>Approve tutors</strong><span>Review new tutor profiles</span>
                </a>
            </div>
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
                <div class="card empty">No upcoming sessions.</div>
            </c:when>
            <c:otherwise>
                <table class="table">
                    <tr>
                        <th>Date</th>
                        <th>Time</th>
                        <th><c:out value="${sessionScope.role == 'STUDENT' ? 'Tutor' : 'Student'}"/></th>
                        <th>Subject</th>
                        <th>Status</th>
                    </tr>
                    <c:forEach var="s" items="${sessions}">
                        <c:if test="${(s.status == 'REQUESTED' or s.status == 'ACCEPTED') and s.sessionDate >= today}">
                            <tr>
                                <td><c:out value="${s.sessionDate}"/></td>
                                <td><c:out value="${s.startTime}"/> – <c:out value="${s.endTime}"/></td>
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
                                <td><span class="badge badge-${s.status}"><c:out value="${s.status}"/></span></td>
                            </tr>
                        </c:if>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
    </c:if>
</main>
</body>
</html>
