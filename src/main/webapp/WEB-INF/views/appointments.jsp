<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, clinic.Html" %>
<jsp:include page="header.jsp"/>
<%
  List<Map<String, String>> list = (List<Map<String, String>>) request.getAttribute("appointments");
  String ctx = request.getContextPath();
%>
<h1>My appointments</h1>
<% if ("saved".equals(request.getParameter("msg"))) { %><div class="alert ok">Appointment saved.</div><% } %>
<% if ("cancelled".equals(request.getParameter("msg"))) { %><div class="alert ok">Appointment cancelled.</div><% } %>
<div class="card table-box">
<% if (list.isEmpty()) { %><p>You have no appointments yet. <a href="<%= ctx %>/book">Book one</a></p><% } else { %>
  <table class="stack">
    <tr><th>Date</th><th>Time</th><th>Doctor</th><th>Reason</th><th>Status</th><th>Actions</th></tr>
    <% for (Map<String, String> a : list) { %>
    <tr>
      <td data-label="Date"><%= a.get("date") %></td><td data-label="Time"><%= a.get("time") %></td>
      <td data-label="Doctor"><%= Html.esc(a.get("doctor")) %></td><td data-label="Reason"><%= Html.esc(a.get("reason")) %></td>
      <td data-label="Status"><span class="badge <%= a.get("status") %>"><%= a.get("status") %></span></td>
      <td>
        <a class="btn" href="<%= ctx %>/book?edit=<%= a.get("id") %>">Reschedule</a>
        <form method="post" action="<%= ctx %>/appointments" onsubmit="return confirm('Cancel this appointment?')">
          <input type="hidden" name="action" value="cancel"><input type="hidden" name="id" value="<%= a.get("id") %>">
          <button class="danger">Cancel</button>
        </form>
      </td>
    </tr>
    <% } %>
  </table>
<% } %>
</div>
<jsp:include page="footer.jsp"/>
