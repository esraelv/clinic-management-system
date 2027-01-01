package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/register.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = clean(req.getParameter("name"));
        String email = clean(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        String error = null;
        if (name.isEmpty() || name.length() > 100) error = "Enter your name (up to 100 characters).";
        else if (email.length() > 120 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) error = "Enter a valid email address.";
        else if (password.length() < 8) error = "Password must be at least 8 characters.";

        if (error == null) {
            String sql = "INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)";
            try (Connection con = Db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, Passwords.hash(password));
                ps.executeUpdate();
                res.sendRedirect(req.getContextPath() + "/login?registered=1");
                return;
            } catch (SQLIntegrityConstraintViolationException e) {
                error = "That email is already registered.";
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        req.setAttribute("error", error);
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
