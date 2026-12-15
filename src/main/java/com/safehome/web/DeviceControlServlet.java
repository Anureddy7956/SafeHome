package com.safehome.web;

import com.safehome.annotation.ModuleInfo;
import com.safehome.dao.ActivityDAO;
import com.safehome.dao.DeviceDAO;
import com.safehome.model.Device;
import com.safehome.model.DeviceType;
import com.safehome.model.User;
import com.safehome.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

/**
 * Smart device control panel. Works two ways:
 *  - normal form POST  -> redirect back to the page
 *  - AJAX (fetch) POST -> small JSON reply, page updates without reloading
 */
@WebServlet(name = "DeviceControlServlet", urlPatterns = "/app/devices")
@ModuleInfo(name = "DeviceControlServlet", concept = "Servlet (AJAX/JSON response, content type)",
        description = "Turns devices on/off, sets levels, runs scenes, adds/removes devices")
public class DeviceControlServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final DeviceDAO deviceDAO = new DeviceDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        try {
            req.setAttribute("rooms", deviceDAO.findByUserGroupedByRoom(user.getId()));
            req.setAttribute("devicesOn", deviceDAO.countOn(user.getId()));
            req.setAttribute("deviceTypes", DeviceType.values());
            forward(req, res, "devices.jsp");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = currentUser(req);
        boolean ajax = "fetch".equals(req.getHeader("X-Requested-With"));
        String action = req.getParameter("action");
        String message;
        boolean ok = true;

        try {
            if ("scene".equals(action)) {
                message = runScene(user, req.getParameter("scene"));
            } else if ("add".equals(action)) {
                message = addDevice(user, req);
                ok = message.startsWith("Added");
            } else if ("delete".equals(action)) {
                int id = intParam(req, "id", -1);
                ok = deviceDAO.delete(id, user.getId());
                message = ok ? "Device removed." : "Device not found.";
            } else {
                int id = intParam(req, "id", -1);
                Device d = deviceDAO.findById(id);
                if (d == null || d.getUserId() != user.getId()) {
                    res.sendError(HttpServletResponse.SC_NOT_FOUND, "Device not found");
                    return;
                }
                boolean on = d.isOn();
                int level = d.getLevel();
                if ("toggle".equals(action)) {
                    on = !on;
                } else if ("level".equals(action)) {
                    level = d.getType().clamp(intParam(req, "level", level));
                    on = true;
                }
                deviceDAO.updateState(id, user.getId(), on, level);
                d.setOn(on);
                d.setLevel(level);
                message = d.getName() + " is now " + d.getStateText()
                        + (d.getType().hasLevel() && on ? " (" + d.getType().getLevelName() + " " + level + ")" : "");
                activityDAO.log(user.getId(), message);

                if (ajax) {
                    writeJson(res, true, message, d, deviceDAO.countOn(user.getId()));
                    return;
                }
            }
            if (ajax) {
                writeJson(res, ok, message, null, deviceDAO.countOn(user.getId()));
                return;
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        flash(req, message, ok ? "success" : "error");
        redirect(req, res, "/app/devices");
    }

    private String runScene(User user, String scene) throws SQLException {
        String msg;
        if ("away".equals(scene)) {
            deviceDAO.setAllOfType(user.getId(), DeviceType.LIGHT, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.FAN, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.AC, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.PLUG, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.GEYSER, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.DOOR_LOCK, true);
            deviceDAO.setAllOfType(user.getId(), DeviceType.CAMERA, true);
            msg = "Away mode: everything off, doors locked, cameras recording.";
        } else if ("night".equals(scene)) {
            deviceDAO.setAllOfType(user.getId(), DeviceType.LIGHT, false);
            deviceDAO.setAllOfType(user.getId(), DeviceType.DOOR_LOCK, true);
            deviceDAO.setAllOfType(user.getId(), DeviceType.CAMERA, true);
            msg = "Night mode: lights off, doors locked, cameras on.";
        } else if ("home".equals(scene)) {
            deviceDAO.setAllOfType(user.getId(), DeviceType.LIGHT, true);
            deviceDAO.setAllOfType(user.getId(), DeviceType.FAN, true);
            deviceDAO.setAllOfType(user.getId(), DeviceType.DOOR_LOCK, false);
            msg = "Welcome home: lights and fans on, door unlocked.";
        } else {
            return "Unknown scene.";
        }
        activityDAO.log(user.getId(), msg);
        return msg;
    }

    private String addDevice(User user, HttpServletRequest req) throws SQLException {
        String name = ValidationUtil.clean(req.getParameter("name"), 60);
        String room = ValidationUtil.toTitleCase(ValidationUtil.clean(req.getParameter("room"), 40));
        DeviceType type = DeviceType.fromString(req.getParameter("type"));
        if (name.length() < 2 || room.length() < 2 || type == null) {
            return "Please enter a device name, room and type.";
        }
        Device d = new Device(user.getId(), name, room, type, false, type.getMin());
        deviceDAO.add(d);
        activityDAO.log(user.getId(), "Added new device: " + name + " in " + room);
        return "Added " + name + " to " + room + ".";
    }

    /** Builds JSON by hand with StringBuilder (no external library needed). */
    private void writeJson(HttpServletResponse res, boolean ok, String message, Device d, int devicesOn)
            throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"ok\":").append(ok);
        sb.append(",\"message\":\"").append(jsonEscape(message)).append('"');
        sb.append(",\"devicesOn\":").append(devicesOn);
        if (d != null) {
            sb.append(",\"device\":{\"id\":").append(d.getId())
              .append(",\"on\":").append(d.isOn())
              .append(",\"level\":").append(d.getLevel())
              .append(",\"state\":\"").append(jsonEscape(d.getStateText())).append("\"}");
        }
        sb.append('}');
        try (PrintWriter out = res.getWriter()) {
            out.print(sb);
        }
    }

    static String jsonEscape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
