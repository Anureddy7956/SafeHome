package com.safehome.web;

import com.safehome.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Common helpers shared by all SafeHome servlets (inheritance + abstract class).
 * Views live in /WEB-INF/views so they can only be reached through a servlet (MVC).
 */
public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static final String SESSION_USER = "user";
    public static final String FLASH_MSG = "flashMsg";
    public static final String FLASH_TYPE = "flashType";

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    /** A one-time message shown on the next page (Post/Redirect/Get pattern). */
    protected void flash(HttpServletRequest req, String message, String type) {
        HttpSession session = req.getSession();
        session.setAttribute(FLASH_MSG, message);
        session.setAttribute(FLASH_TYPE, type);   // success | error | info
    }

    protected void forward(HttpServletRequest req, HttpServletResponse res, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, res);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse res, String path) throws IOException {
        res.sendRedirect(req.getContextPath() + path);
    }

    protected int intParam(HttpServletRequest req, String name, int defaultValue) {
        String v = req.getParameter(name);
        if (v == null) return defaultValue;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Wraps checked SQL errors so doGet/doPost can stay short. */
    protected ServletException dbError(Exception e) {
        log("Database error", e);
        return new ServletException("Database error: " + e.getMessage(), e);
    }
}
