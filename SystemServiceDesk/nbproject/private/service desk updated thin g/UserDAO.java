package sds.dao;

import sds.model.*;
import java.sql.*;
import java.util.ArrayList;

public class UserDAO {

    private Connection connection;

    public UserDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // Save a new user to database
    public boolean save(String name, String password, String role) {
        String sql = "INSERT INTO users (name, password, role) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error saving user: " + e.getMessage());
            return false;
        }
    }

    // Get all users from database
    public ArrayList<User> findAll() {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = parseUser(rs);
                if (user != null) users.add(user);
            }
        } catch (SQLException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    // Find user by ID
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return parseUser(rs);
        } catch (SQLException e) {
            System.out.println("Error finding user: " + e.getMessage());
        }
        return null;
    }

    // Find user by name
    public User findByName(String name) {
        String sql = "SELECT * FROM users WHERE UPPER(name) = UPPER(?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return parseUser(rs);
        } catch (SQLException e) {
            System.out.println("Error finding user by name: " + e.getMessage());
        }
        return null;
    }

    // Delete user by ID
    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    // Get all agents
    public ArrayList<Agent> findAllAgents() {
        ArrayList<Agent> agents = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'Agent'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                agents.add(new Agent(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error loading agents: " + e.getMessage());
        }
        return agents;
    }

    // Check if username already exists
    public boolean exists(String name) {
        String sql = "SELECT COUNT(*) FROM users WHERE UPPER(name) = UPPER(?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("Error checking user existence: " + e.getMessage());
        }
        return false;
    }

    // Parse ResultSet row into User object
    private User parseUser(ResultSet rs) throws SQLException {
        int id       = rs.getInt("id");
        String name  = rs.getString("name");
        String pass  = rs.getString("password");
        String role  = rs.getString("role");

        switch (role) {
            case "Employee": return new Employee(id, name, pass);
            case "Agent":    return new Agent(id, name, pass);
            case "Admin":    return new Admin(id, name, pass);
            default:         return null;
        }
    }
}