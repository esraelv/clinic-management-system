package clinic;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Public pages: home and about. */
@WebServlet(urlPatterns = {"/home", "/about"})
public class PageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String page = req.getServletPath().substring(1);
        req.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(req, res);
    }
}
