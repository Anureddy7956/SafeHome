package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.model.RequestStatus;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Map;

/** JSON endpoint used by the admin page to draw its charts with JavaScript. */
@WebServlet(name = "ApiStatsServlet", urlPatterns = "/admin/api/stats")
@ModuleInfo(name = "ApiStatsServlet", concept = "Servlet (REST-style JSON API)",
        description = "Returns booking statistics as JSON for the admin charts")
public class ApiStatsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Map<RequestStatus, Integer> byStatus = requestDAO.countByStatus(null);
            Map<String, Integer> byService = requestDAO.countByService();

            StringBuilder sb = new StringBuilder("{\"byStatus\":{");
            boolean first = true;
            for (Map.Entry<RequestStatus, Integer> e : byStatus.entrySet()) {
                if (!first) sb.append(',');
                sb.append('"').append(e.getKey().getLabel()).append("\":").append(e.getValue());
                first = false;
            }
            sb.append("},\"byService\":{");
            first = true;
            for (Map.Entry<String, Integer> e : byService.entrySet()) {
                if (!first) sb.append(',');
                sb.append('"').append(DeviceControlServlet.jsonEscape(e.getKey())).append("\":").append(e.getValue());
                first = false;
            }
            sb.append("},\"revenue\":").append((long) requestDAO.totalRevenue());
            Object online = getServletContext().getAttribute("activeSessions");
            sb.append(",\"activeSessions\":").append(online == null ? 0 : online);
            sb.append('}');

            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            PrintWriter out = res.getWriter();
            out.print(sb);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }
}
