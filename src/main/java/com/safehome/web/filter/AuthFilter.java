package com.safehome.web.filter;

import com.safehome.annotation.ModuleInfo;
import com.safehome.model.User;
import com.safehome.web.BaseServlet;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Security filter: /app/* needs a logged-in user, /admin/* needs an ADMIN.
 * Also disables browser caching of private pages (so "Back" after logout shows nothing).
 */
@WebFilter(urlPatterns = {"/app/*", "/admin/*"})
@ModuleInfo(name = "AuthFilter", concept = "Servlet Filter",
        description = "Protects customer and admin pages; role-based access control")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(BaseServlet.SESSION_USER);
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (user == null) {
            String next = URLEncoder.encode(path, StandardCharsets.UTF_8.name());
            res.sendRedirect(req.getContextPath() + "/login?next=" + next);
            return;
        }
        if (path.startsWith("/admin") && !user.isAdmin()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Admins only");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { }
}
