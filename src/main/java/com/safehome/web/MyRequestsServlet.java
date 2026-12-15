package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.model.RequestStatus;
import com.safehome.model.ServiceRequest;
import com.safehome.model.User;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lists the customer's bookings; handles cancel and rating actions. */
@WebServlet(name = "MyRequestsServlet", urlPatterns = "/app/requests")
@ModuleInfo(name = "MyRequestsServlet", concept = "Servlet (query parameters, filtering with Collections)",
        description = "Booking history with status filter, cancellation and star rating")
public class MyRequestsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        RequestStatus filter = RequestStatus.fromString(req.getParameter("status"));
        try {
            List<ServiceRequest> all = requestDAO.findByUser(user.getId());
            List<ServiceRequest> shown = new ArrayList<>();
            for (ServiceRequest r : all) {
                if (filter == null || r.getStatus() == filter) shown.add(r);
            }
            req.setAttribute("requests", shown);
            req.setAttribute("filter", filter);
            req.setAttribute("statusCounts", requestDAO.countByStatus(user.getId()));
            req.setAttribute("totalRequests", all.size());
            forward(req, res, "requests.jsp");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        String action = req.getParameter("action");
        int id = intParam(req, "id", -1);
        try {
            if ("cancel".equals(action)) {
                if (requestDAO.cancel(id, user.getId())) {
                    flash(req, "Booking cancelled.", "info");
                } else {
                    flash(req, "This booking can no longer be cancelled.", "error");
                }
            } else if ("rate".equals(action)) {
                int stars = intParam(req, "rating", 0);
                String feedback = ValidationUtil.clean(req.getParameter("feedback"), 300);
                if (stars < 1 || stars > 5) {
                    flash(req, "Please choose 1 to 5 stars.", "error");
                } else if (requestDAO.rate(id, user.getId(), stars, feedback)) {
                    flash(req, "Thank you for your feedback!", "success");
                } else {
                    flash(req, "Only completed bookings can be rated.", "error");
                }
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        redirect(req, res, "/app/requests");
    }
}
