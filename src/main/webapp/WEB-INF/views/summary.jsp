<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="active" value="summary"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Summary | Student Feedback System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header-admin.jspf" %>
<main>
  <section class="card">
    <h2>Average Rating by Course</h2>
    <p class="lead">Average of teaching, content, interaction and overall ratings.</p>

    <c:if test="${not empty error}"><div class="notice bad"><c:out value="${error}"/></div></c:if>

    <c:if test="${empty error}">
      <c:choose>
        <c:when test="${empty summaries}">
          <p>No feedback has been submitted yet.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="data">
              <thead>
                <tr><th>Course</th><th>Faculty</th><th class="num">Responses</th><th class="num">Average (out of 5)</th></tr>
              </thead>
              <tbody>
                <c:forEach var="s" items="${summaries}">
                  <tr>
                    <td><c:out value="${s.course}"/></td>
                    <td><c:out value="${s.faculty}"/></td>
                    <td class="num"><c:out value="${s.responses}"/></td>
                    <td class="num"><span class="badge ${s.averageRating >= 4 ? 'high' : (s.averageRating < 3 ? 'low' : '')}"><c:out value="${s.averageRating}"/></span></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </c:if>
  </section>
</main>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body></html>
