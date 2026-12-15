package com.safehome.db;

import com.safehome.annotation.ModuleInfo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC connection factory (Advanced Java concept: JDBC - DriverManager, Connection).
 * Settings are read from db.properties so the same code works with H2 or MySQL.
 */
@ModuleInfo(name = "DBConnection", concept = "JDBC",
        description = "Loads the JDBC driver from db.properties and opens connections")
public final class DBConnection {

    private static final Properties PROPS = new Properties();
    private static boolean loaded = false;

    private DBConnection() { }

    private static synchronized void load() {
        if (loaded) return;
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties not found on classpath");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("db.driver"));   // Step 1: load & register the driver
            loaded = true;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot load database driver: " + e.getMessage(), e);
        }
    }

    /** Step 2: open a connection. Caller must close it (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        load();
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password", ""));
    }

    public static String getUrl() {
        load();
        return PROPS.getProperty("db.url");
    }

    public static boolean isMySql() {
        load();
        return PROPS.getProperty("db.url", "").startsWith("jdbc:mysql");
    }
}
