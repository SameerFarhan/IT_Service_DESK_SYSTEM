package sds.model;

import sds.enums.Priority;

public class ServiceRequest extends Ticket {

    public ServiceRequest(int id, String title, String desc, Priority priority, Employee emp) {
        super(id, title, desc, priority, emp);
    }

    public String getType() {
        return "Service Request";
    }
}