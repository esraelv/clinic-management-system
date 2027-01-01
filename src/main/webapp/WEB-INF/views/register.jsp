<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="header.jsp"/>
<div class="card narrow">
  <h1>Create account</h1>
  <% if (request.getAttribute("error") != null) { %><div class="alert error">${error}</div><% } %>
  <form method="post" action="${pageContext.request.contextPath}/register">
    <label>Name <input name="name" required maxlength="100"></label>
    <label>Email <input type="email" name="email" required maxlength="120"></label>
    <label>Password <input type="password" name="password" required minlength="8"></label>
    <button>Create account</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/login">I already have an account</a></p>
</div>
<jsp:include page="footer.jsp"/>
