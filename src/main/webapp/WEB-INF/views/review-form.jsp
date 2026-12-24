<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Leave a review</title>
</head>
<body>
<h1>Leave a review</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><c:out value="${error}"/></p>
</c:if>

<c:if test="${not empty session}">
    <p>
        Session: <c:out value="${session.sessionDate}"/>,
        <c:out value="${session.startTime}"/>–<c:out value="${session.endTime}"/>
    </p>
    <p>Tutor: <c:out value="${session.tutor.user.fullName}"/></p>
    <p>Subject: <c:out value="${session.subject.name}"/></p>

    <form method="post" action="${pageContext.request.contextPath}/student/review">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="sessionId" value="<c:out value='${session.id}'/>">

        <p>
            <label for="rating">Rating</label><br>
            <select id="rating" name="rating" required>
                <c:forEach var="r" begin="1" end="5">
                    <option value="<c:out value='${r}'/>"><c:out value="${r}"/></option>
                </c:forEach>
            </select>
        </p>
        <p>
            <label for="comment">Comment</label><br>
            <textarea id="comment" name="comment" rows="5" cols="50" maxlength="1000"></textarea>
        </p>

        <p>
            <button type="submit">Submit review</button>
        </p>
    </form>
</c:if>

<p><a href="${pageContext.request.contextPath}/student/sessions">Back to my sessions</a></p>
</body>
</html>
