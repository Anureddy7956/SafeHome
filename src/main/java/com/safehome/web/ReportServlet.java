package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.model.RequestStatus;
import com.safehome.model.ServiceRequest;
import com.safehome.util.Html;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Admin report. format=csv sends a downloadable CSV file
 * (Content-Disposition header); otherwise a printable HTML page.
 */
@WebServlet(name = "ReportServlet", urlPatterns = "/admin/report")
@ModuleInfo(name = "ReportServlet", concept = "Servlet (response headers, CSV download, PrintWriter)",
        description = "Printable booking report and CSV export")
public class ReportServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            List<ServiceRequest> all = requestDAO.findAll();
            if ("csv".equalsIgnoreCase(req.getParameter("format"))) {
                writeCsv(res, all);
            } else {
                writeHtml(req, res, all, requestDAO.countByStatus(null), requestDAO.totalRevenue());
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    private void writeCsv(HttpServletResponse res, List<ServiceRequest> all) throws IOException {
        res.setContentType("text/csv;charset=UTF-8");
        res.setHeader("Content-Disposition", "attachment; filename=\"safehome_bookings.csv\"");
        PrintWriter out = res.getWriter();
        out.println("Reference,Customer,Phone,Service,Date,Slot,Priority,Status,Technician,Cost,Rating");
        for (ServiceRequest r : all) {
            out.println(String.join(",",
                    csv(r.getRefNo()), csv(r.getCustomerName()), csv(r.getCustomerPhone()),
                    csv(r.getServiceType().getLabel()), csv(String.valueOf(r.getPreferredDate())),
                    csv(r.getTimeSlot()), csv(r.getPriority().name()), csv(r.getStatus().name()),
                    csv(r.getTechnicianName()), String.valueOf((long) r.getEstimatedCost()),
                    r.getRating() == null ? "" : String.valueOf(r.getRating())));
        }
        out.flush();
    }

    private String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private void writeHtml(HttpServletRequest req, HttpServletResponse res, List<ServiceRequest> all,
                           Map<RequestStatus, Integer> counts, double revenue) throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();
        String ctx = req.getContextPath();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>SafeHome Report</title>");
        out.println("<script src='" + ctx + "/js/theme-init.js'></script>");
        out.println("<link rel='stylesheet' href='" + ctx + "/css/style.css'></head><body class='report'>");
        out.println("<main class='container'>");
        out.println("<div class='report-head'><div><h1>SafeHome &ndash; Service Report</h1>");
        out.println("<p class='muted'>Generated on " + new Date() + "</p></div>");
        out.println("<div class='no-print'><button class='btn btn-primary' onclick='window.print()'>Print</button> ");
        out.println("<a class='btn' href='" + ctx + "/admin/report?format=csv'>Download CSV</a> ");
        out.println("<a class='btn' href='" + ctx + "/admin/dashboard'>Back</a></div></div>");

        out.println("<div class='stats'>");
        for (Map.Entry<RequestStatus, Integer> e : counts.entrySet()) {
            out.println("<div class='stat'><div class='stat-num'>" + e.getValue() + "</div><div class='stat-label'>"
                    + e.getKey().getLabel() + "</div></div>");
        }
        out.println("<div class='stat'><div class='stat-num'>" + Html.money(revenue)
                + "</div><div class='stat-label'>Revenue (completed)</div></div></div>");

        out.println("<table class='table'><thead><tr><th>Ref</th><th>Customer</th><th>Service</th><th>Date</th>"
                + "<th>Status</th><th>Technician</th><th>Cost</th></tr></thead><tbody>");
        for (ServiceRequest r : all) {
            out.println("<tr><td>" + Html.esc(r.getRefNo()) + "</td><td>" + Html.esc(r.getCustomerName())
                    + "</td><td>" + Html.esc(r.getServiceType().getLabel()) + "</td><td>" + Html.date(r.getPreferredDate())
                    + "</td><td><span class='badge " + r.getStatus().getCssClass() + "'>" + r.getStatus().getLabel()
                    + "</span></td><td>" + (r.getTechnicianName() == null ? "-" : Html.esc(r.getTechnicianName()))
                    + "</td><td>" + Html.money(r.getEstimatedCost()) + "</td></tr>");
        }
        out.println("</tbody></table></main><script src='" + ctx + "/js/app.js'></script></body></html>");
    }
}
