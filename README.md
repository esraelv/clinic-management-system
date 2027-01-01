# Clinic Appointment Booking System (starter)

Needs JDK 17+, Apache Tomcat 10.1, MySQL 8.

1. Run `database/clinic.sql` in MySQL.
2. Set your MySQL user and password in `src/main/java/clinic/Db.java`.
3. Open the folder as a Maven project and build (`mvn package`).
4. Deploy `target/clinic.war` to Tomcat and open http://localhost:8080/clinic/

Features: register, login, logout, book, view, reschedule, cancel, admin page.

To make an admin: `UPDATE users SET role='ADMIN' WHERE email='you@example.com';`
