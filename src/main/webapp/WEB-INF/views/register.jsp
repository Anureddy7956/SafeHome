<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map, java.util.HashMap, com.safehome.util.Html" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    Map<String, String> errors = (Map<String, String>) request.getAttribute("errors");
    if (errors == null) errors = new HashMap<String, String>();
%>
<%!
    // Re-fills a field after a failed submit
    private String val(javax.servlet.http.HttpServletRequest req, String name) {
        return com.safehome.util.Html.esc(req.getParameter(name));
    }
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Create account" />
    <jsp:param name="active" value="register" />
</jsp:include>

<main class="auth">
    <div class="auth-side">
        <h2>Join SafeHome</h2>
        <p>Your account comes with a ready-made smart home of 9 demo devices you can control right away.</p>
        <ul>
            <li>Passwords are stored as SHA-256 hashes</li>
            <li>Cancel any booking before work starts</li>
            <li>Emergency visits within 2 hours</li>
        </ul>
    </div>
    <div class="auth-main">
        <div class="card auth-card" style="width:min(560px,100%)">
            <h1>Create account</h1>
            <p class="muted">It takes less than a minute.</p>

            <% if (!errors.isEmpty()) { %>
                <div class="alert alert-error"><span>Please fix the highlighted fields.</span></div>
            <% } %>

            <form method="post" action="<%= ctx %>/register" novalidate>
                <div class="form-row <%= errors.containsKey("name") ? "has-error" : "" %>">
                    <label for="name">Full name</label>
                    <input type="text" id="name" name="name" required value="<%= val(request, "name") %>" autofocus>
                    <% if (errors.containsKey("name")) { %><div class="field-error"><%= errors.get("name") %></div><% } %>
                </div>
                <div class="form-grid">
                    <div class="form-row <%= errors.containsKey("email") ? "has-error" : "" %>">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required value="<%= val(request, "email") %>">
                        <% if (errors.containsKey("email")) { %><div class="field-error"><%= errors.get("email") %></div><% } %>
                    </div>
                    <div class="form-row <%= errors.containsKey("phone") ? "has-error" : "" %>">
                        <label for="phone">Mobile number</label>
                        <input type="tel" id="phone" name="phone" required placeholder="98765 43210" value="<%= val(request, "phone") %>">
                        <% if (errors.containsKey("phone")) { %><div class="field-error"><%= errors.get("phone") %></div><% } %>
                    </div>
                </div>
                <div class="form-row <%= errors.containsKey("address") ? "has-error" : "" %>">
                    <label for="address">Home address</label>
                    <textarea id="address" name="address" rows="2" required><%= val(request, "address") %></textarea>
                    <% if (errors.containsKey("address")) { %><div class="field-error"><%= errors.get("address") %></div><% } %>
                </div>
                <div class="form-grid">
                    <div class="form-row <%= errors.containsKey("password") ? "has-error" : "" %>">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required minlength="6" autocomplete="new-password">
                        <% if (errors.containsKey("password")) { %><div class="field-error"><%= errors.get("password") %></div><% } %>
                    </div>
                    <div class="form-row <%= errors.containsKey("confirm") ? "has-error" : "" %>">
                        <label for="confirm">Confirm password</label>
                        <input type="password" id="confirm" name="confirm" required autocomplete="new-password">
                        <% if (errors.containsKey("confirm")) { %><div class="field-error"><%= errors.get("confirm") %></div><% } %>
                    </div>
                </div>
                <button class="btn btn-primary btn-block btn-lg" type="submit">Create account</button>
            </form>
            <p class="muted" style="margin-top:1rem">Already registered? <a href="<%= ctx %>/login">Log in</a></p>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
