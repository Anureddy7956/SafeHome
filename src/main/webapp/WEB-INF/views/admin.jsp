<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, com.safehome.model.*, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked") List<ServiceRequest> requests = (List<ServiceRequest>) request.getAttribute("requests");
    @SuppressWarnings("unchecked") List<Technician> technicians = (List<Technician>) request.getAttribute("technicians");
    @SuppressWarnings("unchecked") Map<RequestStatus, Integer> counts = (Map<RequestStatus, Integer>) request.getAttribute("statusCounts");
    RequestStatus filter = (RequestStatus) request.getAttribute("filter");
    String q = (String) request.getAttribute("q");
    int customers = (Integer) request.getAttribute("customers");
    double revenue = (Double) request.getAttribute("revenue");
    double avgRating = (Double) request.getAttribute("avgRating");
    int total = 0;
    for (int n : counts.values()) total += n;
    Object online = application.getAttribute("activeSessions");
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Admin Panel" />
    <jsp:param name="active" value="admin" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>Admin panel</h1>
            <p class="muted">Manage bookings and technicians. Users online now: <b id="onlineCount"><%= online %></b></p>
        </div>
        <div class="scenes">
            <a class="btn" href="<%= ctx %>/admin/report">&#128424; Printable report</a>
            <a class="btn" href="<%= ctx %>/admin/report?format=csv">&#11015; Export CSV</a>
        </div>
    </div>

    <div class="stats">
        <div class="stat"><div class="stat-num"><%= total %></div><div class="stat-label">Total bookings</div></div>
        <div class="stat amber"><div class="stat-num"><%= counts.get(RequestStatus.PENDING) %></div><div class="stat-label">Waiting for a technician</div></div>
        <div class="stat purple"><div class="stat-num"><%= counts.get(RequestStatus.ASSIGNED) + counts.get(RequestStatus.IN_PROGRESS) %></div><div class="stat-label">Active jobs</div></div>
        <div class="stat green"><div class="stat-num"><%= Html.money(revenue) %></div><div class="stat-label">Revenue (completed)</div></div>
        <div class="stat blue"><div class="stat-num"><%= customers %></div><div class="stat-label">Customers</div></div>
        <div class="stat amber"><div class="stat-num"><%= String.format("%.1f", avgRating) %>&#9733;</div><div class="stat-label">Average rating</div></div>
    </div>

    <div id="adminCharts" class="grid grid-2 mb" data-api="<%= ctx %>/admin/api/stats">
        <section class="card"><h3>Bookings by status</h3><div class="bars" id="chartStatus"><div class="skeleton" style="width:90%"></div><div class="skeleton" style="width:70%"></div><div class="skeleton" style="width:80%"></div></div></section>
        <section class="card"><h3>Bookings by service</h3><div class="bars" id="chartService"><div class="skeleton" style="width:90%"></div><div class="skeleton" style="width:70%"></div><div class="skeleton" style="width:80%"></div></div></section>
    </div>

    <section class="card">
        <div class="card-head">
            <h2>Service requests</h2>
            <form method="get" action="<%= ctx %>/admin/dashboard" class="inline-form" style="margin:0">
                <% if (filter != null) { %><input type="hidden" name="status" value="<%= filter.name() %>"><% } %>
                <input type="text" name="q" placeholder="Search ref, customer, service..." value="<%= Html.esc(q) %>">
                <button class="btn" type="submit">Search</button>
            </form>
        </div>
        <div class="chips">
            <a class="chip <%= filter == null ? "active" : "" %>" href="<%= ctx %>/admin/dashboard">All <span class="count"><%= total %></span></a>
            <% for (RequestStatus s : RequestStatus.values()) { %>
                <a class="chip <%= s == filter ? "active" : "" %>" href="<%= ctx %>/admin/dashboard?status=<%= s.name() %>"><%= s.getLabel() %> <span class="count"><%= counts.get(s) %></span></a>
            <% } %>
        </div>

        <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>Ref / Customer</th><th>Service</th><th>Schedule</th><th>Technician</th><th>Status</th><th>Cost</th><th></th></tr>
            </thead>
            <tbody>
            <% if (requests.isEmpty()) { %>
                <tr><td colspan="7" class="empty">No requests match.</td></tr>
            <% } %>
            <% for (ServiceRequest r : requests) { %>
                <tr>
                    <td>
                        <b><%= r.getRefNo() %></b><br>
                        <span class="small"><%= Html.esc(r.getCustomerName()) %> &middot; <%= Html.esc(r.getCustomerPhone()) %></span>
                    </td>
                    <td>
                        <%= r.getServiceType().getIcon() %> <%= Html.esc(r.getServiceType().getLabel()) %>
                        <% if (r.getPriority() != Priority.NORMAL) { %><br><span class="badge badge-<%= r.getPriority().name().toLowerCase() %>"><%= r.getPriority().name() %></span><% } %>
                        <div class="small muted" title="<%= Html.esc(r.getDescription()) %>"><%= Html.esc(r.getDescription().length() > 40 ? r.getDescription().substring(0, 40) + "..." : r.getDescription()) %></div>
                    </td>
                    <td class="small"><%= Html.date(r.getPreferredDate()) %><br><%= r.getTimeSlot() %></td>
                    <td>
                        <form class="mini-form" method="post" action="<%= ctx %>/admin/dashboard">
                            <input type="hidden" name="action" value="assign">
                            <input type="hidden" name="id" value="<%= r.getId() %>">
                            <select name="technicianId" onchange="this.form.submit()" aria-label="Technician for <%= r.getRefNo() %>"
                                    <%= (r.getStatus() == RequestStatus.COMPLETED || r.getStatus() == RequestStatus.CANCELLED) ? "disabled" : "" %>>
                                <option value="0">&mdash; Not assigned &mdash;</option>
                                <% for (Technician t : technicians) {
                                       boolean match = t.getSkill() == r.getServiceType();
                                       boolean sel = r.getTechnicianId() != null && r.getTechnicianId() == t.getId(); %>
                                    <option value="<%= t.getId() %>"<%= Html.selected(sel) %>>
                                        <%= match ? "&#9733; " : "" %><%= Html.esc(t.getName()) %> (<%= t.getSkill().getLabel() %><%= t.isAvailable() ? "" : ", busy" %>)
                                    </option>
                                <% } %>
                            </select>
                            <noscript><button class="btn btn-sm">Set</button></noscript>
                        </form>
                    </td>
                    <td>
                        <form class="mini-form" method="post" action="<%= ctx %>/admin/dashboard">
                            <input type="hidden" name="action" value="status">
                            <input type="hidden" name="id" value="<%= r.getId() %>">
                            <select name="status" onchange="this.form.submit()" aria-label="Status of <%= r.getRefNo() %>">
                                <% for (RequestStatus s : RequestStatus.values()) { %>
                                    <option value="<%= s.name() %>"<%= Html.selected(s == r.getStatus()) %>><%= s.getLabel() %></option>
                                <% } %>
                            </select>
                            <noscript><button class="btn btn-sm">Set</button></noscript>
                        </form>
                    </td>
                    <td><%= Html.money(r.getEstimatedCost()) %>
                        <% if (r.getRating() != null) { %><br><span class="star-text small"><%= r.getRating() %>&#9733;</span><% } %></td>
                    <td>
                        <form method="post" action="<%= ctx %>/admin/dashboard" data-confirm="Delete <%= r.getRefNo() %> permanently?">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="<%= r.getId() %>">
                            <button class="btn btn-sm btn-danger" type="submit" title="Delete">&#128465;</button>
                        </form>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
        </div>
        <p class="muted small">&#9733; marks technicians whose skill matches the service. Changing a dropdown saves immediately.</p>
    </section>

    <section class="card">
        <div class="card-head"><h2>Technicians</h2></div>
        <div class="table-wrap">
        <table class="table">
            <thead><tr><th>Name</th><th>Skill</th><th>Phone</th><th>Rating</th><th>Jobs done</th><th>Availability</th></tr></thead>
            <tbody>
            <% for (Technician t : technicians) { %>
                <tr>
                    <td><b><%= Html.esc(t.getName()) %></b></td>
                    <td><%= t.getSkill().getIcon() %> <%= t.getSkill().getLabel() %></td>
                    <td><%= Html.esc(t.getPhone()) %></td>
                    <td><span class="star-text">&#9733;</span> <%= String.format("%.1f", t.getRating()) %></td>
                    <td><%= t.getJobsDone() %></td>
                    <td>
                        <form method="post" action="<%= ctx %>/admin/dashboard" class="mini-form">
                            <input type="hidden" name="action" value="toggleTech">
                            <input type="hidden" name="id" value="<%= t.getId() %>">
                            <span class="tech-avail" style="background:<%= t.isAvailable() ? "#16a34a" : "#dc2626" %>"></span>
                            <%= t.isAvailable() ? "Available" : "Busy" %>
                            <button class="btn btn-sm" type="submit"><%= t.isAvailable() ? "Mark busy" : "Mark available" %></button>
                        </form>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
        </div>

        <h3 class="mt">Add technician</h3>
        <form method="post" action="<%= ctx %>/admin/dashboard" class="form-grid" style="grid-template-columns:2fr 1.5fr 1.5fr auto;align-items:end">
            <input type="hidden" name="action" value="addTech">
            <div class="form-row"><label for="tname">Name</label><input type="text" id="tname" name="name" required></div>
            <div class="form-row"><label for="tphone">Phone</label><input type="tel" id="tphone" name="phone" required></div>
            <div class="form-row"><label for="tskill">Skill</label>
                <select id="tskill" name="skill">
                    <% for (ServiceType s : ServiceType.values()) { %><option value="<%= s.name() %>"><%= s.getLabel() %></option><% } %>
                </select></div>
            <div class="form-row"><button class="btn btn-primary" type="submit">Add</button></div>
        </form>
    </section>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
