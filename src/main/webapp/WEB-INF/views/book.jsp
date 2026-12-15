<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.safehome.model.*, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    User me = (User) session.getAttribute("user");
    String error = (String) request.getAttribute("error");
    @SuppressWarnings("unchecked") List<String> slots = (List<String>) request.getAttribute("timeSlots");

    // Keep the user's previous choices if the form is shown again after an error
    String selType = request.getParameter("serviceType") != null ? request.getParameter("serviceType")
                   : (String) request.getAttribute("selectedType");
    String selPriority = request.getParameter("priority") == null ? "NORMAL" : request.getParameter("priority");
    String selDate = request.getParameter("preferredDate") == null ? "" : request.getParameter("preferredDate");
    String selSlot = request.getParameter("timeSlot");
    String address = request.getParameter("address") != null ? request.getParameter("address") : me.getAddress();
    String description = request.getParameter("description") == null ? "" : request.getParameter("description");
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Book a Service" />
    <jsp:param name="active" value="book" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>Book a service</h1>
            <p class="muted">Choose a service, pick a slot and we will assign the best available expert.</p>
        </div>
    </div>

    <% if (error != null) { %>
        <div class="alert alert-error"><span><%= Html.esc(error) %></span></div>
    <% } %>

    <form id="bookForm" method="post" action="<%= ctx %>/app/book" class="grid grid-main">
        <div>
            <section class="card">
                <h2>1. What do you need?</h2>
                <div class="service-pick">
                <% for (ServiceType t : ServiceType.values()) { %>
                    <div>
                        <input type="radio" id="s_<%= t.name() %>" name="serviceType" value="<%= t.name() %>"
                               data-price="<%= (long) t.getBasePrice() %>" <%= Html.checked(t.name().equals(selType)) %> required>
                        <label for="s_<%= t.name() %>">
                            <span class="s-icon"><%= t.getIcon() %></span>
                            <span class="s-name"><%= Html.esc(t.getLabel()) %></span>
                            <span class="s-price">from &#8377;<%= (long) t.getBasePrice() %></span>
                        </label>
                    </div>
                <% } %>
                </div>
            </section>

            <section class="card">
                <h2>2. When?</h2>
                <div class="form-grid">
                    <div class="form-row">
                        <label for="preferredDate">Date</label>
                        <input type="date" id="preferredDate" name="preferredDate" required
                               min="<%= request.getAttribute("minDate") %>" max="<%= request.getAttribute("maxDate") %>"
                               value="<%= Html.esc(selDate) %>">
                    </div>
                    <div class="form-row">
                        <label for="timeSlot">Time slot</label>
                        <select id="timeSlot" name="timeSlot" required>
                            <option value="">Choose a slot</option>
                            <% for (String s : slots) { %>
                                <option<%= Html.selected(s.equals(selSlot)) %>><%= s %></option>
                            <% } %>
                        </select>
                    </div>
                </div>
                <label>Priority</label>
                <div class="priority-pick">
                <% for (Priority p : Priority.values()) { %>
                    <label><input type="radio" name="priority" value="<%= p.name() %>" data-mult="<%= p.getMultiplier() %>"
                                  <%= Html.checked(p.name().equals(selPriority)) %>> <%= p.getLabel() %></label>
                <% } %>
                </div>
            </section>

            <section class="card">
                <h2>3. Details</h2>
                <div class="form-row">
                    <label for="description">Describe the problem</label>
                    <textarea id="description" name="description" required maxlength="500"
                              placeholder="e.g. Bedroom AC is not cooling and makes a noise"><%= Html.esc(description) %></textarea>
                </div>
                <div class="form-row">
                    <label for="address">Service address</label>
                    <textarea id="address" name="address" rows="2" required maxlength="255"><%= Html.esc(address) %></textarea>
                </div>
            </section>
        </div>

        <aside>
            <section class="card" style="position:sticky;top:80px">
                <h2>Summary</h2>
                <div class="estimate mb">
                    <span>Estimated cost</span>
                    <strong id="estimate">&#8377; 0</strong>
                </div>
                <p class="muted small">Final price depends on parts used. Urgent adds 25%, emergency adds 50%.
                    You can cancel free of charge until the work starts.</p>
                <button class="btn btn-primary btn-block btn-lg" type="submit">Confirm booking</button>
            </section>
        </aside>
    </form>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
