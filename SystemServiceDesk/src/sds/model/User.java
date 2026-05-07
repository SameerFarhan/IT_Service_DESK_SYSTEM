package sds.model;

import java.io.Serializable;

public abstract class User implements Serializable {
    protected int id;
    protected String name;
    protected String password;

    public User(int id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getName() { return name; }
    public String getPassword() { return password; }
    public int getId() { return id; }
    
    public abstract String getRole();
}