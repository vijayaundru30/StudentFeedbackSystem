<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="active" value="form"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Result | Student Feedback System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header-public.jspf" %>
<main>
  <section class="card">
    <c:choose>
      <c:when test="${success}">
        <div class="notice ok"><c:out value="${message}"/></div>
        <div class="summary-box">
          <dl>
            <dt>Student</dt><dd><c:out value="${feedback.studentName}"/> (<c:out value="${feedback.rollNo}"/>)</dd>
            <dt>Course</dt><dd><c:out value="${feedback.course}"/></dd>
            <dt>Faculty</dt><dd><c:out value="${feedback.faculty}"/></dd>
            <dt>Your average rating</dt><dd><c:out value="${feedback.averageRating}"/> / 5</dd>
          </dl>
        </div>
        <div class="actions">
          <a class="btn" href="${pageContext.request.contextPath}/index.jsp">Submit another</a>
        </div>
      </c:when>
      <c:otherwise>
        <div class="notice bad">
          <c:out value="${message}"/>
          <c:if test="${not empty errors}">
            <ul class="errors">
              <c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach>
            </ul>
          </c:if>
        </div>
        <div class="actions">
          <a class="btn" href="javascript:history.back()">Go back and fix</a>
          <a class="btn secondary" href="${pageContext.request.contextPath}/index.jsp">New form</a>
        </div>
      </c:otherwise>
    </c:choose>
  </section>
</main>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body></html>
