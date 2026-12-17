package com.routemate.dao;

import com.routemate.exception.DatabaseOperationException;
import com.routemate.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:routemate.db";

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver class not found.", e);
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        String[] ddlStatements = {
            "CREATE TABLE IF NOT EXISTS students (" +
                "student_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "password_hash TEXT NOT NULL," +
                "phone TEXT NOT NULL," +
                "role TEXT NOT NULL DEFAULT 'STUDENT'" +
            ");",

            "CREATE TABLE IF NOT EXISTS vehicles (" +
                "vehicle_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "student_id INTEGER NOT NULL," +
                "vehicle_number TEXT NOT NULL UNIQUE," +
                "model TEXT NOT NULL," +
                "capacity INTEGER NOT NULL," +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
            ");",

            "CREATE TABLE IF NOT EXISTS rides (" +
                "ride_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "driver_id INTEGER NOT NULL," +
                "vehicle_id INTEGER NOT NULL," +
                "pickup TEXT NOT NULL," +
                "destination TEXT NOT NULL," +
                "date_time TEXT NOT NULL," +
                "total_seats INTEGER NOT NULL," +
                "available_seats INTEGER NOT NULL," +
                "cost REAL NOT NULL," +
                "status TEXT NOT NULL DEFAULT 'OPEN'," +
                "FOREIGN KEY (driver_id) REFERENCES students(student_id) ON DELETE CASCADE," +
                "FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE CASCADE" +
            ");",

            "CREATE TABLE IF NOT EXISTS bookings (" +
                "booking_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ride_id INTEGER NOT NULL," +
                "passenger_id INTEGER NOT NULL," +
                "status TEXT NOT NULL DEFAULT 'PENDING'," +
                "booking_date TEXT NOT NULL," +
                "FOREIGN KEY (ride_id) REFERENCES rides(ride_id) ON DELETE CASCADE," +
                "FOREIGN KEY (passenger_id) REFERENCES students(student_id) ON DELETE CASCADE" +
            ");",

            "CREATE TABLE IF NOT EXISTS reviews (" +
                "review_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "booking_id INTEGER NOT NULL UNIQUE," +
                "rating INTEGER NOT NULL," +
                "comments TEXT," +
                "FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE" +
            ");",

            "CREATE TABLE IF NOT EXISTS reports (" +
                "report_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "reporter_id INTEGER NOT NULL," +
                "reported_user_id INTEGER NOT NULL," +
                "reason TEXT NOT NULL," +
                "status TEXT NOT NULL DEFAULT 'OPEN'," +
                "FOREIGN KEY (reporter_id) REFERENCES students(student_id) ON DELETE CASCADE," +
                "FOREIGN KEY (reported_user_id) REFERENCES students(student_id) ON DELETE CASCADE" +
            ");"
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.execute(ddl);
            }
            seedAccountsOnly(conn);
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to initialize SQLite database.", e);
        }
    }

    private static void seedAccountsOnly(Connection conn) throws SQLException {
        try (Statement checkStmt = conn.createStatement();
             ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM students")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertUser = "INSERT INTO students (name, email, password_hash, phone, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
            ps.setString(1, "RouteMate Admin");
            ps.setString(2, "admin@bmsce.ac.in");
            ps.setString(3, PasswordUtil.hashPassword("admin123"));
            ps.setString(4, "9876543210");
            ps.setString(5, "ADMIN");
            ps.executeUpdate();

            ps.setString(1, "Dhanush V Veerappa");
            ps.setString(2, "dhanush@bmsce.ac.in");
            ps.setString(3, PasswordUtil.hashPassword("pass123"));
            ps.setString(4, "9845011111");
            ps.setString(5, "STUDENT");
            ps.executeUpdate();
        }
    }
}
