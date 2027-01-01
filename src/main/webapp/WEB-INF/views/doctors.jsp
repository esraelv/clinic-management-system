<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, clinic.Html" %>
<jsp:include page="header.jsp"/>
<h1>Our doctors</h1>
<div class="grid">
<% for (Map<String, String> d : (List<Map<String, String>>) request.getAttribute("doctors")) { %>
  <div class="card center"><div class="icon">&#129489;&#8205;&#9877;&#65039;</div><h2><%= Html.esc(d.get("name")) %></h2><p class="muted"><%= Html.esc(d.get("specialty")) %></p><a class="btn" href="${pageContext.request.contextPath}/book">Book</a></div>
<% } %>
</div>
<jsp:include page="footer.jsp"/>
