<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safehome.model.User, com.safehome.util.Html" %>
<%-- jsp:useBean reads the "user" object that LoginServlet stored in the session --%>
<jsp:useBean id="user" class="com.safehome.model.User" scope="session" />
<%
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Profile" />
    <jsp:param name="active" value="profile" />
</jsp:include>

<main class="page">
<div class="container">
    <div class="page-head">
        <div>
            <h1>My profile</h1>
            <p class="muted">Member since <%= Html.dateTime(user.getCreatedAt()) %></p>
        </div>
    </div>

    <div class="grid grid-2">
        <section class="card">
            <h2>Personal details</h2>
            <form method="post" action="<%= ctx %>/app/profile">
                <input type="hidden" name="action" value="profile">
                <div class="form-row">
                    <label for="name">Full name</label>
                    <input type="text" id="name" name="name" required value="<jsp:getProperty name="user" property="name" />">
                </div>
                <div class="form-row">
                    <label for="email">Email (cannot be changed)</label>
                    <input type="email" id="email" value="<%= Html.esc(user.getEmail()) %>" disabled>
                </div>
                <div class="form-row">
                    <label for="phone">Mobile number</label>
                    <input type="tel" id="phone" name="phone" required value="<%= Html.esc(user.getPhone()) %>">
                </div>
                <div class="form-row">
                    <label for="address">Address</label>
                    <textarea id="address" name="address" rows="3" required><%= Html.esc(user.getAddress()) %></textarea>
                </div>
                <button class="btn btn-primary" type="submit">Save changes</button>
            </form>
        </section>

        <section class="card">
            <h2>Change password</h2>
            <form method="post" action="<%= ctx %>/app/profile">
                <input type="hidden" name="action" value="password">
                <div class="form-row">
                    <label for="current">Current password</label>
                    <input type="password" id="current" name="current" required autocomplete="current-password">
                </div>
                <div class="form-row">
                    <label for="newPassword">New password</label>
                    <input type="password" id="newPassword" name="newPassword" required minlength="6" autocomplete="new-password">
                </div>
                <div class="form-row">
                    <label for="confirm">Confirm new password</label>
                    <input type="password" id="confirm" name="confirm" required autocomplete="new-password">
                </div>
                <button class="btn btn-primary" type="submit">Update password</button>
            </form>
        </section>
    </div>
</div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
