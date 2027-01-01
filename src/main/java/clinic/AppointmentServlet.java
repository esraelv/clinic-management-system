package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

/** A patient can view (GET), book, reschedule and cancel (POST) appointments. */
@WebServlet(urlPatterns = {"/appointments", "/book"})
public class AppointmentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        int patient = (Integer) req.getSession().getAttribute("userId");
        String action = String.valueOf(req.getParameter("action"));
        String error = null;

        try (Connection con = Db.connect()) {
            if (action.equals("cancel")) {
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM appointments WHERE id = ? AND patient_id = ?")) {
                    ps.setInt(1, Integer.parseInt(req.getParameter("id")));
                    ps.setInt(2, patient);
                    ps.executeUpdate();
                }
            } else {
                error = save(req, con, patient, action.equals("update"));
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            error = "Please fill in all the fields correctly.";
        } catch (SQLIntegrityConstraintViolationException e) {
            error = "That doctor is already booked at that time. Choose another.";
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        if (error == null) {
            res.sendRedirect(req.getContextPath() + "/appointments?msg="
                    + (action.equals("cancel") ? "cancelled" : "saved"));
        } else {
            req.setAttribute("error", error);
            show(req, res);
        }
    }

    /** Validates the form, then adds or updates. Returns an error message or null. */
    private String save(HttpServletRequest req, Connection con, int patient, boolean update) throws SQLException {
        int doctor = Integer.parseInt(req.getParameter("doctor"));
        LocalDate date = LocalDate.parse(req.getParameter("date"));
        LocalTime time = LocalTime.parse(req.getParameter("time"));
        String reason = req.getParameter("reason") == null ? "" : req.getParameter("reason").trim();

        if (reason.isEmpty() || reason.length() > 255) return "Give a reason (up to 255 characters).";
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) return "Choose a future date and time.";
        if (time.isBefore(LocalTime.of(8, 0)) || time.isAfter(LocalTime.of(16, 30))
                || time.getMinute() % 30 != 0) {
            return "Choose a time from 08:00 to 16:30, on the hour or half hour.";
        }

        String sql = update
                ? "UPDATE appointments SET doctor_id=?, appt_date=?, appt_time=?, reason=?, status='PENDING' "
                  + "WHERE patient_id=? AND id=?"
                : "INSERT INTO appointments (doctor_id, appt_date, appt_time, reason, patient_id) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctor);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            ps.setString(4, reason);
            ps.setInt(5, patient);
            if (update) ps.setInt(6, Integer.parseInt(req.getParameter("id")));
            ps.executeUpdate();
        }
        return null;
    }

    /** Shows the booking form (/book, or after a form error) or the list (/appointments). */
    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int patient = (Integer) req.getSession().getAttribute("userId");
        boolean form = req.getServletPath().equals("/book") || req.getAttribute("error") != null;
        try {
            List<Map<String, String>> appointments = forPatient(patient);
            // ?edit=ID (or a failed update) fills the form for rescheduling
            String editId = req.getParameter("edit") != null ? req.getParameter("edit") : req.getParameter("id");
            for (Map<String, String> a : appointments) {
                if (form && a.get("id").equals(editId)) req.setAttribute("edit", a);
            }
            req.setAttribute("appointments", appointments);
            req.setAttribute("doctors", DoctorDao.all());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        String view = form ? "book" : "appointments";
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, res);
    }

    static List<Map<String, String>> forPatient(int patient) throws SQLException {
        List<Map<String, String>> appointments = new ArrayList<>();
        String sql = "SELECT a.id, a.doctor_id, d.name, a.appt_date, a.appt_time, a.reason, a.status "
                + "FROM appointments a JOIN doctors d ON d.id = a.doctor_id "
                + "WHERE a.patient_id = ? ORDER BY a.appt_date, a.appt_time";
        try (Connection con = Db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(Map.of(
                            "id", rs.getString("id"),
                            "doctorId", rs.getString("doctor_id"),
                            "doctor", rs.getString("name"),
                            "date", rs.getString("appt_date"),
                            "time", rs.getString("appt_time").substring(0, 5),
                            "reason", rs.getString("reason"),
                            "status", rs.getString("status")));
                }
            }
        }
        return appointments;
    }
}
