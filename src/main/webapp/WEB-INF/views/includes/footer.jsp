<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Shared footer. Reads context-params from web.xml through the "application" implicit object. --%>
<footer class="footer">
    <div class="container">
        <div>&copy; <%= java.time.Year.now() %> SafeHome &middot; Smart Home Service Management System</div>
        <div>Support: <%= application.getInitParameter("supportPhone") %> &middot;
            <a href="mailto:<%= application.getInitParameter("supportEmail") %>"><%= application.getInitParameter("supportEmail") %></a>
            &middot; <a href="<%= request.getContextPath() %>/about">About the project</a></div>
    </div>
</footer>
<script src="<%= request.getContextPath() %>/js/app.js"></script>
</body>
</html>
