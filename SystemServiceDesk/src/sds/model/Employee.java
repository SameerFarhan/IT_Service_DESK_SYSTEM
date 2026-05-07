package sds.model;

public class Employee extends User {
    public Employee(int id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() {
        return "Employee";
    }
}