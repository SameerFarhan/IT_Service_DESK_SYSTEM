package sds.model;

public class Employee extends User {
    private String department;
    public Employee(int id, String name, String password,String email, String department) {
        super(id, name, password, email);
        this.department = department;

    }
    
    public String getDepartment() {
        return department != null ? department : "General";
    }


    @Override
    public String getRole() {
        return "Employee";
    }
}