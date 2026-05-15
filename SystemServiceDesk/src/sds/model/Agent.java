package sds.model;

public class Agent extends User {
    
    private String specialty;
    
    
    public Agent(int id, String name, String password, String email, String specialty) {
        super(id, name, password, email);
        this.specialty = specialty;
    }
    
    public String getSpecialty() { 
        return specialty != null ? specialty : "General"; 
    }

    @Override
    public String getRole() {
        return "Agent";
    }
}