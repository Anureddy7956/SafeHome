<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String email = (String) request.getAttribute("rememberedEmail");
    String next = request.getParameter("next");
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Login" />
    <jsp:param name="active" value="login" />
</jsp:include>

<main class="auth">
    <div class="auth-side">
        <h2>Welcome back</h2>
        <p>Log in to manage your home in one place.</p>
        <ul>
            <li>Book and track home services</li>
            <li>Control lights, AC, locks and cameras</li>
            <li>Rate technicians after every job</li>
        </ul>
    </div>
    <div class="auth-main">
        <div class="card auth-card">
            <h1>Login</h1>
            <p class="muted">Customers and administrators use the same login.</p>

            <% if (error != null) { %>
                <div class="alert alert-error"><span><%= Html.esc(error) %></span></div>
            <% } %>

            <form method="post" action="<%= ctx %>/login" novalidate>
                <% if (next != null) { %><input type="hidden" name="next" value="<%= Html.esc(next) %>"><% } %>
                <div class="form-row">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" required autocomplete="username"
                           value="<%= Html.esc(email) %>" <%= (email == null || email.isEmpty()) ? "autofocus" : "" %>>
                </div>
                <div class="form-row">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" required autocomplete="current-password"
                           <%= (email != null && !email.isEmpty()) ? "autofocus" : "" %>>
                </div>
                <div class="form-row">
                    <label class="check"><input type="checkbox" name="remember" <%= (email != null && !email.isEmpty()) ? "checked" : "" %>> Remember my email (cookie)</label>
                </div>
                <button class="btn btn-primary btn-block btn-lg" type="submit">Login</button>
            </form>

            <p class="muted" style="margin-top:1rem">New here? <a href="<%= ctx %>/register">Create an account</a></p>
            <div class="demo-box">
                <b>Demo accounts</b><br>
                Customer: <code>demo@safehome.com</code> / <code>demo123</code><br>
                Admin: <code>admin@safehome.com</code> / <code>admin123</code>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
