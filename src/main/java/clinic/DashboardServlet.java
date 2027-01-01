package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Summary page after login. Admins go to the admin page. */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if ("ADMIN".equals(req.getSession().getAttribute("role"))) {
            res.sendRedirect(req.getContextPath() + "/admin");
            return;
        }
        try {
            int patient = (Integer) req.getSession().getAttribute("userId");
            req.setAttribute("appointments", AppointmentServlet.forPatient(patient));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, res);
    }
}
