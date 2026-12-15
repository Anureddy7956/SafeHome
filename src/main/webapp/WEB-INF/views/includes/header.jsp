<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safehome.model.User, com.safehome.util.Html" %>
<%-- Shared page header. Included with <jsp:include> and two <jsp:param>s: title and active. --%>
<%
    String ctx = request.getContextPath();
    String pageTitle = request.getParameter("title");
    String active = request.getParameter("active");
    if (active == null) active = "";
    User me = (User) session.getAttribute("user");

    // Flash message: shown once, then removed from the session
    String flashMsg = (String) session.getAttribute("flashMsg");
    String flashType = (String) session.getAttribute("flashType");
    if (flashMsg != null) {
        session.removeAttribute("flashMsg");
        session.removeAttribute("flashType");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= pageTitle == null ? "SafeHome" : Html.esc(pageTitle) + " | SafeHome" %></title>
    <meta name="description" content="SafeHome - book trusted home services and control your smart home.">
    <script src="<%= ctx %>/js/theme-init.js"></script>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
    <link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'><text y='.9em' font-size='90'>&#127968;</text></svg>">
</head>
<body>
<header class="topbar">
    <div class="container nav">
        <a class="brand" href="<%= ctx %>/"><span class="brand-mark">&#8962;</span> SafeHome</a>
        <div class="nav-right">
        <nav class="nav-links">
        <% if (me == null) { %>
            <a href="<%= ctx %>/" class="<%= "home".equals(active) ? "active" : "" %>">Home</a>
            <a href="<%= ctx %>/#services">Services</a>
            <a href="<%= ctx %>/track">Track Booking</a>
            <a href="<%= ctx %>/about" class="<%= "about".equals(active) ? "active" : "" %>">About</a>
            <a href="<%= ctx %>/login" class="<%= "login".equals(active) ? "active" : "" %>">Login</a>
            <a href="<%= ctx %>/register" class="btn-nav">Sign up</a>
        <% } else if (me.isAdmin()) { %>
            <a href="<%= ctx %>/admin/dashboard" class="<%= "admin".equals(active) ? "active" : "" %>">Admin Panel</a>
            <a href="<%= ctx %>/admin/report">Reports</a>
            <a href="<%= ctx %>/track">Track</a>
            <a href="<%= ctx %>/about" class="<%= "about".equals(active) ? "active" : "" %>">About</a>
            <a href="<%= ctx %>/logout">Logout</a>
            <span class="nav-user">&#128100; <%= Html.esc(me.getFirstName()) %></span>
        <% } else { %>
            <a href="<%= ctx %>/app/dashboard" class="<%= "dashboard".equals(active) ? "active" : "" %>">Dashboard</a>
            <a href="<%= ctx %>/app/devices" class="<%= "devices".equals(active) ? "active" : "" %>">My Devices</a>
            <a href="<%= ctx %>/app/requests" class="<%= "requests".equals(active) ? "active" : "" %>">My Bookings</a>
            <a href="<%= ctx %>/app/profile" class="<%= "profile".equals(active) ? "active" : "" %>">Profile</a>
            <a href="<%= ctx %>/app/book" class="btn-nav">+ Book Service</a>
            <a href="<%= ctx %>/logout">Logout</a>
        <% } %>
        </nav>
        <button class="theme-toggle" type="button" aria-label="Switch dark / light mode" title="Switch dark / light mode">
            <svg class="moon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
            <svg class="sun" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41"/></svg>
        </button>
        <button class="nav-toggle" aria-label="Menu">&#9776;</button>
        </div>
    </div>
</header>
<% if (flashMsg != null) { %>
<div class="container flash-wrap">
    <div class="alert alert-<%= flashType == null ? "info" : Html.esc(flashType) %>" data-auto>
        <span><%= Html.esc(flashMsg) %></span>
        <button class="close" aria-label="Close">&times;</button>
    </div>
</div>
<% } %>
