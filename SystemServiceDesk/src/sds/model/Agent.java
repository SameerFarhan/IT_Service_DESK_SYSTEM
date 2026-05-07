package sds.model;

public class Agent extends User {
    public Agent(int id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() {
        return "Agent";
    }
}