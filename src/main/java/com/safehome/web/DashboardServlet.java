package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ActivityDAO;
import com.safehome.dao.DeviceDAO;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.model.Device;
import com.safehome.model.ServiceRequest;
import com.safehome.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Customer home page: stats, quick device controls, recent bookings and activity. */
@WebServlet(name = "DashboardServlet", urlPatterns = "/app/dashboard")
@ModuleInfo(name = "DashboardServlet", concept = "Servlet + JSP (MVC: request attributes, RequestDispatcher)",
        description = "Collects the customer's data and forwards it to dashboard.jsp")
public class DashboardServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();
    private final DeviceDAO deviceDAO = new DeviceDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        if (user.isAdmin()) {
            redirect(req, res, "/admin/dashboard");
            return;
        }
        try {
            List<ServiceRequest> requests = requestDAO.findByUser(user.getId());
            List<Device> devices = deviceDAO.findByUser(user.getId());
            req.setAttribute("requests", requests.size() > 5 ? requests.subList(0, 5) : requests);
            req.setAttribute("statusCounts", requestDAO.countByStatus(user.getId()));
            req.setAttribute("totalRequests", requests.size());
            req.setAttribute("devices", devices);
            req.setAttribute("devicesOn", deviceDAO.countOn(user.getId()));
            req.setAttribute("activity", activityDAO.recent(user.getId(), 8));
            forward(req, res, "dashboard.jsp");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }
}
