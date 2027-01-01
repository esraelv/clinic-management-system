package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/login.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // Fill in the email from the "remember me" cookie
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if (c.getName().equals("email")) {
                    req.setAttribute("email", URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8));
                }
            }
        }
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        String sql = "SELECT id, name, password_hash, role FROM users WHERE email = ?";
        try (Connection con = Db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Passwords.matches(password, rs.getString("password_hash"))) {
                    HttpSession old = req.getSession(false);
                    if (old != null) old.invalidate();
                    HttpSession session = req.getSession(true);
                    session.setAttribute("userId", rs.getInt("id"));
                    session.setAttribute("name", rs.getString("name"));
                    session.setAttribute("role", rs.getString("role"));

                    Cookie cookie = new Cookie("email", URLEncoder.encode(email, StandardCharsets.UTF_8));
                    cookie.setMaxAge(req.getParameter("remember") != null ? 7 * 24 * 60 * 60 : 0);
                    cookie.setHttpOnly(true);
                    cookie.setPath(req.getContextPath() + "/");
                    res.addCookie(cookie);

                    res.sendRedirect(req.getContextPath() + "/dashboard");
                    return;
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("error", "Wrong email or password.");
        req.setAttribute("email", email);
        req.getRequestDispatcher(VIEW).forward(req, res);
    }
}
