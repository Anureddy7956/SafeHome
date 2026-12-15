package com.safehome.db;

import com.safehome.annotation.ModuleInfo;
import com.safehome.model.DeviceType;
import com.safehome.model.Priority;
import com.safehome.model.RequestStatus;
import com.safehome.model.ServiceRequest;
import com.safehome.model.ServiceType;
import com.safehome.model.User;
import com.safehome.util.PasswordUtil;
import com.safehome.util.RefGenerator;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Creates the tables on first run and inserts demo data, so the project works
 * immediately after "mvn jetty:run" without any manual SQL.
 */
@ModuleInfo(name = "DatabaseInitializer", concept = "JDBC (DDL + Batch + Transaction)",
        description = "Creates tables and seeds demo users, technicians, devices and bookings")
public final class DatabaseInitializer {

    private static boolean done = false;

    private DatabaseInitializer() { }

    private static final String[] DDL = {
        "CREATE TABLE IF NOT EXISTS users ("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " name VARCHAR(80) NOT NULL,"
            + " email VARCHAR(120) NOT NULL UNIQUE,"
            + " phone VARCHAR(15),"
            + " address VARCHAR(255),"
            + " password_hash VARCHAR(64) NOT NULL,"
            + " role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',"
            + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

        "CREATE TABLE IF NOT EXISTS technicians ("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " name VARCHAR(80) NOT NULL,"
            + " phone VARCHAR(15),"
            + " skill VARCHAR(30) NOT NULL,"
            + " rating DOUBLE DEFAULT 4.0,"
            + " available BOOLEAN DEFAULT TRUE)",

        "CREATE TABLE IF NOT EXISTS service_requests ("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " ref_no VARCHAR(20) NOT NULL UNIQUE,"
            + " user_id INT NOT NULL,"
            + " service_type VARCHAR(30) NOT NULL,"
            + " description VARCHAR(500),"
            + " address VARCHAR(255),"
            + " preferred_date DATE,"
            + " time_slot VARCHAR(30),"
            + " priority VARCHAR(15) DEFAULT 'NORMAL',"
            + " status VARCHAR(20) DEFAULT 'PENDING',"
            + " technician_id INT NULL,"
            + " estimated_cost DOUBLE DEFAULT 0,"
            + " rating INT NULL,"
            + " feedback VARCHAR(300),"
            + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + " FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,"
            + " FOREIGN KEY (technician_id) REFERENCES technicians(id) ON DELETE SET NULL)",

        "CREATE TABLE IF NOT EXISTS devices ("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " user_id INT NOT NULL,"
            + " name VARCHAR(60) NOT NULL,"
            + " room VARCHAR(40) NOT NULL,"
            + " device_type VARCHAR(20) NOT NULL,"
            + " is_on BOOLEAN DEFAULT FALSE,"
            + " level INT DEFAULT 0,"
            + " updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + " FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS activity_log ("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " user_id INT NOT NULL,"
            + " message VARCHAR(255) NOT NULL,"
            + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + " FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)"
    };

    public static synchronized void initialize() {
        if (done) return;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String sql : DDL) {
                st.execute(sql);
            }
            if (isEmpty(con, "users")) {
                seed(con);
            }
            done = true;
            System.out.println("[SafeHome] Database ready: " + DBConnection.getUrl());
        } catch (SQLException e) {
            throw new IllegalStateException("Database initialisation failed: " + e.getMessage(), e);
        }
    }

    private static boolean isEmpty(Connection con, String table) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    /** Demo data inserted inside one transaction using JDBC batch updates. */
    private static void seed(Connection con) throws SQLException {
        boolean oldAuto = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            int adminId = insertUser(con, "SafeHome Admin", "admin@safehome.com", "9900000000",
                    "SafeHome HQ, Chickballapur", "admin123", User.ROLE_ADMIN);
            int demoId = insertUser(con, "Anusha S", "demo@safehome.com", "9876543210",
                    "12, MG Road, Chickballapur, Karnataka", "demo123", User.ROLE_CUSTOMER);
            int u2 = insertUser(con, "D N Harshita", "harshita@safehome.com", "9845012345",
                    "45, BB Road, Chickballapur", "demo123", User.ROLE_CUSTOMER);
            int u3 = insertUser(con, "D Athiya Firdos", "athiya@safehome.com", "9741122334",
                    "7, Station Road, Chickballapur", "demo123", User.ROLE_CUSTOMER);
            int u4 = insertUser(con, "Syed Imadulla", "imad@safehome.com", "9632587410",
                    "22, Nandi Road, Chickballapur", "demo123", User.ROLE_CUSTOMER);

            // Technicians - batch insert
            Object[][] techs = {
                {"Ravi Kumar", "9845098450", ServiceType.ELECTRICAL, 4.8, true},
                {"Manjunath B", "9611122233", ServiceType.PLUMBING, 4.5, true},
                {"Suresh Gowda", "9900112233", ServiceType.CCTV_SECURITY, 4.9, true},
                {"Priya Nair", "9880011223", ServiceType.HOME_AUTOMATION, 4.7, true},
                {"Arjun Reddy", "9739012345", ServiceType.AC_SERVICE, 4.3, true},
                {"Kiran Raj", "9008123456", ServiceType.APPLIANCE_REPAIR, 4.1, false},
                {"Fathima Banu", "9741234567", ServiceType.DEEP_CLEANING, 4.6, true},
                {"Venkatesh M", "9448123456", ServiceType.SMART_LOCK, 4.4, true},
                {"Naveen Shetty", "9535123456", ServiceType.PEST_CONTROL, 4.2, true}
            };
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO technicians(name, phone, skill, rating, available) VALUES (?,?,?,?,?)")) {
                for (Object[] t : techs) {
                    ps.setString(1, (String) t[0]);
                    ps.setString(2, (String) t[1]);
                    ps.setString(3, ((ServiceType) t[2]).name());
                    ps.setDouble(4, (Double) t[3]);          // auto-unboxing
                    ps.setBoolean(5, (Boolean) t[4]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Smart devices for every customer
            int[] customers = {demoId, u2, u3, u4};
            for (int uid : customers) {
                insertDevices(con, uid);
            }

            // Sample bookings
            LocalDate today = LocalDate.now();
            insertRequest(con, demoId, ServiceType.CCTV_SECURITY, "Install 4 outdoor cameras with night vision",
                    today.plusDays(2), "10:00 AM - 12:00 PM", Priority.NORMAL, RequestStatus.ASSIGNED, 3, null);
            insertRequest(con, demoId, ServiceType.ELECTRICAL, "Kitchen switch board sparking",
                    today.minusDays(5), "02:00 PM - 04:00 PM", Priority.URGENT, RequestStatus.COMPLETED, 1, 5);
            insertRequest(con, demoId, ServiceType.AC_SERVICE, "Bedroom AC not cooling",
                    today.plusDays(1), "04:00 PM - 06:00 PM", Priority.NORMAL, RequestStatus.PENDING, null, null);
            insertRequest(con, u2, ServiceType.PLUMBING, "Bathroom tap leaking continuously",
                    today, "08:00 AM - 10:00 AM", Priority.EMERGENCY, RequestStatus.IN_PROGRESS, 2, null);
            insertRequest(con, u3, ServiceType.HOME_AUTOMATION, "Set up smart lights and Alexa for living room",
                    today.plusDays(3), "10:00 AM - 12:00 PM", Priority.NORMAL, RequestStatus.PENDING, null, null);
            insertRequest(con, u4, ServiceType.SMART_LOCK, "Replace main door lock with digital lock",
                    today.minusDays(2), "12:00 PM - 02:00 PM", Priority.NORMAL, RequestStatus.COMPLETED, 8, 4);
            insertRequest(con, u4, ServiceType.PEST_CONTROL, "Cockroach treatment for kitchen",
                    today.plusDays(4), "02:00 PM - 04:00 PM", Priority.NORMAL, RequestStatus.CANCELLED, null, null);

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO activity_log(user_id, message) VALUES (?, ?)")) {
                ps.setInt(1, demoId);
                ps.setString(2, "Welcome to SafeHome! Your demo home has been set up.");
                ps.executeUpdate();
                ps.setInt(1, adminId);
                ps.setString(2, "System initialised with demo data.");
                ps.executeUpdate();
            }

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(oldAuto);
        }
    }

    private static int insertUser(Connection con, String name, String email, String phone,
                                  String address, String password, String role) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users(name, email, phone, address, password_hash, role) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, address);
            ps.setString(5, PasswordUtil.hash(password));
            ps.setString(6, role);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /** Default devices for a new home. Public so RegisterServlet can reuse it. */
    public static void insertDevices(Connection con, int userId) throws SQLException {
        Object[][] devices = {
            {"Living Room Light", "Living Room", DeviceType.LIGHT, true, 70},
            {"Ceiling Fan", "Living Room", DeviceType.FAN, false, 3},
            {"Bedroom AC", "Bedroom", DeviceType.AC, false, 24},
            {"Bedroom Lamp", "Bedroom", DeviceType.LIGHT, false, 40},
            {"Main Door Lock", "Entrance", DeviceType.DOOR_LOCK, true, 0},
            {"Front Door Camera", "Entrance", DeviceType.CAMERA, true, 0},
            {"Kitchen Light", "Kitchen", DeviceType.LIGHT, false, 100},
            {"Water Heater", "Bathroom", DeviceType.GEYSER, false, 45},
            {"Coffee Maker Plug", "Kitchen", DeviceType.PLUG, false, 0}
        };
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO devices(user_id, name, room, device_type, is_on, level) VALUES (?,?,?,?,?,?)")) {
            for (Object[] d : devices) {
                ps.setInt(1, userId);
                ps.setString(2, (String) d[0]);
                ps.setString(3, (String) d[1]);
                ps.setString(4, ((DeviceType) d[2]).name());
                ps.setBoolean(5, (Boolean) d[3]);
                ps.setInt(6, (Integer) d[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertRequest(Connection con, int userId, ServiceType type, String desc,
                                      LocalDate date, String slot, Priority priority, RequestStatus status,
                                      Integer techId, Integer rating) throws SQLException {
        String address;
        try (PreparedStatement ps = con.prepareStatement("SELECT address FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                address = rs.next() ? rs.getString(1) : "";
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO service_requests(ref_no, user_id, service_type, description, address,"
                        + " preferred_date, time_slot, priority, status, technician_id, estimated_cost, rating, feedback)"
                        + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, RefGenerator.newBookingRef());
            ps.setInt(2, userId);
            ps.setString(3, type.name());
            ps.setString(4, desc);
            ps.setString(5, address);
            ps.setDate(6, Date.valueOf(date));
            ps.setString(7, slot);
            ps.setString(8, priority.name());
            ps.setString(9, status.name());
            if (techId == null) ps.setNull(10, java.sql.Types.INTEGER); else ps.setInt(10, techId);
            ps.setDouble(11, ServiceRequest.calculateCost(type, priority));
            if (rating == null) ps.setNull(12, java.sql.Types.INTEGER); else ps.setInt(12, rating);
            ps.setString(13, rating == null ? null : "Very professional and on time. Thank you!");
            ps.executeUpdate();
        }
    }
}
