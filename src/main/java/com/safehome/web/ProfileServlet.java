package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.UserDAO;
import com.safehome.model.User;
import com.safehome.util.PasswordUtil;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** View / update profile and change password. */
@WebServlet(name = "ProfileServlet", urlPatterns = "/app/profile")
@ModuleInfo(name = "ProfileServlet", concept = "Servlet (session attribute update)",
        description = "Edits the profile and changes the password")
public class ProfileServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        forward(req, res, "profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        String action = req.getParameter("action");
        try {
            if ("password".equals(action)) {
                String current = req.getParameter("current");
                String next = req.getParameter("newPassword");
                String confirm = req.getParameter("confirm");
                User fresh = userDAO.findById(user.getId());
                if (fresh == null || !PasswordUtil.matches(current, fresh.getPasswordHash())) {
                    flash(req, "Current password is wrong.", "error");
                } else if (next == null || next.length() < 6) {
                    flash(req, "New password must have at least 6 characters.", "error");
                } else if (!next.equals(confirm)) {
                    flash(req, "New passwords do not match.", "error");
                } else {
                    userDAO.changePassword(user.getId(), next);
                    flash(req, "Password changed successfully.", "success");
                }
            } else {
                String name = ValidationUtil.toTitleCase(ValidationUtil.clean(req.getParameter("name"), 80));
                String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
                String address = ValidationUtil.clean(req.getParameter("address"), 255);
                if (!ValidationUtil.isValidName(name) || !ValidationUtil.isValidPhone(phone) || address.length() < 10) {
                    flash(req, "Please enter a valid name, 10-digit phone and full address.", "error");
                } else {
                    user.setName(name);
                    user.setPhone(phone);
                    user.setAddress(address);
                    userDAO.updateProfile(user);
                    req.getSession().setAttribute(SESSION_USER, user);   // refresh the session copy
                    flash(req, "Profile updated.", "success");
                }
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        redirect(req, res, "/app/profile");
    }
}
