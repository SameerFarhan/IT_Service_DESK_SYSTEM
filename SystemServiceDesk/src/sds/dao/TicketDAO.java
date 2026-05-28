/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import sds.enums.TicketStatus;
import sds.model.Ticket;
import sds.enums.Priority;
/**
 *
 * @author sameerfarhan
 */
public class TicketDAO {

    private final Connection conn;

    public TicketDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }
    public TicketDAO(DatabaseManager db) {
        this.conn = db.getConnection();
    }

    public int create(Ticket t) {
        String sql = """
            INSERT INTO TICKETS(type,title,description,status,priority,created_by_id,created_at,updated_at)
            VALUES(?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getType());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getDescription());
            ps.setString(4, t.getStatus().name());
            ps.setString(5, t.getPriority().name());
            ps.setInt(6, t.getCreatedById());
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Ticket> findAll() {
        return query("SELECT t.*, " +
            "u1.username AS creator_name, u2.username AS agent_name " +
            "FROM TICKETS t " +
            "JOIN USERS u1 ON t.created_by_id = u1.id " +
            "LEFT JOIN USERS u2 ON t.assigned_to_id = u2.id " +
            "ORDER BY t.id DESC", null);
    }

    public List<Ticket> findByCreator(int userId) {
        return query("SELECT t.*, " +
            "u1.username AS creator_name, u2.username AS agent_name " +
            "FROM TICKETS t " +
            "JOIN USERS u1 ON t.created_by_id = u1.id " +
            "LEFT JOIN USERS u2 ON t.assigned_to_id = u2.id " +
            "WHERE t.created_by_id = ? ORDER BY t.id DESC", userId);
    }

    public List<Ticket> findByAgent(int agentId) {
        return query("SELECT t.*, " +
            "u1.username AS creator_name, u2.username AS agent_name " +
            "FROM TICKETS t " +
            "JOIN USERS u1 ON t.created_by_id = u1.id " +
            "LEFT JOIN USERS u2 ON t.assigned_to_id = u2.id " +
            "WHERE t.assigned_to_id = ? ORDER BY t.id DESC", agentId);
    }

    public Ticket findById(int id) {
        List<Ticket> list = query("SELECT t.*, " +
            "u1.username AS creator_name, u2.username AS agent_name " +
            "FROM TICKETS t " +
            "JOIN USERS u1 ON t.created_by_id = u1.id " +
            "LEFT JOIN USERS u2 ON t.assigned_to_id = u2.id " +
            "WHERE t.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean updateStatus(int ticketId, TicketStatus status, String changedBy, String note) {
        Ticket old = findById(ticketId);
        if (old == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE TICKETS SET status = ?, updated_at = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, ticketId);
            int rows = ps.executeUpdate();

            // Log history
            if (rows > 0) addHistory(ticketId, old.getStatus().name(), status.name(), changedBy, note);
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean assign(int ticketId, int agentId, String agentName) {
        Ticket old = findById(ticketId);
        if (old == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE TICKETS SET assigned_to_id = ?, status = 'IN_PROGRESS', updated_at = ? WHERE id = ?")) {
            ps.setInt(1, agentId);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, ticketId);
            int rows = ps.executeUpdate();
            if (rows > 0) addHistory(ticketId, old.getStatus().name(),
                "IN_PROGRESS", "Admin", "Assigned to " + agentName);
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateResolution(int ticketId, String resolution, String agentName) {
        Ticket old = findById(ticketId);
        if (old == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE TICKETS SET resolution = ?, status = 'RESOLVED', updated_at = ? WHERE id = ?")) {
            ps.setString(1, resolution);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, ticketId);
            int rows = ps.executeUpdate();
            if (rows > 0) addHistory(ticketId, old.getStatus().name(),
                "RESOLVED", agentName,
                "Resolved: " + resolution.substring(0, Math.min(resolution.length(), 100)));
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Object[]> getHistory(int ticketId) {
        List<Object[]> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM TICKET_HISTORY WHERE ticket_id = ? ORDER BY changed_at DESC")) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("old_status"),
                        rs.getString("new_status"),
                        rs.getString("changed_by"),
                        rs.getString("note"),
                        rs.getTimestamp("changed_at").toLocalDateTime()
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Summary stats for admin dashboard
    public int[] getStatusCounts() {
        int[] counts = new int[4]; // OPEN, IN_PROGRESS, RESOLVED, CLOSED
        String sql = "SELECT status, COUNT(*) AS cnt FROM TICKETS GROUP BY status";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int c = rs.getInt("cnt");
                switch (rs.getString("status")) {
                    case "OPEN"        -> counts[0] += c;
                    case "IN_PROGRESS" -> counts[1] += c;
                    case "RESOLVED"    -> counts[2] += c;
                    case "CLOSED"      -> counts[3] += c;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return counts;
    }

    // Helpers 

    private List<Ticket> query(String sql, Integer param) {
        List<Ticket> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapTicket(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Ticket mapTicket(ResultSet rs) throws SQLException {
        Integer assignedId = (Integer) rs.getObject("assigned_to_id");
        Timestamp updTs = rs.getTimestamp("updated_at");
        return new Ticket(
            rs.getInt("id"),
            rs.getString("type"),
            rs.getString("title"),
            rs.getString("description"),
            TicketStatus.valueOf(rs.getString("status")),
            Priority.valueOf(rs.getString("priority")),
            rs.getInt("created_by_id"),
            rs.getString("creator_name"),
            assignedId,
            rs.getString("agent_name"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            updTs != null ? updTs.toLocalDateTime() : LocalDateTime.now(),
            rs.getString("resolution")
        );
    }

    private void addHistory(int ticketId, String oldStatus, String newStatus,
                            String changedBy, String note) {
        try (PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO TICKET_HISTORY(ticket_id,old_status,new_status,changed_by,note) VALUES(?,?,?,?,?)")) {
            ps.setInt(1, ticketId); ps.setString(2, oldStatus);
            ps.setString(3, newStatus); ps.setString(4, changedBy);
            ps.setString(5, note);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
