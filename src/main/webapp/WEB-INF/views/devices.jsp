<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, com.safehome.model.*, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked") Map<String, List<Device>> rooms = (Map<String, List<Device>>) request.getAttribute("rooms");
    int devicesOn = (Integer) request.getAttribute("devicesOn");
    int totalDevices = 0;
    for (List<Device> list : rooms.values()) totalDevices += list.size();
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="My Devices" />
    <jsp:param name="active" value="devices" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>My smart home</h1>
            <p class="muted"><b data-devices-on><%= devicesOn %></b> of <%= totalDevices %> devices are on, across <%= rooms.size() %> rooms.</p>
        </div>
        <div class="scenes">
            <% String[][] scenes = {{"home", "&#127968; I'm home"}, {"away", "&#128682; Away"}, {"night", "&#127769; Night"}};
               for (String[] s : scenes) { %>
                <form method="post" action="<%= ctx %>/app/devices">
                    <input type="hidden" name="action" value="scene">
                    <input type="hidden" name="scene" value="<%= s[0] %>">
                    <button class="btn" type="submit"><%= s[1] %></button>
                </form>
            <% } %>
        </div>
    </div>

    <% if (rooms.isEmpty()) { %>
        <div class="card empty">You have no devices yet. Add one below.</div>
    <% } %>

    <% for (Map.Entry<String, List<Device>> room : rooms.entrySet()) { %>
    <section class="room">
        <h3>&#128682; <%= Html.esc(room.getKey()) %> <span class="muted small">(<%= room.getValue().size() %>)</span></h3>
        <div class="devices">
        <% for (Device d : room.getValue()) {
               DeviceType t = d.getType(); %>
            <div class="device <%= d.isOn() ? "on" : "" %>" data-device="<%= d.getId() %>">
                <div class="device-top">
                    <div class="icon"><%= t.getIcon() %></div>
                    <form class="device-toggle" method="post" action="<%= ctx %>/app/devices">
                        <input type="hidden" name="action" value="toggle">
                        <input type="hidden" name="id" value="<%= d.getId() %>">
                        <button type="submit" class="switch <%= d.isOn() ? "on" : "" %>" aria-pressed="<%= d.isOn() %>"
                                title="Switch <%= Html.esc(d.getName()) %>"></button>
                    </form>
                </div>
                <div class="device-name"><%= Html.esc(d.getName()) %></div>
                <div class="device-state"><%= d.getStateText() %></div>

                <% if (t.hasLevel()) { %>
                <form class="device-level" method="post" action="<%= ctx %>/app/devices">
                    <input type="hidden" name="action" value="level">
                    <input type="hidden" name="id" value="<%= d.getId() %>">
                    <div class="lv"><span><%= t.getLevelName() %></span><span><b class="lv-value"><%= d.getLevel() %></b> <%= t.getUnit() %></span></div>
                    <input class="level-range" type="range" name="level" min="<%= t.getMin() %>" max="<%= t.getMax() %>" value="<%= t.clamp(d.getLevel()) %>"
                           aria-label="<%= t.getLevelName() %> of <%= Html.esc(d.getName()) %>">
                    <noscript><button class="btn btn-sm" type="submit">Set</button></noscript>
                </form>
                <% } %>

                <div class="device-actions">
                    <form method="post" action="<%= ctx %>/app/devices" data-confirm="Remove <%= Html.esc(d.getName()) %>?">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= d.getId() %>">
                        <button class="link-btn" type="submit">Remove</button>
                    </form>
                </div>
            </div>
        <% } %>
        </div>
    </section>
    <% } %>

    <section class="card mt">
        <h2>Add a device</h2>
        <form method="post" action="<%= ctx %>/app/devices" class="form-grid" style="grid-template-columns:2fr 1.5fr 1.5fr auto;align-items:end">
            <input type="hidden" name="action" value="add">
            <div class="form-row"><label for="dname">Device name</label><input type="text" id="dname" name="name" required placeholder="e.g. Study Lamp"></div>
            <div class="form-row"><label for="droom">Room</label><input type="text" id="droom" name="room" required placeholder="e.g. Study Room" list="roomList">
                <datalist id="roomList"><% for (String r : rooms.keySet()) { %><option value="<%= Html.esc(r) %>"><% } %></datalist></div>
            <div class="form-row"><label for="dtype">Type</label>
                <select id="dtype" name="type">
                    <% for (DeviceType t : DeviceType.values()) { %><option value="<%= t.name() %>"><%= t.getLabel() %></option><% } %>
                </select></div>
            <div class="form-row"><button class="btn btn-primary" type="submit">Add</button></div>
        </form>
    </section>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
