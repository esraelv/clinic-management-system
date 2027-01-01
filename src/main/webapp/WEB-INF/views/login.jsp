<%@ page contentType="text/html;charset=UTF-8" import="clinic.Html" %>
<jsp:include page="header.jsp"/>
<div class="card narrow">
  <h1>Log in</h1>
  <% if ("1".equals(request.getParameter("registered"))) { %><div class="alert ok">Account created. Please log in.</div><% } %>
  <% if (request.getAttribute("error") != null) { %><div class="alert error">${error}</div><% } %>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <label>Email <input type="email" name="email" required value="<%= Html.esc(request.getAttribute("email")) %>"></label>
    <label>Password <input type="password" name="password" required></label>
    <label class="check"><input type="checkbox" name="remember">Remember my email</label>
    <button>Log in</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</div>
<jsp:include page="footer.jsp"/>
