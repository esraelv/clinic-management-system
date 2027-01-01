<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, clinic.Html" %>
<jsp:include page="header.jsp"/>
<%
  List<Map<String, String>> list = (List<Map<String, String>>) request.getAttribute("appointments");
  int pending = 0, approved = 0;
  for (Map<String, String> a : list) {
    if (a.get("status").equals("PENDING")) pending++;
    if (a.get("status").equals("APPROVED")) approved++;
  }
%>
<h1>Welcome, <%= Html.esc(session.getAttribute("name")) %></h1>
<p class="muted">Here is a summary of your appointments.</p>
<div class="grid">
  <div class="card"><div class="number"><%= list.size() %></div>Total <span class="corner">&#128203;</span></div>
  <div class="card"><div class="number"><%= pending %></div>Waiting for approval <span class="corner">&#9203;</span></div>
  <div class="card"><div class="number"><%= approved %></div>Approved <span class="corner">&#9989;</span></div>
</div>
<a class="btn" href="${pageContext.request.contextPath}/book">Book an appointment</a>
<jsp:include page="footer.jsp"/>
