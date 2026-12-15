<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.safehome.util.Html" %>
<%
    @SuppressWarnings("unchecked") List<String[]> modules = (List<String[]>) request.getAttribute("modules");
    String[][] team = {
        {"Anusha S", "1SJ24CS012"},
        {"D N Harshita", "1SJ24CS025"},
        {"D Athiya Firdos", "1SJ24CS030"},
        {"Syed Imadulla", "1SJ24CS151"}
    };
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="About" />
    <jsp:param name="active" value="about" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>About SafeHome</h1>
            <p class="muted"><%= Html.esc(request.getAttribute("course")) %> &middot; <%= Html.esc(request.getAttribute("college")) %></p>
        </div>
    </div>

    <div class="grid grid-2">
        <section class="card">
            <h2>The project</h2>
            <p><b>SafeHome</b> is a smart home service management system. Customers book home services
                (electrical, plumbing, CCTV, smart locks and more), track each booking, rate technicians and
                control the smart devices in their home. Administrators assign technicians and manage
                bookings from the web admin panel.</p>
            <p class="muted small">Server started: <%= application.getAttribute("startedAt") %> &middot;
                Server: <%= Html.esc(application.getServerInfo()) %> &middot;
                Servlet API <%= application.getMajorVersion() %>.<%= application.getMinorVersion() %></p>
        </section>
        <section class="card">
            <h2>Team</h2>
            <table class="table">
                <thead><tr><th>Name</th><th>USN</th></tr></thead>
                <tbody>
                <% for (String[] m : team) { %>
                    <tr><td><%= m[0] %></td><td><code><%= m[1] %></code></td></tr>
                <% } %>
                </tbody>
            </table>
            <p class="muted small" style="margin-top:.75rem">Guide: Dr. Ajay N, Associate Professor, Dept. of CSE</p>
        </section>
    </div>

    <section class="card">
        <h2>Modules and Advanced Java concepts</h2>
        <p class="muted">This table is built at runtime by reading the custom <code>@ModuleInfo</code> annotation
            on each class with Java Reflection.</p>
        <div class="table-wrap">
        <table class="table">
            <thead><tr><th>Module</th><th>Class</th><th>Concept</th><th>Purpose</th></tr></thead>
            <tbody>
            <% for (String[] m : modules) { %>
                <tr><td><b><%= Html.esc(m[0]) %></b></td><td class="small"><code><%= Html.esc(m[1]) %></code></td>
                    <td><%= Html.esc(m[2]) %></td><td class="muted"><%= Html.esc(m[3]) %></td></tr>
            <% } %>
            </tbody>
        </table>
        </div>
    </section>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
