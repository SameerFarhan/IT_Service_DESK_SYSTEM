package sds.service;

import sds.model.*;
import java.util.ArrayList;

public class UserService {
    private ArrayList<User> users;
    private final String USER_FILE = "users.dat";
    private int idCounter;

    public UserService() {
        Object data = FileService.load(USER_FILE);
        if (data instanceof ArrayList) {
            this.users = (ArrayList<User>) data;
            // Calculate next ID based on existing users
            this.idCounter = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
        } else {
            this.users = new ArrayList<>();
            // Default Admin Credentials for the first run
            this.users.add(new Admin(1, "admin", "admin"));
            this.idCounter = 2;
            saveUsers(); // This was the missing method causing your error!
        }
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getName().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public boolean createAccount(User currentUser, String type, String name, String password) {
        if (!(currentUser instanceof Admin)) return false;

        User newUser = switch (type) {
            case "1" -> new Employee(idCounter++, name, password);
            case "2" -> new Agent(idCounter++, name, password);
            default -> null;
        };

        if (newUser != null) {
            users.add(newUser);
            saveUsers();
            return true;
        }
        return false;
    }

    public ArrayList<User> getAllUsers() {
        return users;
    }

    public boolean deleteUser(int id) {
        // Guard clause to prevent deleting the primary admin
        if (id == 1) return false; 
        
        boolean removed = users.removeIf(u -> u.getId() == id);
        if (removed) {
            saveUsers();
        }
        return removed;
    }

    public ArrayList<Agent> getAgents() {
        ArrayList<Agent> agents = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Agent) agents.add((Agent) u);
        }
        return agents;
    }

    private void saveUsers() {
        FileService.save(this.users, USER_FILE);
    }
}