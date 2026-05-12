package sds.service;

import sds.dao.DAOFactory;
import sds.dao.UserDAO;
import sds.model.*;
import java.util.ArrayList;

public class UserService {

    private UserDAO userDAO;

    public UserService() {
        this.userDAO = DAOFactory.getInstance().getUserDAO();
    }

    public User login(String username, String password) {
        User user = userDAO.findByName(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean createAccount(User currentUser, String type, 
                                  String name, String password) {
        if (!(currentUser instanceof Admin)) return false;

        if (userDAO.exists(name)) {
            System.out.println("Username already exists.");
            return false;
        }

        String role = switch (type) {
            case "1" -> "Employee";
            case "2" -> "Agent";
            default  -> null;
        };

        if (role == null) return false;
        return userDAO.save(name, password, role);
    }

    public boolean registerUser(String name, String password, String type) {
        if (userDAO.exists(name)) {
            System.out.println("Username already exists.");
            return false;
        }

        String role = switch (type) {
            case "1" -> "Employee";
            case "2" -> "Agent";
            default  -> null;
        };

        if (role == null) return false;
        return userDAO.save(name, password, role);
    }

    public ArrayList<User> getAllUsers() {
        return userDAO.findAll();
    }

    public ArrayList<Agent> getAgents() {
        return userDAO.findAllAgents();
    }

    public User findById(int id) {
        return userDAO.findById(id);
    }

    public boolean deleteUser(int id) {
        // Protect primary admin
        if (id == 1) return false;
        return userDAO.delete(id);
    }
}