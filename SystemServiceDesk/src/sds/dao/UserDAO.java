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
import java.util.ArrayList;
import java.util.List;
import sds.model.Admin;
import sds.model.Agent;
import sds.model.Employee;
import sds.model.User;

/**
 *
 * @author sameerfarhan
 */
public class UserDAO {

    private final Connection conn;

    public UserDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }
    public UserDAO(DatabaseManager db) {
        this.conn = db.getConnection();
    }

    public User findByCredentials(String username, String password) {
        String sql = "SELECT * FROM USERS WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM USERS ORDER BY id")) {
            while (rs.next()) list.add(mapUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Agent> findAllAgents() {
        List<Agent> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM USERS WHERE role = 'Agent' ORDER BY username")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Agent(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password"), rs.getString("email"),
                        rs.getString("extra_info")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean create(String username, String password, String role,
                          String email, String extraInfo) {
        String sql = "INSERT INTO USERS(username,password,role,email,extra_info) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, password);
            ps.setString(3, role);    ps.setString(4, email);
            ps.setString(5, extraInfo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) return false; // duplicate username
            e.printStackTrace(); return false;
        }
    }

    public boolean delete(int id) {
        // Prevent admin deletion — check role first
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT role FROM USERS WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && "Admin".equals(rs.getString("role"))) return false;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }

        // Unassign tickets before deletion
        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE TICKETS SET assigned_to_id = NULL WHERE assigned_to_id = ?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM USERS WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean usernameExists(String username) {
        try (PreparedStatement ps = conn.prepareStatement(
            "SELECT COUNT(*) FROM USERS WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { return false; }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        int    id    = rs.getInt("id");
        String uname = rs.getString("username");
        String pass  = rs.getString("password");
        String role  = rs.getString("role");
        String email = rs.getString("email");
        String extra = rs.getString("extra_info");
        return switch (role) {
            case "Admin"    -> new Admin(id, uname, pass, email);
            case "Agent"    -> new Agent(id, uname, pass, email, extra);
            case "Employee" -> new Employee(id, uname, pass, email, extra);
            default         -> new Employee(id, uname, pass, email, extra);
        };
    }
}

