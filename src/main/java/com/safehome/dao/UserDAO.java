package com.safehome.dao;

import com.safehome.annotation.ModuleInfo;
import com.safehome.db.DBConnection;
import com.safehome.db.DatabaseInitializer;
import com.safehome.model.User;
import com.safehome.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Data Access Object for the users table (JDBC PreparedStatement + ResultSet). */
@ModuleInfo(name = "UserDAO", concept = "JDBC (PreparedStatement, ResultSet, Transactions)",
        description = "Register, authenticate, list and update users")
public class UserDAO {

    /**
     * Registers a customer and creates their default smart devices in ONE transaction.
     * @return the new user id
     */
    public int register(User u, String plainPassword) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO users(name, email, phone, address, password_hash, role) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getName());
                    ps.setString(2, u.getEmail().toLowerCase());
                    ps.setString(3, u.getPhone());
                    ps.setString(4, u.getAddress());
                    ps.setString(5, PasswordUtil.hash(plainPassword));
                    ps.setString(6, u.getRole() == null ? User.ROLE_CUSTOMER : u.getRole());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getInt(1);
                    }
                }
                if (!User.ROLE_ADMIN.equals(u.getRole())) {
                    DatabaseInitializer.insertDevices(con, id);
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO activity_log(user_id, message) VALUES (?, ?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, "Account created. 9 smart devices were added to your home.");
                    ps.executeUpdate();
                }
                con.commit();
                u.setId(id);
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM users WHERE LOWER(email) = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Returns the user when email + password are correct, otherwise null. */
    public User authenticate(String email, String password) throws SQLException {
        User u = findByEmail(email);
        if (u != null && PasswordUtil.matches(password, u.getPasswordHash())) {
            return u;
        }
        return null;
    }

    public User findByEmail(String email) throws SQLException {
        if (email == null) return null;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE LOWER(email) = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public User findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<User> findAllCustomers() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM users WHERE role = ? ORDER BY name")) {
            ps.setString(1, User.ROLE_CUSTOMER);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public boolean updateProfile(User u) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE users SET name = ?, phone = ?, address = ? WHERE id = ?")) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getPhone());
            ps.setString(3, u.getAddress());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean changePassword(int userId, String newPassword) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public int countCustomers() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM users WHERE role = ?")) {
            ps.setString(1, User.ROLE_CUSTOMER);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
