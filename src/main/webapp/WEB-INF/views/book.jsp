<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, clinic.Html" %>
<jsp:include page="header.jsp"/>
<%
  List<Map<String, String>> doctors = (List<Map<String, String>>) request.getAttribute("doctors");
  Map<String, String> edit = (Map<String, String>) request.getAttribute("edit");
%>
<div class="card narrow">
  <h1><%= edit == null ? "Book an appointment" : "Reschedule" %></h1>
  <% if (request.getAttribute("error") != null) { %><div class="alert error"><%= Html.esc(request.getAttribute("error")) %></div><% } %>
  <form method="post" action="${pageContext.request.contextPath}/appointments">
    <input type="hidden" name="action" value="<%= edit == null ? "add" : "update" %>">
    <input type="hidden" name="id" value="<%= edit == null ? "" : edit.get("id") %>">
    <label>Doctor
      <select name="doctor" required>
        <% for (Map<String, String> d : doctors) { %>
          <option value="<%= d.get("id") %>" <%= edit != null && d.get("id").equals(edit.get("doctorId")) ? "selected" : "" %>><%= Html.esc(d.get("name") + " (" + d.get("specialty") + ")") %></option>
        <% } %>
      </select>
    </label>
    <label>Date <input type="date" name="date" required min="<%= java.time.LocalDate.now() %>" value="<%= edit == null ? "" : edit.get("date") %>"></label>
    <label>Time <input type="time" name="time" required min="08:00" max="16:30" step="1800" value="<%= edit == null ? "" : edit.get("time") %>"></label>
    <label>Reason <input name="reason" required maxlength="255" value="<%= edit == null ? "" : Html.esc(edit.get("reason")) %>"></label>
    <button><%= edit == null ? "Book" : "Save changes" %></button>
  </form>
</div>
<jsp:include page="footer.jsp"/>
