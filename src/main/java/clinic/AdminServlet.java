package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

/** Clinic staff: see all appointments, change status, add doctors. Uses include(). */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("text/html;charset=UTF-8");
        req.getRequestDispatcher("/WEB-INF/views/header.jsp").include(req, res);
        PrintWriter out = res.getWriter();
        String url = req.getContextPath() + "/admin";

        out.println("<div class='hero small'><h1>Admin dashboard</h1><p>Manage appointments and doctors.</p></div>");
        try (Connection con = Db.connect(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT (SELECT COUNT(*) FROM appointments), "
                     + "(SELECT COUNT(*) FROM appointments WHERE status='PENDING'), "
                     + "(SELECT COUNT(*) FROM users WHERE role='PATIENT'), (SELECT COUNT(*) FROM doctors)")) {
            rs.next();
            String[] labels = {"Appointments", "Waiting for approval", "Patients", "Doctors"};
            out.print("<div class='grid'>");
            for (int i = 0; i < labels.length; i++) {
                out.print("<div class='card'><div class='number'>" + rs.getInt(i + 1) + "</div>" + labels[i] + "</div>");
            }
            out.println("</div>");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        out.println("<input type='search' class='search' placeholder='Search patient, doctor or date...' "
                + "oninput=\"var q=this.value.toLowerCase();document.querySelectorAll('tr.row').forEach(function(r){"
                + "r.hidden=!r.textContent.toLowerCase().includes(q)})\">");
        out.println("<div class='card table-box'><h2>All appointments</h2><table>");
        out.println("<tr><th>Date</th><th>Time</th><th>Patient</th><th>Doctor</th><th>Reason</th><th>Status</th></tr>");

        String sql = "SELECT a.id, a.appt_date, a.appt_time, u.name AS patient, d.name AS doctor, a.reason, a.status "
                + "FROM appointments a JOIN users u ON u.id = a.patient_id JOIN doctors d ON d.id = a.doctor_id "
                + "ORDER BY a.appt_date, a.appt_time";
        try (Connection con = Db.connect(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.print("<tr class='row'><td>" + rs.getString("appt_date") + "</td><td>" + rs.getString("appt_time").substring(0, 5)
                        + "</td><td>" + Html.esc(rs.getString("patient")) + "</td><td>" + Html.esc(rs.getString("doctor"))
                        + "</td><td>" + Html.esc(rs.getString("reason")) + "</td><td>");
                out.print("<form method='post' action='" + url + "'><input type='hidden' name='id' value='"
                        + rs.getInt("id") + "'><select name='status'>");
                for (String s : new String[] {"PENDING", "APPROVED", "COMPLETED"}) {
                    out.print("<option" + (s.equals(rs.getString("status")) ? " selected" : "") + ">" + s + "</option>");
                }
                out.println("</select> <button>Save</button></form></td></tr>");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        out.println("</table></div><div class='card narrow'><h2>Add a doctor</h2><form method='post' action='" + url + "'>"
                + "<label>Name <input name='name' required maxlength='100'></label>"
                + "<label>Specialty <input name='specialty' required maxlength='100'></label><button>Add doctor</button></form></div>");
        req.getRequestDispatcher("/WEB-INF/views/footer.jsp").include(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String status = req.getParameter("status");
        String name = req.getParameter("name");
        String specialty = req.getParameter("specialty");

        try (Connection con = Db.connect()) {
            if (status != null && status.matches("PENDING|APPROVED|COMPLETED")
                    && String.valueOf(req.getParameter("id")).matches("\\d{1,9}")) {
                try (PreparedStatement ps = con.prepareStatement("UPDATE appointments SET status=? WHERE id=?")) {
                    ps.setString(1, status);
                    ps.setInt(2, Integer.parseInt(req.getParameter("id")));
                    ps.executeUpdate();
                }
            } else if (name != null && specialty != null && !name.isBlank() && !specialty.isBlank()
                    && name.length() <= 100 && specialty.length() <= 100) {
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO doctors (name, specialty) VALUES (?,?)")) {
                    ps.setString(1, name.trim());
                    ps.setString(2, specialty.trim());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/admin");
    }
}
