<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="active" value="login"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Admin Login | Student Feedback System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header-public.jspf" %>
<main>
  <section class="card login-card">
    <h2>Admin Login</h2>
    <p class="lead">Feedback can only be read by the administrator.</p>
    <c:if test="${not empty error}"><div class="notice bad"><c:out value="${error}"/></div></c:if>
    <form action="${pageContext.request.contextPath}/login" method="post">
      <div class="field">
        <label for="username">Username</label>
        <input type="text" id="username" name="username" maxlength="30" autocomplete="username" required autofocus>
      </div>
      <div class="field">
        <label for="password">Password</label>
        <input type="password" id="password" name="password" maxlength="100" autocomplete="current-password" required>
      </div>
      <div class="actions"><button type="submit" class="btn">Log in</button></div>
    </form>
  </section>
</main>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body></html>
