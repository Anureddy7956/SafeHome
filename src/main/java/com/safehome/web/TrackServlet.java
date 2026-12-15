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

/**
 * Public "Track your booking" page. This servlet writes the whole HTML page itself
 * using PrintWriter (classic servlet style, no JSP) to show how servlets generate output.
 */
@WebServlet(name = "TrackServlet", urlPatterns = "/track")
@ModuleInfo(name = "TrackServlet", concept = "Servlet (HTML generated with PrintWriter, GET parameters)",
        description = "Anyone can track a booking using its reference number")
public class TrackServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String ref = req.getParameter("ref");
        String ctx = req.getContextPath();
        ServiceRequest r = null;
        if (ref != null && !ref.trim().isEmpty()) {
            try {
                r = requestDAO.findByRef(ref);
            } catch (SQLException e) {
                throw dbError(e);
            }
        }

        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<title>Track Booking | SafeHome</title>");
        out.println("<script src='" + ctx + "/js/theme-init.js'></script>");
        out.println("<link rel='stylesheet' href='" + ctx + "/css/style.css'></head><body>");
        out.println("<header class='topbar'><div class='container nav'>");
        out.println("<a class='brand' href='" + ctx + "/'><span class='brand-mark'>&#8962;</span> SafeHome</a>");
        out.println("<div class='nav-right'><nav class='nav-links'><a href='" + ctx + "/'>Home</a>"
                + "<a class='active' href='" + ctx + "/track'>Track</a><a href='" + ctx + "/login'>Login</a></nav>");
        out.println("<button class='theme-toggle' type='button' aria-label='Switch dark / light mode'>"
                + "<svg class='moon' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'/></svg>"
                + "<svg class='sun' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><circle cx='12' cy='12' r='4'/>"
                + "<path d='M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41'/></svg>"
                + "</button></div>");
        out.println("</div></header>");
        out.println("<main class='container narrow'><section class='card'>");
        out.println("<h1>Track your booking</h1>");
        out.println("<p class='muted'>Enter the reference number you received, for example <code>SH-261215-7K3Q</code>.</p>");
        out.println("<form class='inline-form' method='get' action='" + ctx + "/track'>");
        out.println("<input name='ref' placeholder='Booking reference' required value='" + Html.esc(ref) + "'>");
        out.println("<button class='btn btn-primary' type='submit'>Track</button></form>");

        if (ref != null && !ref.trim().isEmpty()) {
            if (r == null) {
                out.println("<div class='alert alert-error'>No booking found for <b>" + Html.esc(ref) + "</b>.</div>");
            } else {
                out.println("<div class='track-result'>");
                out.println("<div class='track-head'><div><div class='muted small'>Reference</div><h2>"
                        + Html.esc(r.getRefNo()) + "</h2></div>");
                out.println("<span class='badge " + r.getStatus().getCssClass() + "'>"
                        + r.getStatus().getLabel() + "</span></div>");
                printTimeline(out, r.getStatus());
                out.println("<dl class='details'>");
                row(out, "Service", r.getServiceType().getLabel());
                row(out, "Scheduled", Html.date(r.getPreferredDate()) + ", " + r.getTimeSlot());
                row(out, "Priority", r.getPriority().getLabel());
                row(out, "Technician", r.getTechnicianName() == null ? "Not assigned yet" : r.getTechnicianName());
                row(out, "Estimated cost", Html.money(r.getEstimatedCost()));
                out.println("</dl></div>");
            }
        }
        out.println("</section></main>");
        out.println("<footer class='footer'><div class='container'>SafeHome &middot; Smart Home Service Management System</div></footer>");
        out.println("<script src='" + ctx + "/js/app.js'></script>");
        out.println("</body></html>");
    }

    private void row(PrintWriter out, String label, String value) {
        out.println("<dt>" + label + "</dt><dd>" + Html.esc(value) + "</dd>");
    }

    /** Draws the progress steps; a switch on an enum decides how far along we are. */
    private void printTimeline(PrintWriter out, RequestStatus status) {
        if (status == RequestStatus.CANCELLED) {
            out.println("<div class='alert alert-info'>This booking was cancelled.</div>");
            return;
        }
        int step;
        switch (status) {
            case ASSIGNED:    step = 1; break;
            case IN_PROGRESS: step = 2; break;
            case COMPLETED:   step = 3; break;
            default:          step = 0;
        }
        String[] labels = {"Booked", "Technician assigned", "Work in progress", "Completed"};
        out.println("<ol class='timeline'>");
        for (int i = 0; i < labels.length; i++) {
            out.println("<li class='" + (i <= step ? "done" : "") + "'><span></span>" + labels[i] + "</li>");
        }
        out.println("</ol>");
    }
}
