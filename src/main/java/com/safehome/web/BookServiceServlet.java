package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.model.Priority;
import com.safehome.model.ServiceRequest;
import com.safehome.model.ServiceType;
import com.safehome.model.User;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Book a home service. */
@WebServlet(name = "BookServiceServlet", urlPatterns = "/app/book")
@ModuleInfo(name = "BookServiceServlet", concept = "Servlet (form processing, enums, JDBC insert)",
        description = "Shows the booking form and saves new service requests")
public class BookServiceServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    public static final List<String> TIME_SLOTS = Collections.unmodifiableList(Arrays.asList(
            "08:00 AM - 10:00 AM", "10:00 AM - 12:00 PM", "12:00 PM - 02:00 PM",
            "02:00 PM - 04:00 PM", "04:00 PM - 06:00 PM", "06:00 PM - 08:00 PM"));

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("selectedType", req.getParameter("type"));
        req.setAttribute("timeSlots", TIME_SLOTS);
        req.setAttribute("minDate", LocalDate.now().toString());
        req.setAttribute("maxDate", LocalDate.now().plusDays(60).toString());
        forward(req, res, "book.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);

        ServiceType type = ServiceType.fromString(req.getParameter("serviceType"));
        Priority priority = Priority.fromString(req.getParameter("priority"));
        String description = ValidationUtil.clean(req.getParameter("description"), 500);
        String address = ValidationUtil.clean(req.getParameter("address"), 255);
        String slot = req.getParameter("timeSlot");
        LocalDate date = null;
        try {
            date = LocalDate.parse(req.getParameter("preferredDate"));
        } catch (DateTimeParseException | NullPointerException ignored) {
            // handled below
        }

        String error = null;
        if (type == null) error = "Please choose a service.";
        else if (date == null) error = "Please choose a valid date.";
        else if (date.isBefore(LocalDate.now())) error = "The date cannot be in the past.";
        else if (date.isAfter(LocalDate.now().plusDays(60))) error = "Bookings can be made up to 60 days ahead.";
        else if (slot == null || !TIME_SLOTS.contains(slot)) error = "Please choose a time slot.";
        else if (description.length() < 5) error = "Please describe the problem (at least 5 characters).";
        else if (address.length() < 10) error = "Please enter the full service address.";

        if (error != null) {
            req.setAttribute("error", error);
            doGet(req, res);
            return;
        }

        ServiceRequest r = new ServiceRequest();
        r.setUserId(user.getId());
        r.setServiceType(type);
        r.setPriority(priority);
        r.setDescription(description);
        r.setAddress(address);
        r.setPreferredDate(Date.valueOf(date));
        r.setTimeSlot(slot);
        try {
            String ref = requestDAO.create(r);
            flash(req, "Booking confirmed! Your reference number is " + ref
                    + ". Estimated cost: Rs. " + (long) r.getEstimatedCost(), "success");
            redirect(req, res, "/app/requests");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }
}
