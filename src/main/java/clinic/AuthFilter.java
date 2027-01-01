package clinic;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Protected pages: add each new private URL to this list. */
@WebFilter(urlPatterns = {"/dashboard", "/book", "/appointments/*", "/doctors", "/profile", "/admin/*"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
        } else if (req.getServletPath().startsWith("/admin") && !"ADMIN".equals(session.getAttribute("role"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
        } else {
            res.setHeader("Cache-Control", "no-store");
            chain.doFilter(request, response);
        }
    }
}
