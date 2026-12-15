package com.safehome.dao;

import com.safehome.annotation.ModuleInfo;
import com.safehome.db.DBConnection;
import com.safehome.model.Device;
import com.safehome.model.DeviceType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DAO for smart home devices. */
@ModuleInfo(name = "DeviceDAO", concept = "JDBC + Collections (LinkedHashMap grouping)",
        description = "Read and control smart devices (on/off, level) for a home")
public class DeviceDAO {

    public List<Device> findByUser(int userId) throws SQLException {
        List<Device> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM devices WHERE user_id = ? ORDER BY room, name")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Devices grouped by room: { "Bedroom" -> [AC, Lamp], "Kitchen" -> [...] } */
    public Map<String, List<Device>> findByUserGroupedByRoom(int userId) throws SQLException {
        Map<String, List<Device>> rooms = new LinkedHashMap<>();
        for (Device d : findByUser(userId)) {
            rooms.computeIfAbsent(d.getRoom(), k -> new ArrayList<>()).add(d);
        }
        return rooms;
    }

    public Device findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM devices WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Updates state. The user id check stops a user from controlling someone else's device. */
    public boolean updateState(int deviceId, int userId, boolean on, int level) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE devices SET is_on = ?, level = ?, updated_at = CURRENT_TIMESTAMP"
                   + " WHERE id = ? AND user_id = ?")) {
            ps.setBoolean(1, on);
            ps.setInt(2, level);
            ps.setInt(3, deviceId);
            ps.setInt(4, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /** "All lights off" style scene: switches every device of one type. */
    public int setAllOfType(int userId, DeviceType type, boolean on) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE devices SET is_on = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ? AND device_type = ?")) {
            ps.setBoolean(1, on);
            ps.setInt(2, userId);
            ps.setString(3, type.name());
            return ps.executeUpdate();
        }
    }

    public int add(Device d) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO devices(user_id, name, room, device_type, is_on, level) VALUES (?,?,?,?,?,?)")) {
            ps.setInt(1, d.getUserId());
            ps.setString(2, d.getName());
            ps.setString(3, d.getRoom());
            ps.setString(4, d.getType().name());
            ps.setBoolean(5, d.isOn());
            ps.setInt(6, d.getType().clamp(d.getLevel()));
            return ps.executeUpdate();
        }
    }

    public boolean delete(int deviceId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM devices WHERE id = ? AND user_id = ?")) {
            ps.setInt(1, deviceId);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public int countOn(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM devices WHERE user_id = ? AND is_on = TRUE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Device map(ResultSet rs) throws SQLException {
        Device d = new Device();
        d.setId(rs.getInt("id"));
        d.setUserId(rs.getInt("user_id"));
        d.setName(rs.getString("name"));
        d.setRoom(rs.getString("room"));
        d.setType(DeviceType.fromString(rs.getString("device_type")));
        d.setOn(rs.getBoolean("is_on"));
        d.setLevel(rs.getInt("level"));
        d.setUpdatedAt(rs.getTimestamp("updated_at"));
        return d;
    }
}
