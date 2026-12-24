<%--
  Created by IntelliJ IDEA.
  User: bara
  Date: 12/20/26
  Time: 9:08 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Subjects</title>
</head>
<body>
<h2>Subjects</h2>
<c:if test="${not empty sessionScope.userId}">
    <p>Logged in as <c:out value="${sessionScope.fullName}"/> (<c:out value="${sessionScope.role}"/>)</p>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <button type="submit">Log out</button>
    </form>
</c:if>
<ul>
    <c:forEach var="subject" items="${subjects}">
        <li><c:out value="${subject.name}"/></li>
    </c:forEach>
</ul>
</body>
</html>
