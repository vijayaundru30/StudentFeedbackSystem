<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--
  ============================================================
   EDIT HERE: your real courses and faculty names.
   Separate the names with commas (a name cannot contain a comma).
  ============================================================
--%>
<c:set var="courseList"  value="Java Programming,Data Structures,Database Management Systems,Operating Systems,Computer Networks,Web Technologies"/>
<c:set var="facultyList" value="Dr. Sharma,Prof. Reddy,Dr. Lakshmi,Prof. Rao"/>
<c:set var="active" value="form"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Feedback Form | Student Feedback System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header-public.jspf" %>
<main>
  <section class="card">
    <h2>Course Feedback Form</h2>
    <p class="lead">Rate your course and faculty from 1 (poor) to 5 (excellent). Fields marked <span style="color:#b3261e">*</span> are required.</p>

    <form id="feedbackForm" action="${pageContext.request.contextPath}/submitFeedback" method="post" novalidate>
      <div class="grid">
        <div class="field">
          <label for="studentName">Name <span class="req">*</span></label>
          <input type="text" id="studentName" name="studentName" maxlength="80" autocomplete="name">
          <div class="error" id="studentNameError"></div>
        </div>
        <div class="field">
          <label for="rollNo">Roll Number <span class="req">*</span></label>
          <input type="text" id="rollNo" name="rollNo" maxlength="20" autocomplete="off">
          <div class="error" id="rollNoError"></div>
        </div>
        <div class="field full">
          <label for="email">Email <span class="req">*</span></label>
          <input type="email" id="email" name="email" maxlength="100" autocomplete="email">
          <div class="error" id="emailError"></div>
        </div>

        <div class="field">
          <label for="course">Course <span class="req">*</span></label>
          <select id="course" name="course">
            <option value="">-- Select course --</option>
            <c:forTokens var="c" items="${courseList}" delims=","><option><c:out value="${c}"/></option></c:forTokens>
          </select>
          <div class="error" id="courseError"></div>
        </div>
        <div class="field">
          <label for="faculty">Faculty <span class="req">*</span></label>
          <select id="faculty" name="faculty">
            <option value="">-- Select faculty --</option>
            <c:forTokens var="f" items="${facultyList}" delims=","><option><c:out value="${f}"/></option></c:forTokens>
          </select>
          <div class="error" id="facultyError"></div>
        </div>

        <div class="full">
          <fieldset>
            <legend>Ratings</legend>
            <div class="grid">
              <div class="field">
                <label for="teaching">Teaching <span class="req">*</span></label>
                <select id="teaching" name="teaching">
                  <option value="">-- Rate --</option>
                  <option value="5">5 - Excellent</option><option value="4">4 - Good</option>
                  <option value="3">3 - Average</option><option value="2">2 - Poor</option><option value="1">1 - Very poor</option>
                </select>
                <div class="error" id="teachingError"></div>
              </div>
              <div class="field">
                <label for="content">Course Content <span class="req">*</span></label>
                <select id="content" name="content">
                  <option value="">-- Rate --</option>
                  <option value="5">5 - Excellent</option><option value="4">4 - Good</option>
                  <option value="3">3 - Average</option><option value="2">2 - Poor</option><option value="1">1 - Very poor</option>
                </select>
                <div class="error" id="contentError"></div>
              </div>
              <div class="field">
                <label for="interaction">Interaction <span class="req">*</span></label>
                <select id="interaction" name="interaction">
                  <option value="">-- Rate --</option>
                  <option value="5">5 - Excellent</option><option value="4">4 - Good</option>
                  <option value="3">3 - Average</option><option value="2">2 - Poor</option><option value="1">1 - Very poor</option>
                </select>
                <div class="error" id="interactionError"></div>
              </div>
              <div class="field">
                <label for="overall">Overall Experience <span class="req">*</span></label>
                <select id="overall" name="overall">
                  <option value="">-- Rate --</option>
                  <option value="5">5 - Excellent</option><option value="4">4 - Good</option>
                  <option value="3">3 - Average</option><option value="2">2 - Poor</option><option value="1">1 - Very poor</option>
                </select>
                <div class="error" id="overallError"></div>
              </div>
            </div>
          </fieldset>
        </div>

        <div class="field full">
          <label for="comments">Comments / Suggestions <span class="hint">(optional)</span></label>
          <textarea id="comments" name="comments" maxlength="1000"></textarea>
          <div class="hint" id="commentCount">0 / 1000</div>
          <div class="error" id="commentsError"></div>
        </div>
      </div>

      <div class="actions">
        <button type="submit" class="btn">Submit Feedback</button>
        <button type="reset" class="btn secondary">Clear</button>
      </div>
    </form>
  </section>
</main>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/validate.js"></script>
</body></html>
