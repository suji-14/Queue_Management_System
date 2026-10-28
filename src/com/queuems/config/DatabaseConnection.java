package com.queuems.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Database Connection Manager using JDBC.
 * Reads connection settings from db.properties and manages MySQL connectivity.
 */
public class DatabaseConnection {
    private static Properties properties = new Properties();
    private static boolean driverLoaded = false;

    static {
        loadConfiguration();
        loadDriver();
    }

    public static void loadConfiguration() {
        File propFile = new File("db.properties");
        if (propFile.exists()) {
            try (InputStream input = new FileInputStream(propFile)) {
                properties.load(input);
                System.out.println("[DatabaseConnection] Loaded db.properties successfully.");
            } catch (Exception e) {
                System.err.println("[DatabaseConnection] Could not read db.properties: " + e.getMessage());
            }
        } else {
            System.out.println("[DatabaseConnection] db.properties not found, using default configuration.");
            properties.setProperty("db.url", "jdbc:mysql://localhost:3306/queue_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
            properties.setProperty("db.user", "root");
            properties.setProperty("db.password", "root");
            properties.setProperty("server.port", "8080");
        }
    }

    private static void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverLoaded = true;
            System.out.println("[DatabaseConnection] MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseConnection] Warning: MySQL JDBC Driver class not found in classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            loadDriver();
        }
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String pass = properties.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, pass);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Initializes the database table if it doesn't already exist.
     * Non-destructive: uses CREATE TABLE IF NOT EXISTS.
     */
    public static boolean initializeTableIfNotExists() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS queue ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "token_number INT NOT NULL, "
                + "customer_name VARCHAR(100) NOT NULL DEFAULT 'Guest', "
                + "service_type VARCHAR(100) NOT NULL, "
                + "queue_status VARCHAR(30) NOT NULL DEFAULT 'Waiting', "
                + "counter_number INT DEFAULT 1, "
                + "created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "served_time DATETIME DEFAULT NULL, "
                + "completed_time DATETIME DEFAULT NULL"
                + ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("[DatabaseConnection] Verified queue table exists in MySQL database.");
            return true;
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Table verification error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Verifies that the connection to the database is working.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
