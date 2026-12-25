<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Approve tutors · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container">
    <h1>Tutors waiting for approval</h1>

    <c:if test="${param.approved == '1'}">
        <p class="alert success">Tutor approved.</p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <c:choose>
        <c:when test="${empty pending}">
            <div class="card empty">No tutors waiting.</div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Rate</th>
                    <th>Subjects</th>
                    <th>Bio</th>
                    <th></th>
                </tr>
                <c:forEach var="p" items="${pending}">
                    <tr>
                        <td><c:out value="${p.user.fullName}"/></td>
                        <td><c:out value="${p.user.email}"/></td>
                        <td><c:out value="${p.hourlyRate}"/></td>
                        <td>
                            <c:forEach var="s" items="${p.subjects}" varStatus="st">
                                <c:out value="${s.name}"/><c:if test="${not st.last}">, </c:if>
                            </c:forEach>
                        </td>
                        <td><c:out value="${p.bio}"/></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/tutors">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="id" value="${p.id}">
                                <button type="submit" class="small">Approve</button>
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
