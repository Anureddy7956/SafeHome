package com.safehome.dao;

import com.safehome.annotation.ModuleInfo;
import com.safehome.db.DBConnection;
import com.safehome.model.ServiceType;
import com.safehome.model.Technician;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** DAO for technicians, plus Collections examples (sort, Comparator, Iterator). */
@ModuleInfo(name = "TechnicianDAO", concept = "JDBC + Collections (Comparable, Comparator, Iterator)",
        description = "CRUD for technicians and best-match selection")
public class TechnicianDAO {

    private static final String SELECT =
            "SELECT t.*, (SELECT COUNT(*) FROM service_requests r"
          + " WHERE r.technician_id = t.id AND r.status = 'COMPLETED') AS jobs_done"
          + " FROM technicians t";

    public List<Technician> findAll() throws SQLException {
        List<Technician> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY t.name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Technician findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE t.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Available technicians who have the required skill, best rated first. */
    public List<Technician> findAvailableBySkill(ServiceType skill) throws SQLException {
        List<Technician> all = findAll();
        Iterator<Technician> it = all.iterator();
        while (it.hasNext()) {                       // remove while iterating -> Iterator
            Technician t = it.next();
            if (!t.isAvailable() || t.getSkill() != skill) {
                it.remove();
            }
        }
        Collections.sort(all);                       // uses Technician.compareTo (rating desc)
        return all;
    }

    /** All technicians sorted by a custom Comparator: available first, then by rating. */
    public List<Technician> findAllRanked() throws SQLException {
        List<Technician> all = findAll();
        all.sort(Comparator.comparing(Technician::isAvailable).reversed()
                .thenComparing(Comparator.comparingDouble(Technician::getRating).reversed()));
        return all;
    }

    public int add(Technician t) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO technicians(name, phone, skill, rating, available) VALUES (?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getPhone());
            ps.setString(3, t.getSkill().name());
            ps.setDouble(4, t.getRating());
            ps.setBoolean(5, t.isAvailable());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                t.setId(keys.getInt(1));
                return t.getId();
            }
        }
    }

    public boolean update(Technician t) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE technicians SET name = ?, phone = ?, skill = ?, rating = ?, available = ? WHERE id = ?")) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getPhone());
            ps.setString(3, t.getSkill().name());
            ps.setDouble(4, t.getRating());
            ps.setBoolean(5, t.isAvailable());
            ps.setInt(6, t.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean setAvailable(int id, boolean available) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE technicians SET available = ? WHERE id = ?")) {
            ps.setBoolean(1, available);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM technicians WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Technician map(ResultSet rs) throws SQLException {
        Technician t = new Technician();
        t.setId(rs.getInt("id"));
        t.setName(rs.getString("name"));
        t.setPhone(rs.getString("phone"));
        t.setSkill(ServiceType.fromString(rs.getString("skill")));
        t.setRating(rs.getDouble("rating"));
        t.setAvailable(rs.getBoolean("available"));
        t.setJobsDone(rs.getInt("jobs_done"));
        return t;
    }
}
