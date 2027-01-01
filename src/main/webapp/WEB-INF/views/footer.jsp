<%@ page contentType="text/html;charset=UTF-8" %>
<% String ctx = request.getContextPath(); %>
</main>
<footer>
  <div class="foot">
    <div>
      <h3><span class="mark">&#10010;</span> Clinic Booking</h3>
      <p>Less waiting, more caring. Book your visit from anywhere.</p>
    </div>
    <div>
      <h4>Quick links</h4>
      <a href="<%= ctx %>/book">Book an appointment</a>
      <a href="<%= ctx %>/doctors">Our doctors</a>
      <a href="<%= ctx %>/about">About us</a>
    </div>
    <div>
      <h4>Opening times</h4>
      <p>Appointments from 08:00 to 16:30<br>Every 30 minutes</p>
    </div>
  </div>
  <div class="copy">&copy; <%= java.time.Year.now() %> Clinic Booking</div>
</footer>
</body>
</html>
