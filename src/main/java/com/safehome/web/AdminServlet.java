package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.dao.TechnicianDAO;
import com.safehome.dao.UserDAO;
import com.safehome.model.RequestStatus;
import com.safehome.model.ServiceRequest;
import com.safehome.model.ServiceType;
import com.safehome.model.Technician;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Admin panel: manage all bookings and technicians. */
@WebServlet(name = "AdminServlet", urlPatterns = "/admin/dashboard")
@ModuleInfo(name = "AdminServlet", concept = "Servlet (role-based admin operations)",
        description = "Assign technicians, change status, delete bookings, manage technicians")
public class AdminServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();
    private final TechnicianDAO technicianDAO = new TechnicianDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        RequestStatus filter = RequestStatus.fromString(req.getParameter("status"));
        String q = req.getParameter("q");
        try {
            List<ServiceRequest> list = filter == null ? requestDAO.findAll() : requestDAO.findByStatus(filter);
            if (q != null && !q.trim().isEmpty()) {
                String needle = q.trim().toLowerCase(Locale.ROOT);
                List<ServiceRequest> matched = new ArrayList<>();
                for (ServiceRequest r : list) {
                    String hay = (r.getRefNo() + " " + r.getCustomerName() + " " + r.getServiceType().getLabel()
                            + " " + r.getAddress()).toLowerCase(Locale.ROOT);
                    if (hay.contains(needle)) matched.add(r);
                }
                list = matched;
            }
            req.setAttribute("requests", list);
            req.setAttribute("filter", filter);
            req.setAttribute("q", q == null ? "" : q);
            req.setAttribute("technicians", technicianDAO.findAllRanked());
            req.setAttribute("statusCounts", requestDAO.countByStatus(null));
            req.setAttribute("serviceCounts", requestDAO.countByService());
            req.setAttribute("customers", userDAO.countCustomers());
            req.setAttribute("revenue", requestDAO.totalRevenue());
            req.setAttribute("avgRating", requestDAO.averageRating());
            forward(req, res, "admin.jsp");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        int id = intParam(req, "id", -1);
        try {
            switch (action == null ? "" : action) {
                case "assign": {
                    int techId = intParam(req, "technicianId", -1);
                    boolean ok = requestDAO.assignTechnician(id, techId > 0 ? Integer.valueOf(techId) : null);
                    flash(req, ok ? "Technician updated." : "Booking not found.", ok ? "success" : "error");
                    break;
                }
                case "status": {
                    RequestStatus s = RequestStatus.fromString(req.getParameter("status"));
                    boolean ok = s != null && requestDAO.updateStatus(id, s);
                    flash(req, ok ? "Status changed to " + s.getLabel() + "." : "Could not change status.",
                            ok ? "success" : "error");
                    break;
                }
                case "delete": {
                    boolean ok = requestDAO.delete(id);
                    flash(req, ok ? "Booking deleted." : "Booking not found.", ok ? "info" : "error");
                    break;
                }
                case "addTech": {
                    String name = ValidationUtil.toTitleCase(ValidationUtil.clean(req.getParameter("name"), 80));
                    String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
                    ServiceType skill = ServiceType.fromString(req.getParameter("skill"));
                    if (!ValidationUtil.isValidName(name) || !ValidationUtil.isValidPhone(phone) || skill == null) {
                        flash(req, "Enter a valid technician name, phone and skill.", "error");
                    } else {
                        technicianDAO.add(new Technician(name, phone, skill, 4.0));
                        flash(req, "Technician " + name + " added.", "success");
                    }
                    break;
                }
                case "toggleTech": {
                    Technician t = technicianDAO.findById(id);
                    if (t != null) {
                        technicianDAO.setAvailable(id, !t.isAvailable());
                        flash(req, t.getName() + " is now " + (t.isAvailable() ? "unavailable" : "available") + ".", "info");
                    }
                    break;
                }
                default:
                    flash(req, "Unknown action.", "error");
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        redirect(req, res, "/admin/dashboard");
    }
}
