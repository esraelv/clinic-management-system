<%@ page contentType="text/html;charset=UTF-8" %>
<% String ctx = request.getContextPath();
   boolean loggedIn = session.getAttribute("userId") != null;
   boolean admin = "ADMIN".equals(session.getAttribute("role")); %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Clinic Booking</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<nav>
  <a class="logo" href="<%= ctx %>/"><span class="mark">&#10010;</span> Clinic Booking</a>
  <input type="checkbox" id="menu" aria-label="Open menu">
  <label for="menu" class="burger">&#9776;</label>
  <div class="links">
    <% if (!loggedIn) { %>
      <a href="<%= ctx %>/">Home</a><a href="<%= ctx %>/about">About</a>
      <a href="<%= ctx %>/login">Log in</a><a href="<%= ctx %>/register">Register</a>
    <% } else { %>
      <% if (admin) { %><a href="<%= ctx %>/admin">Admin</a><% } else { %>
        <a href="<%= ctx %>/dashboard">Dashboard</a><a href="<%= ctx %>/book">Book</a><a href="<%= ctx %>/appointments">My appointments</a>
      <% } %>
      <a href="<%= ctx %>/doctors">Doctors</a><a href="<%= ctx %>/profile">Profile</a><a href="<%= ctx %>/about">About</a>
      <form method="post" action="<%= ctx %>/logout"><button>Log out</button></form>
    <% } %>
  </div>
</nav>
<script>
  // highlight the page you are on
  document.querySelectorAll('.links a').forEach(function (a) {
    if (a.pathname === location.pathname) a.classList.add('active');
  });
</script>
<main>
