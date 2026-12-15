package com.safehome.dao;

import com.safehome.annotation.ModuleInfo;
import com.safehome.db.DBConnection;
import com.safehome.model.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

/** Activity history ("Bedroom AC turned ON"). */
@ModuleInfo(name = "ActivityDAO", concept = "JDBC + LinkedList",
        description = "Records and lists recent user activity")
public class ActivityDAO {

    public void log(int userId, String message) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO activity_log(user_id, message) VALUES (?, ?)")) {
            ps.setInt(1, userId);
            ps.setString(2, message.length() > 250 ? message.substring(0, 250) : message);
            ps.executeUpdate();
        }
    }

    public List<ActivityLog> recent(int userId, int limit) throws SQLException {
        LinkedList<ActivityLog> list = new LinkedList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM activity_log WHERE user_id = ? ORDER BY created_at DESC, id DESC")) {
            ps.setInt(1, userId);
            ps.setMaxRows(limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ActivityLog a = new ActivityLog();
                    a.setId(rs.getInt("id"));
                    a.setUserId(rs.getInt("user_id"));
                    a.setMessage(rs.getString("message"));
                    a.setCreatedAt(rs.getTimestamp("created_at"));
                    list.addLast(a);
                }
            }
        }
        return list;
    }
}
