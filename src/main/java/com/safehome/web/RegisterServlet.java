package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.UserDAO;
import com.safehome.model.User;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Customer registration with server-side validation (String handling + regex). */
@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
@ModuleInfo(name = "RegisterServlet", concept = "Servlet (form handling, validation, JDBC transaction)",
        description = "Validates the sign-up form and creates the account with default devices")
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        forward(req, res, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = ValidationUtil.toTitleCase(ValidationUtil.clean(req.getParameter("name"), 80));
        String email = ValidationUtil.clean(req.getParameter("email"), 120).toLowerCase();
        String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
        String address = ValidationUtil.clean(req.getParameter("address"), 255);
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        // field -> error message (LinkedHashMap keeps the form order)
        Map<String, String> errors = new LinkedHashMap<>();
        if (!ValidationUtil.isValidName(name)) errors.put("name", "Enter a valid name (letters only).");
        if (!ValidationUtil.isValidEmail(email)) errors.put("email", "Enter a valid email address.");
        if (!ValidationUtil.isValidPhone(phone)) errors.put("phone", "Enter a valid 10-digit mobile number.");
        if (address.length() < 10) errors.put("address", "Enter your full address (at least 10 characters).");
        if (password == null || password.length() < 6) errors.put("password", "Password must have at least 6 characters.");
        else if (!password.equals(confirm)) errors.put("confirm", "Passwords do not match.");

        try {
            if (!errors.containsKey("email") && userDAO.emailExists(email)) {
                errors.put("email", "This email is already registered. Please log in.");
            }
            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                forward(req, res, "register.jsp");
                return;
            }

            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setPhone(phone);
            u.setAddress(address);
            u.setRole(User.ROLE_CUSTOMER);
            userDAO.register(u, password);

            flash(req, "Account created successfully! Please log in.", "success");
            redirect(req, res, "/login");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }
}
