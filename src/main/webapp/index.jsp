<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safehome.model.ServiceType, com.safehome.model.User, com.safehome.util.Html" %>
<%!
    // JSP declaration: a helper method available to this page
    private String rupees(double amount) {
        return "&#8377;" + String.format("%,d", (long) amount);
    }
%>
<%
    String ctx = request.getContextPath();
    User me = (User) session.getAttribute("user");
    String bookUrl = me == null ? ctx + "/register" : ctx + "/app/book";
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Smart Home Services" />
    <jsp:param name="active" value="home" />
</jsp:include>

<main>
    <section class="hero">
        <div class="container hero-grid">
            <div>
                <span class="eyebrow"><span class="dot"></span> Verified experts available today</span>
                <h1>Your home, <span class="grad-text">safe &amp; smart.</span></h1>
                <p class="lead">Book verified electricians, plumbers, CCTV and smart-lock experts in minutes,
                    track every job live, and control your smart devices from one place.</p>
                <div class="cta">
                    <a class="btn btn-accent btn-lg" href="<%= bookUrl %>">Book a service</a>
                    <a class="btn btn-ghost btn-lg" href="<%= ctx %>/track">Track a booking</a>
                </div>
                <div class="trust">
                    <div><b><%= ServiceType.values().length %>+</b>home services</div>
                    <div><b>4.6&#9733;</b>average rating</div>
                    <div><b>2 hrs</b>emergency visits</div>
                </div>
            </div>
            <div class="hero-panel" aria-label="Smart home preview">
                <div class="row"><span>&#128161; Living Room Light</span><span class="pill-on">ON &middot; 70%</span></div>
                <div class="row"><span>&#10052; Bedroom AC</span><span class="pill-off">OFF</span></div>
                <div class="row"><span>&#128274; Main Door Lock</span><span class="pill-on">LOCKED</span></div>
                <div class="row"><span>&#128249; Front Door Camera</span><span class="pill-on">RECORDING</span></div>
                <div class="row"><span>&#128703; Water Heater</span><span class="pill-off">OFF</span></div>
            </div>
        </div>
    </section>

    <section class="section" id="services">
        <div class="container">
            <div class="section-title">
                <h2>Services we offer</h2>
                <p class="muted">Every price below is the starting rate. Urgent and emergency visits cost a little more.</p>
            </div>
            <div class="services">
            <%-- Scriptlet loop over the ServiceType enum --%>
            <% for (ServiceType t : ServiceType.values()) { %>
                <div class="service-card">
                    <div class="icon"><%= t.getIcon() %></div>
                    <h3><%= Html.esc(t.getLabel()) %></h3>
                    <p><%= Html.esc(t.getDescription()) %></p>
                    <div class="price">
                        <span>From <b><%= rupees(t.getBasePrice()) %></b></span>
                        <a class="btn btn-sm" href="<%= me == null ? ctx + "/register" : ctx + "/app/book?type=" + t.name() %>">Book</a>
                    </div>
                </div>
            <% } %>
            </div>
        </div>
    </section>

    <section class="section band">
        <div class="container">
            <div class="section-title"><h2>Why SafeHome?</h2></div>
            <div class="features">
                <div class="feature"><div class="icon">&#9989;</div><h3>Verified experts</h3><p class="muted">Background-checked, rated technicians.</p></div>
                <div class="feature"><div class="icon">&#128205;</div><h3>Live tracking</h3><p class="muted">Follow your booking from request to completion.</p></div>
                <div class="feature"><div class="icon">&#127968;</div><h3>Smart control</h3><p class="muted">Lights, AC, locks and cameras in one dashboard.</p></div>
                <div class="feature"><div class="icon">&#128176;</div><h3>Clear pricing</h3><p class="muted">See the estimate before you confirm.</p></div>
            </div>
        </div>
    </section>

    <section class="section">
        <div class="container">
            <div class="section-title"><h2>How it works</h2></div>
            <div class="steps">
                <div class="step"><h3>Choose a service</h3><p class="muted">Pick the service, date and a time slot that suits you.</p></div>
                <div class="step"><h3>We assign an expert</h3><p class="muted">The best-rated available technician is assigned to your job.</p></div>
                <div class="step"><h3>Relax &amp; rate</h3><p class="muted">Track the job, then rate the service when it is done.</p></div>
            </div>
            <p class="muted small" style="text-align:center;margin-top:2rem">
                Try it now &mdash; customer: <code>demo@safehome.com</code> / <code>demo123</code>,
                admin: <code>admin@safehome.com</code> / <code>admin123</code>
            </p>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
