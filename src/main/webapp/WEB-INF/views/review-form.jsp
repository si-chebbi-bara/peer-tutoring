<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Leave a review · PeerTutor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <h1>Leave a review</h1>

    <c:if test="${not empty error}">
        <p class="alert error"><c:out value="${error}"/></p>
    </c:if>

    <c:if test="${not empty session}">
        <div class="card">
            <p class="muted">
                <c:out value="${session.sessionDate}"/>,
                <c:out value="${session.startTime}"/>–<c:out value="${session.endTime}"/>
                · <c:out value="${session.subject.name}"/>
            </p>
            <h2 style="margin-top:0">Tutor: <c:out value="${session.tutor.user.fullName}"/></h2>

            <form method="post" action="${pageContext.request.contextPath}/student/review">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="sessionId" value="<c:out value='${session.id}'/>">
                <p>
                    <label for="rating">Rating</label>
                    <select id="rating" name="rating" required>
                        <c:forEach var="r" begin="1" end="5">
                            <option value="<c:out value='${6 - r}'/>"><c:out value="${6 - r}"/> / 5</option>
                        </c:forEach>
                    </select>
                </p>
                <p>
                    <label for="comment">Comment</label>
                    <textarea id="comment" name="comment" rows="5" maxlength="1000"></textarea>
                </p>
                <button type="submit">Submit review</button>
            </form>
        </div>
    </c:if>

    <p><a href="${pageContext.request.contextPath}/student/sessions">← Back to my sessions</a></p>
</main>
</body>
</html>
