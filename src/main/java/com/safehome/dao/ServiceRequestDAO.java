package com.safehome.dao;

import com.safehome.annotation.ModuleInfo;
import com.safehome.db.DBConnection;
import com.safehome.model.Priority;
import com.safehome.model.RequestStatus;
import com.safehome.model.ServiceRequest;
import com.safehome.model.ServiceType;
import com.safehome.util.RefGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** DAO for service bookings. Statistics use EnumMap / TreeMap (Collections Framework). */
@ModuleInfo(name = "ServiceRequestDAO", concept = "JDBC + Collections (EnumMap, TreeMap)",
        description = "Create, track, assign, update and rate service bookings")
public class ServiceRequestDAO {

    private static final String SELECT =
            "SELECT r.*, u.name AS customer_name, u.phone AS customer_phone, t.name AS technician_name"
          + " FROM service_requests r"
          + " JOIN users u ON u.id = r.user_id"
          + " LEFT JOIN technicians t ON t.id = r.technician_id";

    /** Saves a new booking and returns its generated reference number. */
    public String create(ServiceRequest r) throws SQLException {
        String ref = RefGenerator.newBookingRef();
        r.setRefNo(ref);
        r.setStatus(RequestStatus.PENDING);
        r.setEstimatedCost(ServiceRequest.calculateCost(r.getServiceType(), r.getPriority()));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO service_requests(ref_no, user_id, service_type, description, address,"
                   + " preferred_date, time_slot, priority, status, estimated_cost) VALUES (?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, ref);
            ps.setInt(2, r.getUserId());
            ps.setString(3, r.getServiceType().name());
            ps.setString(4, r.getDescription());
            ps.setString(5, r.getAddress());
            ps.setDate(6, r.getPreferredDate());
            ps.setString(7, r.getTimeSlot());
            ps.setString(8, r.getPriority().name());
            ps.setString(9, r.getStatus().name());
            ps.setDouble(10, r.getEstimatedCost());
            ps.executeUpdate();
        }
        log(r.getUserId(), "Booked " + r.getServiceType().getLabel() + " (" + ref + ")");
        return ref;
    }

    public List<ServiceRequest> findByUser(int userId) throws SQLException {
        return query(SELECT + " WHERE r.user_id = ? ORDER BY r.created_at DESC, r.id DESC", userId);
    }

    public List<ServiceRequest> findAll() throws SQLException {
        return query(SELECT + " ORDER BY r.created_at DESC, r.id DESC");
    }

    public List<ServiceRequest> findByStatus(RequestStatus status) throws SQLException {
        return query(SELECT + " WHERE r.status = ? ORDER BY r.created_at DESC, r.id DESC", status.name());
    }

    public ServiceRequest findById(int id) throws SQLException {
        List<ServiceRequest> list = query(SELECT + " WHERE r.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public ServiceRequest findByRef(String ref) throws SQLException {
        List<ServiceRequest> list = query(SELECT + " WHERE UPPER(r.ref_no) = ?", ref.trim().toUpperCase());
        return list.isEmpty() ? null : list.get(0);
    }

    /** Assigning a technician automatically moves the request to ASSIGNED. */
    public boolean assignTechnician(int requestId, Integer technicianId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE service_requests SET technician_id = ?, status = ? WHERE id = ?")) {
            if (technicianId == null) {
                ps.setNull(1, Types.INTEGER);
                ps.setString(2, RequestStatus.PENDING.name());
            } else {
                ps.setInt(1, technicianId);
                ps.setString(2, RequestStatus.ASSIGNED.name());
            }
            ps.setInt(3, requestId);
            boolean ok = ps.executeUpdate() == 1;
            if (ok) {
                ServiceRequest r = findById(requestId);
                if (r != null) {
                    log(r.getUserId(), technicianId == null
                            ? "Technician removed from " + r.getRefNo()
                            : r.getTechnicianName() + " was assigned to " + r.getRefNo());
                }
            }
            return ok;
        }
    }

    public boolean updateStatus(int requestId, RequestStatus status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE service_requests SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, requestId);
            boolean ok = ps.executeUpdate() == 1;
            if (ok) {
                ServiceRequest r = findById(requestId);
                if (r != null) log(r.getUserId(), r.getRefNo() + " is now " + status.getLabel());
            }
            return ok;
        }
    }

    /** Customer cancels their own request (only while PENDING or ASSIGNED). */
    public boolean cancel(int requestId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE service_requests SET status = 'CANCELLED'"
                   + " WHERE id = ? AND user_id = ? AND status IN ('PENDING','ASSIGNED')")) {
            ps.setInt(1, requestId);
            ps.setInt(2, userId);
            boolean ok = ps.executeUpdate() == 1;
            if (ok) log(userId, "Cancelled booking #" + requestId);
            return ok;
        }
    }

    /** Customer rates a completed job (1 - 5 stars). */
    public boolean rate(int requestId, int userId, int stars, String feedback) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE service_requests SET rating = ?, feedback = ?"
                   + " WHERE id = ? AND user_id = ? AND status = 'COMPLETED'")) {
            ps.setInt(1, Math.max(1, Math.min(5, stars)));
            ps.setString(2, feedback);
            ps.setInt(3, requestId);
            ps.setInt(4, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int requestId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM service_requests WHERE id = ?")) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Number of requests in each status. EnumMap keeps the enum's natural order. */
    public Map<RequestStatus, Integer> countByStatus(Integer userId) throws SQLException {
        Map<RequestStatus, Integer> map = new EnumMap<>(RequestStatus.class);
        for (RequestStatus s : RequestStatus.values()) map.put(s, 0);
        String sql = "SELECT status, COUNT(*) FROM service_requests"
                + (userId == null ? "" : " WHERE user_id = ?") + " GROUP BY status";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RequestStatus s = RequestStatus.fromString(rs.getString(1));
                    if (s != null) map.put(s, rs.getInt(2));
                }
            }
        }
        return map;
    }

    /** Bookings per service, sorted alphabetically by label (TreeMap). */
    public Map<String, Integer> countByService() throws SQLException {
        Map<String, Integer> map = new TreeMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT service_type, COUNT(*) FROM service_requests GROUP BY service_type");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ServiceType t = ServiceType.fromString(rs.getString(1));
                map.put(t == null ? rs.getString(1) : t.getLabel(), rs.getInt(2));
            }
        }
        return map;
    }

    public double totalRevenue() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COALESCE(SUM(estimated_cost), 0) FROM service_requests WHERE status = 'COMPLETED'");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public double averageRating() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COALESCE(AVG(rating), 0) FROM service_requests WHERE rating IS NOT NULL");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    // ------------------------------------------------------------------ helpers

    private void log(int userId, String message) {
        try {
            new ActivityDAO().log(userId, message);
        } catch (SQLException ignored) {
            // logging must never break the main operation
        }
    }

    private List<ServiceRequest> query(String sql, Object... params) throws SQLException {
        List<ServiceRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    private ServiceRequest map(ResultSet rs) throws SQLException {
        ServiceRequest r = new ServiceRequest();
        r.setId(rs.getInt("id"));
        r.setRefNo(rs.getString("ref_no"));
        r.setUserId(rs.getInt("user_id"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setCustomerPhone(rs.getString("customer_phone"));
        r.setServiceType(ServiceType.fromString(rs.getString("service_type")));
        r.setDescription(rs.getString("description"));
        r.setAddress(rs.getString("address"));
        r.setPreferredDate(rs.getDate("preferred_date"));
        r.setTimeSlot(rs.getString("time_slot"));
        r.setPriority(Priority.fromString(rs.getString("priority")));
        r.setStatus(RequestStatus.fromString(rs.getString("status")));
        int techId = rs.getInt("technician_id");
        r.setTechnicianId(rs.wasNull() ? null : techId);          // autoboxing int -> Integer
        r.setTechnicianName(rs.getString("technician_name"));
        r.setEstimatedCost(rs.getDouble("estimated_cost"));
        int rating = rs.getInt("rating");
        r.setRating(rs.wasNull() ? null : rating);
        r.setFeedback(rs.getString("feedback"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }
}
