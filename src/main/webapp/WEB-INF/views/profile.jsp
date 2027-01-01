<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, clinic.Html" %>
<jsp:include page="header.jsp"/>
<div class="card narrow">
  <h1>My profile</h1>
  <% if ("saved".equals(request.getParameter("msg"))) { %><div class="alert ok">Profile updated.</div><% } %>
  <% if (request.getAttribute("error") != null) { %><div class="alert error">${error}</div><% } %>
  <form method="post" action="${pageContext.request.contextPath}/profile">
    <label>Name <input name="name" required maxlength="100" value="<%= Html.esc(session.getAttribute("name")) %>"></label>
    <label>New password (leave empty to keep the old one) <input type="password" name="password" minlength="8"></label>
    <button>Save</button>
  </form>
</div>
<jsp:include page="footer.jsp"/>
