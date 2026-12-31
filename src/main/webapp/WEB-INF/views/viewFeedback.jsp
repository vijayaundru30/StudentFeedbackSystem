<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="active" value="view"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>All Feedback | Student Feedback System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header-admin.jspf" %>
<main>
  <section class="card">
    <h2>All Feedback</h2>

    <c:if test="${not empty error}"><div class="notice bad"><c:out value="${error}"/></div></c:if>

    <c:if test="${empty error}">
      <div class="toolbar">
        <span>Sort by:</span>
        <a href="?sort=date"   class="${sort == 'date'   ? 'active' : ''}">Newest</a>
        <a href="?sort=course" class="${sort == 'course' ? 'active' : ''}">Course</a>
        <a href="?sort=rating" class="${sort == 'rating' ? 'active' : ''}">Rating</a>
        <span class="spacer"><c:out value="${feedbackList.size()}"/> record(s)</span>
        <a class="export" href="${pageContext.request.contextPath}/exportCsv">Export CSV</a>
      </div>

      <c:choose>
        <c:when test="${empty feedbackList}">
          <p>No feedback has been submitted yet.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="data">
              <thead>
                <tr>
                  <th>#</th><th>Student</th><th>Course</th><th>Faculty</th>
                  <th class="num">Teach</th><th class="num">Content</th><th class="num">Interact</th><th class="num">Overall</th>
                  <th class="num">Avg</th><th>Comments</th><th>Submitted</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="f" items="${feedbackList}">
                  <tr>
                    <td><c:out value="${f.feedbackId}"/></td>
                    <td><c:out value="${f.studentName}"/><br><span class="hint"><c:out value="${f.rollNo}"/></span></td>
                    <td><c:out value="${f.course}"/></td>
                    <td><c:out value="${f.faculty}"/></td>
                    <td class="num"><c:out value="${f.teaching}"/></td>
                    <td class="num"><c:out value="${f.content}"/></td>
                    <td class="num"><c:out value="${f.interaction}"/></td>
                    <td class="num"><c:out value="${f.overall}"/></td>
                    <td class="num"><span class="badge ${f.averageRating >= 4 ? 'high' : (f.averageRating < 3 ? 'low' : '')}"><c:out value="${f.averageRating}"/></span></td>
                    <td><c:out value="${f.comments}"/></td>
                    <td><fmt:formatDate value="${f.submittedOn}" pattern="dd MMM yyyy, HH:mm"/></td>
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
