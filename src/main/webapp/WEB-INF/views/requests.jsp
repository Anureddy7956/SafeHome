<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, com.safehome.model.*, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked") List<ServiceRequest> requests = (List<ServiceRequest>) request.getAttribute("requests");
    @SuppressWarnings("unchecked") Map<RequestStatus, Integer> counts = (Map<RequestStatus, Integer>) request.getAttribute("statusCounts");
    RequestStatus filter = (RequestStatus) request.getAttribute("filter");
    int total = (Integer) request.getAttribute("totalRequests");
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="My Bookings" />
    <jsp:param name="active" value="requests" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>My bookings</h1>
            <p class="muted">Track, cancel or rate your service requests.</p>
        </div>
        <a class="btn btn-primary" href="<%= ctx %>/app/book">+ New booking</a>
    </div>

    <div class="chips">
        <a class="chip <%= filter == null ? "active" : "" %>" href="<%= ctx %>/app/requests">All <span class="count"><%= total %></span></a>
        <% for (RequestStatus s : RequestStatus.values()) { %>
            <a class="chip <%= s == filter ? "active" : "" %>" href="<%= ctx %>/app/requests?status=<%= s.name() %>">
                <%= s.getLabel() %> <span class="count"><%= counts.get(s) %></span></a>
        <% } %>
    </div>

    <% if (requests.isEmpty()) { %>
        <div class="card empty">
            <p>No bookings here.</p>
            <a class="btn btn-primary" href="<%= ctx %>/app/book">Book a service</a>
        </div>
    <% } %>

    <% for (ServiceRequest r : requests) { %>
    <article class="card">
        <div class="req">
            <div class="icon"><%= r.getServiceType().getIcon() %></div>
            <div>
                <h3><%= Html.esc(r.getServiceType().getLabel()) %>
                    <% if (r.getPriority() != Priority.NORMAL) { %>
                        <span class="badge badge-<%= r.getPriority().name().toLowerCase() %>"><%= r.getPriority().name() %></span>
                    <% } %>
                </h3>
                <div><%= Html.esc(r.getDescription()) %></div>
                <div class="req-meta">
                    <span>&#128197; <%= Html.date(r.getPreferredDate()) %>, <%= r.getTimeSlot() %></span>
                    <span>&#128295; <%= r.getTechnicianName() == null ? "Technician not assigned yet" : Html.esc(r.getTechnicianName()) %></span>
                    <span>&#128278; <a href="<%= ctx %>/track?ref=<%= r.getRefNo() %>"><%= r.getRefNo() %></a></span>
                </div>
            </div>
            <div class="req-side">
                <span class="badge <%= r.getStatus().getCssClass() %>"><%= r.getStatus().getLabel() %></span>
                <span class="req-cost"><%= Html.money(r.getEstimatedCost()) %></span>
                <% if (r.getStatus().isCancellable()) { %>
                    <form method="post" action="<%= ctx %>/app/requests" data-confirm="Cancel booking <%= r.getRefNo() %>?">
                        <input type="hidden" name="action" value="cancel">
                        <input type="hidden" name="id" value="<%= r.getId() %>">
                        <button class="btn btn-sm btn-danger" type="submit">Cancel</button>
                    </form>
                <% } %>
            </div>
        </div>

        <% if (r.getStatus() == RequestStatus.COMPLETED) { %>
            <% if (r.getRating() == null) { %>
            <form class="rating-form" method="post" action="<%= ctx %>/app/requests">
                <input type="hidden" name="action" value="rate">
                <input type="hidden" name="id" value="<%= r.getId() %>">
                <span class="muted">Rate this service:</span>
                <span class="stars">
                    <% for (int i = 5; i >= 1; i--) { %>
                        <input type="radio" id="r<%= r.getId() %>_<%= i %>" name="rating" value="<%= i %>" required>
                        <label for="r<%= r.getId() %>_<%= i %>" title="<%= i %> stars">&#9733;</label>
                    <% } %>
                </span>
                <input type="text" name="feedback" placeholder="Optional feedback" maxlength="300">
                <button class="btn btn-sm btn-primary" type="submit">Submit</button>
            </form>
            <% } else { %>
            <div class="rating-form">
                <span class="muted">Your rating:</span>
                <span class="star-text"><% for (int i = 1; i <= 5; i++) out.print(i <= r.getRating() ? "&#9733;" : "&#9734;"); %></span>
                <% if (r.getFeedback() != null && !r.getFeedback().isEmpty()) { %><span class="muted">&ldquo;<%= Html.esc(r.getFeedback()) %>&rdquo;</span><% } %>
            </div>
            <% } %>
        <% } %>
    </article>
    <% } %>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
