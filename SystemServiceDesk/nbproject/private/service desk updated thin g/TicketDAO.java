package sds.dao;

import sds.model.*;
import sds.enums.*;
import java.sql.*;
import java.util.ArrayList;

public class TicketDAO {

    private Connection connection;
    private UserDAO userDAO;

    public TicketDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
        this.userDAO    = new UserDAO();
    }

    // Save a new ticket to database
    public boolean save(Ticket ticket) {
        String sql =
            "INSERT INTO tickets " +
            "(title, description, type, priority, status, created_by, assigned_to, sla_hours) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ticket.getTitle());
            stmt.setString(2, ticket.getDescription());
            stmt.setString(3, ticket.getType());
            stmt.setString(4, ticket.getPriority().name());
            stmt.setString(5, ticket.getStatus().name());
            stmt.setInt(6, ticket.getCreatedBy().getId());
            if (ticket.getAssignedTo() != null) {
                stmt.setInt(7, ticket.getAssignedTo().getId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            stmt.setInt(8, ticket.getSla().getResolutionHours());
            stmt.executeUpdate();

            // Get generated ID and assign back to ticket
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Error saving ticket: " + e.getMessage());
            return false;
        }
    }

    // Update existing ticket in database
    public boolean update(Ticket ticket) {
        String sql =
            "UPDATE tickets SET " +
            "title = ?, description = ?, type = ?, " +
            "priority = ?, status = ?, assigned_to = ? " +
            "WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, ticket.getTitle());
            stmt.setString(2, ticket.getDescription());
            stmt.setString(3, ticket.getType());
            stmt.setString(4, ticket.getPriority().name());
            stmt.setString(5, ticket.getStatus().name());
            if (ticket.getAssignedTo() != null) {
                stmt.setInt(6, ticket.getAssignedTo().getId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            stmt.setInt(7, ticket.getId());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating ticket: " + e.getMessage());
            return false;
        }
    }

    // Get all tickets from database
    public ArrayList<Ticket> findAll() {
        ArrayList<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Ticket ticket = parseTicket(rs);
                if (ticket != null) tickets.add(ticket);
            }
        } catch (SQLException e) {
            System.out.println("Error loading tickets: " + e.getMessage());
        }
        return tickets;
    }

    // Find ticket by ID
    public Ticket findById(int id) {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return parseTicket(rs);
        } catch (SQLException e) {
            System.out.println("Error finding ticket: " + e.getMessage());
        }
        return null;
    }

    // Find tickets by employee ID
    public ArrayList<Ticket> findByEmployee(int employeeId) {
        ArrayList<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE created_by = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Ticket ticket = parseTicket(rs);
                if (ticket != null) tickets.add(ticket);
            }
        } catch (SQLException e) {
            System.out.println("Error finding tickets by employee: " + e.getMessage());
        }
        return tickets;
    }

    // Find tickets by agent ID
    public ArrayList<Ticket> findByAgent(int agentId) {
        ArrayList<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE assigned_to = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Ticket ticket = parseTicket(rs);
                if (ticket != null) tickets.add(ticket);
            }
        } catch (SQLException e) {
            System.out.println("Error finding tickets by agent: " + e.getMessage());
        }
        return tickets;
    }

    // Delete ticket by ID
    public boolean delete(int id) {
        // Delete history first due to foreign key
        String deleteHistory = "DELETE FROM ticket_history WHERE ticket_id = ?";
        String deleteTicket  = "DELETE FROM tickets WHERE id = ?";
        try (PreparedStatement stmt1 = connection.prepareStatement(deleteHistory);
             PreparedStatement stmt2 = connection.prepareStatement(deleteTicket)) {
            stmt1.setInt(1, id);
            stmt1.executeUpdate();
            stmt2.setInt(1, id);
            int rows = stmt2.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting ticket: " + e.getMessage());
            return false;
        }
    }

    // Save ticket history entry
    public void saveHistory(int ticketId, TicketStatus status) {
        String sql =
            "INSERT INTO ticket_history (ticket_id, status, timestamp) " +
            "VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            stmt.setString(2, status.name());
            stmt.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error saving ticket history: " + e.getMessage());
        }
    }

    // Get ticket history
    public ArrayList<TicketHistory> findHistory(int ticketId) {
        ArrayList<TicketHistory> history = new ArrayList<>();
        String sql = "SELECT * FROM ticket_history WHERE ticket_id = ? ORDER BY timestamp";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                TicketStatus status = TicketStatus.valueOf(rs.getString("status"));
                history.add(new TicketHistory(ticketId, status));
            }
        } catch (SQLException e) {
            System.out.println("Error loading ticket history: " + e.getMessage());
        }
        return history;
    }

    // Parse ResultSet row into Ticket object
    private Ticket parseTicket(ResultSet rs) throws SQLException {
        int id          = rs.getInt("id");
        String title    = rs.getString("title");
        String desc     = rs.getString("description");
        String type     = rs.getString("type");
        Priority priority = Priority.valueOf(rs.getString("priority"));
        TicketStatus status = TicketStatus.valueOf(rs.getString("status"));
        int createdById = rs.getInt("created_by");
        int assignedToId = rs.getInt("assigned_to");
        boolean hasAgent = !rs.wasNull();

        // Resolve Employee
        Employee createdBy = (Employee) userDAO.findById(createdById);
        if (createdBy == null) return null;

        // Create correct ticket subtype
        Ticket ticket = switch (type) {
            case "Incident"        -> new Incident(id, title, desc, priority, createdBy);
            case "Service Request" -> new ServiceRequest(id, title, desc, priority, createdBy);
            case "Problem"         -> new Problem(id, title, desc, priority, createdBy);
            case "Change Request"  -> new ChangeRequest(id, title, desc, priority, createdBy);
            default                -> new Incident(id, title, desc, priority, createdBy);
        };

        // Restore status
        ticket.updateStatus(status);

        // Assign agent if exists
        if (hasAgent) {
            Agent agent = (Agent) userDAO.findById(assignedToId);
            if (agent != null) ticket.assignAgent(agent);
        }

        return ticket;
    }
}