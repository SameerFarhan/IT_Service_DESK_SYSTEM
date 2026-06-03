/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.model;

/**
 *
 * @author sameerfarhan
 */
public class UserFactory {

    private UserFactory() {
        // utility class — not instantiable
    }

    public static User create(int id, String username, String password,
                              String role, String email, String extraInfo) {
        return switch (role) {
            case "Admin"    -> new Admin(id, username, password, email);
            case "Agent"    -> new Agent(id, username, password, email, extraInfo);
            case "Employee" -> new Employee(id, username, password, email, extraInfo);
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
    }
}