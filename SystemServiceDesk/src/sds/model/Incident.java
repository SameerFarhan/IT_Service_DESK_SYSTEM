package sds.model;

import sds.enums.Priority;

public class Incident extends Ticket {

    public Incident(int id, String title, String desc, Priority priority, Employee emp) {
        super(id, title, desc, priority, emp);
    }

    public String getType() {
        return "Incident";
    }
}