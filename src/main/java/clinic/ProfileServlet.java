package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/profile.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = req.getParameter("name") == null ? "" : req.getParameter("name").trim();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (name.isEmpty() || name.length() > 100 || (!password.isEmpty() && password.length() < 8)) {
            req.setAttribute("error", "Enter a name, and use at least 8 characters for a new password.");
            req.getRequestDispatcher(VIEW).forward(req, res);
            return;
        }
        int id = (Integer) req.getSession().getAttribute("userId");
        String sql = password.isEmpty()
                ? "UPDATE users SET name=? WHERE id=?"
                : "UPDATE users SET name=?, password_hash=? WHERE id=?";
        try (Connection con = Db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, name);
            if (!password.isEmpty()) ps.setString(i++, Passwords.hash(password));
            ps.setInt(i, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getSession().setAttribute("name", name);
        res.sendRedirect(req.getContextPath() + "/profile?msg=saved");
    }
}
