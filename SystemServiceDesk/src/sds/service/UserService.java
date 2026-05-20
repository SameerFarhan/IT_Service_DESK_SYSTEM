/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import java.util.List;
import sds.dao.UserDAO;
import sds.model.Agent;
import sds.model.User;

/**
 *
 * @author sameerfarhan
 */
public class UserService {

    private final UserDAO dao;

    public UserService() { this.dao = new UserDAO(); }
    public UserService(UserDAO dao) { this.dao = dao; } // testable constructor

    public User login(String username, String password) {
        if (username == null || username.isBlank()) return null;
        if (password == null || password.isEmpty()) return null;
        return dao.findByCredentials(username.trim(), password);
    }

    public List<User> getAllUsers() { return dao.findAll(); }

    public List<Agent> getAllAgents() { return dao.findAllAgents(); }

    /** Returns an error message, or null on success. */
    public String createUser(String username, String password, String role,
                             String email, String extraInfo) {
        if (username == null || username.isBlank()) return "Username is required.";
        if (password == null || password.length() < 4) return "Password must be at least 4 characters.";
        if (role == null || role.isBlank()) return "Role is required.";
        if (dao.usernameExists(username.trim())) return "Username already taken.";
        boolean ok = dao.create(username.trim(), password, role, email, extraInfo);
        return ok ? null : "Failed to create user (database error).";
    }

    public boolean deleteUser(int id) { return dao.delete(id); }
}

