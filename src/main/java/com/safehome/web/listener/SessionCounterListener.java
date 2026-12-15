package com.safehome.web.listener;

import com.safehome.annotation.ModuleInfo;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/** Counts active sessions (HttpSessionListener). Shown on the admin dashboard. */
@WebListener
@ModuleInfo(name = "SessionCounterListener", concept = "Listener (HttpSessionListener)",
        description = "Tracks how many users are currently online")
public class SessionCounterListener implements HttpSessionListener {

    private static final AtomicInteger ACTIVE = new AtomicInteger();

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        update(se.getSession().getServletContext(), ACTIVE.incrementAndGet());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        int n = ACTIVE.decrementAndGet();
        if (n < 0) {
            ACTIVE.set(0);
            n = 0;
        }
        update(se.getSession().getServletContext(), n);
    }

    private void update(ServletContext ctx, int value) {
        ctx.setAttribute("activeSessions", value);
    }
}
