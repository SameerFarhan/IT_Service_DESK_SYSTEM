/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 *
 * @author sameerfarhan
 */
public class DatabaseManager {

    private static final Logger LOG = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DB_NAME = "ServiceDeskDB";
    private static final String JDBC_URL = "jdbc:derby:" + DB_NAME + ";create=true";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            connection = DriverManager.getConnection(JDBC_URL);
            connection.setAutoCommit(true);
            createSchema();
            seedDefaultData();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialise Derby database: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() {
    try {
        if (connection == null || !connection.isValid(2)) {
            connection = DriverManager.getConnection(JDBC_URL);
            connection.setAutoCommit(true);
        }
    } catch (SQLException e) {
        throw new RuntimeException("Could not get database connection: " + e.getMessage(), e);
    }
    return connection;
}
    // ── Schema ────────────────────────────────────────────────────────────────

    private void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // USERS
            if (!tableExists("USERS")) {
                st.execute("""
                    CREATE TABLE USERS (
                        id         INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        username   VARCHAR(80)  NOT NULL UNIQUE,
                        password   VARCHAR(80)  NOT NULL,
                        role       VARCHAR(20)  NOT NULL,
                        email      VARCHAR(120),
                        extra_info VARCHAR(120)
                    )""");
            }

            // TICKETS
            if (!tableExists("TICKETS")) {
                st.execute("""
                    CREATE TABLE TICKETS (
                        id              INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        type            VARCHAR(30)  NOT NULL,
                        title           VARCHAR(200) NOT NULL,
                        description     CLOB,
                        status          VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
                        priority        VARCHAR(10)  NOT NULL DEFAULT 'LOW',
                        created_by_id   INT          NOT NULL,
                        assigned_to_id  INT,
                        created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        resolution      CLOB,
                        CONSTRAINT fk_created FOREIGN KEY (created_by_id) REFERENCES USERS(id),
                        CONSTRAINT fk_assigned FOREIGN KEY (assigned_to_id) REFERENCES USERS(id)
                    )""");
            }

            // TICKET_HISTORY
            if (!tableExists("TICKET_HISTORY")) {
                st.execute("""
                    CREATE TABLE TICKET_HISTORY (
                        id          INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        ticket_id   INT NOT NULL,
                        old_status  VARCHAR(20),
                        new_status  VARCHAR(20) NOT NULL,
                        changed_by  VARCHAR(80),
                        note        VARCHAR(500),
                        changed_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_hist_ticket FOREIGN KEY (ticket_id) REFERENCES TICKETS(id)
                    )""");
            }

            // KNOWLEDGE_BASE
            if (!tableExists("KNOWLEDGE_BASE")) {
                st.execute("""
                    CREATE TABLE KNOWLEDGE_BASE (
                        id       INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        title    VARCHAR(200) NOT NULL,
                        content  CLOB NOT NULL,
                        category VARCHAR(80) NOT NULL DEFAULT 'General'
                    )""");
            }
        }
    }

    private boolean tableExists(String tableName) {
        try {
            DatabaseMetaData meta = connection.getMetaData();
            try (ResultSet rs = meta.getTables(null, "APP", tableName, null)) {
                return rs.next();
            }
        } catch (SQLException e) { return false; }
    }

    // ── Seed data ─────────────────────────────────────────────────────────────

    private void seedDefaultData() throws SQLException {
        // Default admin user
        if (count("USERS") == 0) {
            try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO USERS(username,password,role,email,extra_info) VALUES(?,?,?,?,?)")) {
                ps.setString(1, "admin");
                ps.setString(2, "admin");
                ps.setString(3, "Admin");
                ps.setString(4, "admin@helpdesk.com");
                ps.setString(5, null);
                ps.executeUpdate();
            }
            // Sample agent
            try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO USERS(username,password,role,email,extra_info) VALUES(?,?,?,?,?)")) {
                ps.setString(1, "agent1");
                ps.setString(2, "agent1");
                ps.setString(3, "Agent");
                ps.setString(4, "agent1@helpdesk.com");
                ps.setString(5, "Networking");
                ps.executeUpdate();
            }
            // Sample employee
            try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO USERS(username,password,role,email,extra_info) VALUES(?,?,?,?,?)")) {
                ps.setString(1, "emp1");
                ps.setString(2, "emp1");
                ps.setString(3, "Employee");
                ps.setString(4, "emp1@company.com");
                ps.setString(5, "IT Department");
                ps.executeUpdate();
            }
        }

        // Knowledge base articles
        if (count("KNOWLEDGE_BASE") == 0) {
            String[][] articles = {
                {"WiFi Setup",
                 "Connect to the 'SDS-Guest' network and authenticate using your employee ID as the password.\nFor office-specific SSIDs, contact IT support with your floor and room number.",
                 "Network"},
                {"Password Reset",
                 "Visit the main portal and click 'Forgot Password' on the login screen.\nYou will receive a reset link to your registered work email within 5 minutes.\nIf you do not receive it, check your spam folder or raise an Incident ticket.",
                 "Account"},
                {"VPN Access",
                 "VPN access requires Multi-Factor Authentication (MFA) via the company mobile app.\nStep 1: Install the MFA app from the company portal.\nStep 2: Enrol your device under Settings > Security > MFA.\nStep 3: Launch the VPN client and approve the push notification.",
                 "Network"},
                {"Email Configuration",
                 "To set up company email on your device:\nStep 1: Open your mail client and add a new account.\nStep 2: Enter your full company email address.\nStep 3: Use your network password. Server: IMAP mail.company.com port 993, SMTP port 587.",
                 "Account"},
                {"Software Installation",
                 "All software installations must be approved by IT.\nStep 1: Submit a Service Request ticket.\nStep 2: Once approved, IT will remotely install or provide a download link.\nDo NOT attempt to install software without approval.",
                 "Software"},
                {"Hardware Faults",
                 "For faulty hardware (keyboard, monitor, etc.):\n1. Raise an Incident ticket with model number and description.\n2. IT will arrange a replacement within 2 business days.\n3. Do not attempt self-repair — it voids warranty.",
                 "Hardware"},
            };
            try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO KNOWLEDGE_BASE(title,content,category) VALUES(?,?,?)")) {
                for (String[] a : articles) {
                    ps.setString(1, a[0]); ps.setString(2, a[1]); ps.setString(3, a[2]);
                    ps.executeUpdate();
                }
            }
        }
    }

    private int count(String table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void shutdown() {
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            // Derby always throws on shutdown — this is expected
            if (!e.getSQLState().equals("XJ015")) {
                LOG.warning("Unexpected Derby shutdown error: " + e.getMessage());
            }
        }
    }
}
