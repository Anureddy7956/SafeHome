package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ActivityDAO;
import com.safehome.dao.UserDAO;
import com.safehome.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/** Login with HttpSession + "Remember me" Cookie. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
@ModuleInfo(name = "LoginServlet", concept = "Servlet (doGet/doPost, HttpSession, Cookie)",
        description = "Authenticates users, creates the session and remembers the email in a cookie")
public class LoginServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    public static final String REMEMBER_COOKIE = "sh_email";
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = currentUser(req);
        if (u != null) {
            redirect(req, res, u.isAdmin() ? "/admin/dashboard" : "/app/dashboard");
            return;
        }
        // Read the remember-me cookie to pre-fill the email box
        String remembered = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (REMEMBER_COOKIE.equals(c.getName())) {
                    remembered = c.getValue().replace("%40", "@");
                }
            }
        }
        req.setAttribute("rememberedEmail", remembered);
        forward(req, res, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        boolean remember = req.getParameter("remember") != null;
        String next = req.getParameter("next");

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            req.setAttribute("error", "Please enter both email and password.");
            req.setAttribute("rememberedEmail", email == null ? "" : email);
            forward(req, res, "login.jsp");
            return;
        }

        try {
            User user = userDAO.authenticate(email, password);
            if (user == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.setAttribute("rememberedEmail", email);
                forward(req, res, "login.jsp");
                return;
            }

            // Prevent session fixation: throw away any old session and start a new one
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_USER, user);
            session.setMaxInactiveInterval(30 * 60);   // 30 minutes

            Cookie cookie = new Cookie(REMEMBER_COOKIE, remember ? user.getEmail().replace("@", "%40") : "");
            cookie.setMaxAge(remember ? 30 * 24 * 60 * 60 : 0);   // 30 days, or delete
            cookie.setHttpOnly(true);
            cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            res.addCookie(cookie);

            new ActivityDAO().log(user.getId(), "Logged in from " + req.getRemoteAddr());
            flash(req, "Welcome back, " + user.getFirstName() + "!", "success");

            if (next != null && next.startsWith("/app/") && !user.isAdmin()) {
                redirect(req, res, next);
            } else {
                redirect(req, res, user.isAdmin() ? "/admin/dashboard" : "/app/dashboard");
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }
}
