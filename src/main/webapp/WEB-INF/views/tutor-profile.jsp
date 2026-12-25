<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My profile · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <div class="page-head">
        <h1>My tutor profile</h1>
        <c:if test="${hasProfile}">
            <c:choose>
                <c:when test="${approved}"><span class="badge badge-ok">Approved</span></c:when>
                <c:otherwise><span class="badge badge-wait">Waiting for admin approval</span></c:otherwise>
            </c:choose>
        </c:if>
    </div>

    <c:if test="${param.saved == '1'}">
        <p class="alert success">Profile saved.</p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <div class="card">
        <form method="post" action="${pageContext.request.contextPath}/tutor/profile">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <p>
                <label for="bio">Bio</label>
                <textarea id="bio" name="bio" rows="5" maxlength="1000"><c:out value="${bio}"/></textarea>
            </p>
            <p>
                <label for="hourlyRate">Hourly rate</label>
                <input type="number" id="hourlyRate" name="hourlyRate" step="0.01" min="1" max="1000" required
                       value="<c:out value='${hourlyRate}'/>">
            </p>
            <label>Subjects I teach</label>
            <div class="checks">
                <c:forEach var="subject" items="${subjects}">
                    <label>
                        <input type="checkbox" name="subjectIds" value="${subject.id}"<c:if test="${selectedIds.contains(subject.id)}"> checked</c:if>>
                        <c:out value="${subject.name}"/>
                    </label>
                </c:forEach>
            </div>
            <button type="submit">Save profile</button>
        </form>
    </div>
</main>
</body>
</html>
