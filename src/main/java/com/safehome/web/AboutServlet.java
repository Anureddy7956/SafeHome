package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.web.listener.AppContextListener;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebInitParam;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Project information page. Demonstrates servlet init parameters (ServletConfig)
 * and reading annotations through reflection.
 */
@WebServlet(name = "AboutServlet", urlPatterns = "/about",
        initParams = {
            @WebInitParam(name = "college", value = "SJC Institute of Technology, Chickballapur"),
            @WebInitParam(name = "course", value = "Advanced Java Programming (BCS525C)")
        })
@ModuleInfo(name = "AboutServlet", concept = "Servlet (ServletConfig init-params, Reflection)",
        description = "Shows the team, the course and every module's @ModuleInfo annotation")
public class AboutServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("college", getServletConfig().getInitParameter("college"));
        req.setAttribute("course", getServletConfig().getInitParameter("course"));
        req.setAttribute("modules", AppContextListener.describeModules());
        forward(req, res, "about.jsp");
    }
}
