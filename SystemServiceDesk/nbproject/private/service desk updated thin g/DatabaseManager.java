package sds.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    // Singleton instance
    private static DatabaseManager instance;
    private Connection connection;

    private static final String DB_URL = "jdbc:derby:ServiceDeskDB;create=true";

    // Private constructor - Singleton pattern
    private DatabaseManager() {
        connect();
        createTables();
    }

    // Get single instance
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // Connect to Derby
    private void connect() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Derby database connected successfully.");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Create all tables if they don't exist
    private void createTables() {
        try (Statement stmt = connection.createStatement()) {

            // Users table
            stmt.executeUpdate(
                "CREATE TABLE users (" +
                "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY," +
                "name VARCHAR(50) NOT NULL," +
                "password VARCHAR(50) NOT NULL," +
                "role VARCHAR(20) NOT NULL" +
                ")"
            );

            // Tickets table
            stmt.executeUpdate(
                "CREATE TABLE tickets (" +
                "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY," +
                "title VARCHAR(100) NOT NULL," +
                "description VARCHAR(500) NOT NULL," +
                "type VARCHAR(30) NOT NULL," +
                "priority VARCHAR(10) NOT NULL," +
                "status VARCHAR(20) NOT NULL," +
                "created_by INTEGER NOT NULL," +
                "assigned_to INTEGER," +
                "sla_hours INTEGER NOT NULL," +
                "FOREIGN KEY (created_by) REFERENCES users(id)," +
                "FOREIGN KEY (assigned_to) REFERENCES users(id)" +
                ")"
            );

            // Ticket history table
            stmt.executeUpdate(
                "CREATE TABLE ticket_history (" +
                "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY," +
                "ticket_id INTEGER NOT NULL," +
                "status VARCHAR(20) NOT NULL," +
                "timestamp TIMESTAMP NOT NULL," +
                "FOREIGN KEY (ticket_id) REFERENCES tickets(id)" +
                ")"
            );

            System.out.println("Tables created successfully.");

            // Seed default admin
            seedAdmin(stmt);

        } catch (SQLException e) {
            // Tables already exist - this is fine
            if (e.getSQLState().equals("X0Y32")) {
                System.out.println("Tables already exist. Skipping creation.");
            } else {
                System.out.println("Error creating tables: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Seed default admin account
    private void seedAdmin(Statement stmt) {
        try {
            stmt.executeUpdate(
                "INSERT INTO users (name, password, role) " +
                "VALUES ('admin', 'admin', 'Admin')"
            );
            System.out.println("Default admin account created.");
        } catch (SQLException e) {
            System.out.println("Admin already exists or seed failed: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }

    // Close connection on shutdown
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}