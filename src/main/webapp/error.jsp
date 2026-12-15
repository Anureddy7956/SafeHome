<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ page import="com.safehome.util.Html" %>
<%
    Integer code = (Integer) request.getAttribute("javax.servlet.error.status_code");
    if (code == null) code = 500;
    String title;
    String text;
    switch (code) {
        case 404: title = "Page not found"; text = "The page you are looking for does not exist."; break;
        case 403: title = "Access denied"; text = "You do not have permission to open this page."; break;
        default:  title = "Something went wrong"; text = "An unexpected error occurred. Please try again.";
    }
    // "exception" is an implicit object available only in error pages
    String detail = exception == null ? null : exception.getMessage();
%>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="title" value="Error" />
</jsp:include>

<main class="page">
    <div class="container narrow">
        <section class="card" style="text-align:center;padding:3rem 1.5rem">
            <div style="font-size:3.5rem;font-weight:800;color:var(--primary)"><%= code %></div>
            <h1><%= title %></h1>
            <p class="muted"><%= text %></p>
            <% if (detail != null) { %><p class="small muted"><code><%= Html.esc(detail) %></code></p><% } %>
            <a class="btn btn-primary" href="<%= request.getContextPath() %>/">Go to home page</a>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
