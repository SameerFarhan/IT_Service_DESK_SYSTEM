package sds.model;

public class Admin extends User {
    public Admin(int id, String name, String password, String email) {
        super(id, name, password, email);
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}