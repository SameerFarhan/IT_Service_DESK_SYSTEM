/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import sds.model.Notification;

/**
 *
 * @author sameerfarhan
 */
public class NotificationDAO {

    private final Connection conn;

    public NotificationDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
        ensureTable();
    }

    private void ensureTable() {
        try (Statement st = conn.createStatement()) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, "APP", "NOTIFICATIONS", null)) {
                if (!rs.next()) {
                    st.execute("""
                        CREATE TABLE NOTIFICATIONS (
                            id         INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            user_id    INT NOT NULL,
                            message    VARCHAR(500) NOT NULL,
                            is_read    SMALLINT NOT NULL DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            type       VARCHAR(30) NOT NULL DEFAULT 'INFO',
                            CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES USERS(id)
                        )""");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Insert a notification for one user. */
    public boolean create(int userId, String message, String type) {
        try (PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO NOTIFICATIONS(user_id, message, type) VALUES(?,?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.setString(3, type);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** All notifications for a user, newest first. */
    public List<Notification> findByUser(int userId) {
        List<Notification> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM NOTIFICATIONS WHERE user_id = ? ORDER BY created_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Count of unread notifications for a user. */
    public int countUnread(int userId) {
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT COUNT(*) FROM NOTIFICATIONS WHERE user_id = ? AND is_read = 0")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) { return 0; }
    }

    /** Mark all notifications for a user as read. */
    public void markAllRead(int userId) {
        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE NOTIFICATIONS SET is_read = 1 WHERE user_id = ? AND is_read = 0")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Mark a single notification as read. */
    public void markRead(int notifId) {
        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE NOTIFICATIONS SET is_read = 1 WHERE id = ?")) {
            ps.setInt(1, notifId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Delete all notifications for a user (clear all). */
    public void clearAll(int userId) {
        try (PreparedStatement ps = conn.prepareStatement(
            "DELETE FROM NOTIFICATIONS WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private Notification map(ResultSet rs) throws SQLException {
        return new Notification(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("message"),
            rs.getInt("is_read") == 1,
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getString("type")
        );
    }
}
