<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, com.safehome.model.*, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    User me = (User) session.getAttribute("user");
    @SuppressWarnings("unchecked") List<ServiceRequest> requests = (List<ServiceRequest>) request.getAttribute("requests");
    @SuppressWarnings("unchecked") List<Device> devices = (List<Device>) request.getAttribute("devices");
    @SuppressWarnings("unchecked") List<ActivityLog> activity = (List<ActivityLog>) request.getAttribute("activity");
    @SuppressWarnings("unchecked") Map<RequestStatus, Integer> counts = (Map<RequestStatus, Integer>) request.getAttribute("statusCounts");
    int total = (Integer) request.getAttribute("totalRequests");      // auto-unboxing
    int devicesOn = (Integer) request.getAttribute("devicesOn");
    int active = counts.get(RequestStatus.PENDING) + counts.get(RequestStatus.ASSIGNED) + counts.get(RequestStatus.IN_PROGRESS);

    int hour = java.time.LocalTime.now().getHour();
    String greeting = hour < 12 ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Dashboard" />
    <jsp:param name="active" value="dashboard" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1><%= greeting %>, <%= Html.esc(me.getFirstName()) %> &#128075;</h1>
            <p class="muted"><%= Html.esc(me.getAddress()) %></p>
        </div>
        <a class="btn btn-primary" href="<%= ctx %>/app/book">+ Book a service</a>
    </div>

    <div class="stats">
        <div class="stat"><div class="stat-num"><%= total %></div><div class="stat-label">Total bookings</div></div>
        <div class="stat amber"><div class="stat-num"><%= active %></div><div class="stat-label">Active bookings</div></div>
        <div class="stat green"><div class="stat-num"><%= counts.get(RequestStatus.COMPLETED) %></div><div class="stat-label">Completed</div></div>
        <div class="stat blue"><div class="stat-num"><span data-devices-on><%= devicesOn %></span> / <%= devices.size() %></div><div class="stat-label">Devices on</div></div>
    </div>

    <div class="grid grid-main">
        <div>
            <section class="card">
                <div class="card-head">
                    <h2>Quick controls</h2>
                    <a href="<%= ctx %>/app/devices" class="small">All devices &rarr;</a>
                </div>
                <div class="scenes mb">
                    <% String[][] scenes = {{"home", "&#127968; I'm home"}, {"away", "&#128682; Away mode"}, {"night", "&#127769; Night mode"}};
                       for (String[] s : scenes) { %>
                        <form method="post" action="<%= ctx %>/app/devices">
                            <input type="hidden" name="action" value="scene">
                            <input type="hidden" name="scene" value="<%= s[0] %>">
                            <button class="btn btn-sm" type="submit"><%= s[1] %></button>
                        </form>
                    <% } %>
                </div>
                <div class="mini-devices">
                <% for (Device d : devices) { %>
                    <div class="mini-device <%= d.isOn() ? "on" : "" %>" data-device="<%= d.getId() %>">
                        <span><%= d.getType().getIcon() %> <%= Html.esc(d.getName()) %></span>
                        <form class="device-toggle" method="post" action="<%= ctx %>/app/devices">
                            <input type="hidden" name="action" value="toggle">
                            <input type="hidden" name="id" value="<%= d.getId() %>">
                            <button type="submit" class="switch <%= d.isOn() ? "on" : "" %>" aria-pressed="<%= d.isOn() %>"
                                    title="Turn <%= Html.esc(d.getName()) %> on/off"></button>
                        </form>
                    </div>
                <% } %>
                </div>
            </section>

            <section class="card">
                <div class="card-head">
                    <h2>Recent bookings</h2>
                    <a href="<%= ctx %>/app/requests" class="small">View all &rarr;</a>
                </div>
                <% if (requests.isEmpty()) { %>
                    <div class="empty">No bookings yet. <a href="<%= ctx %>/app/book">Book your first service</a>.</div>
                <% } else { %>
                <div class="table-wrap">
                <table class="table">
                    <thead><tr><th>Ref</th><th>Service</th><th>Date</th><th>Technician</th><th>Status</th></tr></thead>
                    <tbody>
                    <% for (ServiceRequest r : requests) { %>
                        <tr>
                            <td><a href="<%= ctx %>/track?ref=<%= r.getRefNo() %>"><%= r.getRefNo() %></a></td>
                            <td><%= r.getServiceType().getIcon() %> <%= Html.esc(r.getServiceType().getLabel()) %></td>
                            <td><%= Html.date(r.getPreferredDate()) %></td>
                            <td><%= r.getTechnicianName() == null ? "<span class='muted'>Not assigned</span>" : Html.esc(r.getTechnicianName()) %></td>
                            <td><span class="badge <%= r.getStatus().getCssClass() %>"><%= r.getStatus().getLabel() %></span></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
                </div>
                <% } %>
            </section>
        </div>

        <aside>
            <section class="card">
                <h2>Recent activity</h2>
                <% if (activity.isEmpty()) { %>
                    <p class="muted">Nothing yet.</p>
                <% } else { %>
                <ul class="activity">
                    <% for (ActivityLog a : activity) { %>
                        <li><%= Html.esc(a.getMessage()) %><time><%= Html.dateTime(a.getCreatedAt()) %></time></li>
                    <% } %>
                </ul>
                <% } %>
            </section>
            <section class="card">
                <h2>Need help fast?</h2>
                <p class="muted">Emergency visits arrive within 2 hours.</p>
                <a class="btn btn-accent btn-block" href="<%= ctx %>/app/book?type=ELECTRICAL">&#9889; Emergency booking</a>
            </section>
        </aside>
    </div>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
