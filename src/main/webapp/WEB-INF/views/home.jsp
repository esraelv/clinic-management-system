<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="header.jsp"/>
<div class="hero">
  <h1>See a doctor without the long queue</h1>
  <p>Book, reschedule and track your clinic appointments online.</p>
  <a class="btn light" href="${pageContext.request.contextPath}/book">Book an appointment</a>
  <span class="art" aria-hidden="true">&#129658;</span>
</div>
<div class="grid">
  <div class="card"><div class="icon">&#128221;</div><h2>1. Register</h2><p>Create your patient account in a minute.</p></div>
  <div class="card"><div class="icon">&#128197;</div><h2>2. Book</h2><p>Pick a doctor, date and time that suit you.</p></div>
  <div class="card"><div class="icon">&#129309;</div><h2>3. Visit</h2><p>Check your approval status and arrive on time.</p></div>
</div>
<jsp:include page="footer.jsp"/>
