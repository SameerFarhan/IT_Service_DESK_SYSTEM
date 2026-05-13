package sds.model;

import java.io.Serializable;

public abstract class User implements Serializable {
    protected int id;
    protected String name;
    protected String password;
    protected String email;

    public User(int id, String name, String password, String email) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.email = email;

    }

    public int getId()         { return id; }
    public String getName()     { return name; }
    public String getPassword() { return password; }
    public String getEmail()    { return email; }
    public void setId(int id)   { this.id = id; }

    public abstract String getRole();

    @Override public String toString() { return name + " [" + getRole() + "]"; }
}