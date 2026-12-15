package com.safehome.web.listener;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ActivityDAO;
import com.safehome.dao.DeviceDAO;
import com.safehome.dao.ServiceRequestDAO;
import com.safehome.dao.TechnicianDAO;
import com.safehome.dao.UserDAO;
import com.safehome.db.DBConnection;
import com.safehome.db.DatabaseInitializer;
import com.safehome.web.AboutServlet;
import com.safehome.web.AdminServlet;
import com.safehome.web.ApiStatsServlet;
import com.safehome.web.BookServiceServlet;
import com.safehome.web.DashboardServlet;
import com.safehome.web.DeviceControlServlet;
import com.safehome.web.LoginServlet;
import com.safehome.web.LogoutServlet;
import com.safehome.web.MyRequestsServlet;
import com.safehome.web.ProfileServlet;
import com.safehome.web.RegisterServlet;
import com.safehome.web.ReportServlet;
import com.safehome.web.TrackServlet;
import com.safehome.web.filter.AuthFilter;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Runs once when the web application starts (ServletContextListener).
 * Creates the database tables and stores application-wide data in the ServletContext.
 */
@WebListener
@ModuleInfo(name = "AppContextListener", concept = "Listener (ServletContextListener)",
        description = "Initialises the database and application attributes at start-up")
public class AppContextListener implements ServletContextListener {

    /** Every class we want to describe on the About page. */
    private static final List<Class<?>> MODULES = Collections.unmodifiableList(Arrays.asList(
            LoginServlet.class, RegisterServlet.class, LogoutServlet.class, DashboardServlet.class,
            BookServiceServlet.class, MyRequestsServlet.class, DeviceControlServlet.class,
            ProfileServlet.class, TrackServlet.class, AdminServlet.class, ReportServlet.class,
            ApiStatsServlet.class, AboutServlet.class, AuthFilter.class, AppContextListener.class,
            SessionCounterListener.class, DBConnection.class, DatabaseInitializer.class,
            UserDAO.class, ServiceRequestDAO.class, TechnicianDAO.class, DeviceDAO.class, ActivityDAO.class));

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        DatabaseInitializer.initialize();

        ctx.setAttribute("appName", "SafeHome");
        ctx.setAttribute("startedAt", new Date());
        ctx.setAttribute("activeSessions", 0);
        ctx.setAttribute("modules", MODULES);
        ctx.log("SafeHome started. Database: " + DBConnection.getUrl());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().log("SafeHome stopped.");
    }

    /** Reads @ModuleInfo from each class using reflection. */
    public static List<String[]> describeModules() {
        List<String[]> rows = new ArrayList<>();
        for (Class<?> c : MODULES) {
            ModuleInfo info = c.getAnnotation(ModuleInfo.class);
            if (info != null) {
                rows.add(new String[] {info.name(), c.getName(), info.concept(), info.description()});
            }
        }
        return rows;
    }
}
