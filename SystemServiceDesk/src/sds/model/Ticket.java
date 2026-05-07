package sds.model;

import sds.enums.*;
import java.io.Serializable;
import java.util.ArrayList;

public abstract class Ticket implements Serializable {
    protected int id;
    protected String title;
    protected String description;
    protected TicketStatus status;
    protected Priority priority;
    protected Employee createdBy;
    protected Agent assignedTo;
    protected ArrayList<TicketHistory> history;
    protected SLA sla; 

    public Ticket(int id, String title, String desc, Priority priority, Employee createdBy) {
        this.id = id;
        this.title = title;
        this.description = desc;
        this.priority = priority;
        this.createdBy = createdBy;
        this.status = TicketStatus.OPEN;
        this.history = new ArrayList<>();
        
        // Default SLA logic: High = 24h, Medium = 48h, Low = 72h
        int hours = switch (priority) {
            case HIGH -> 24;
            case MEDIUM -> 48;
            case LOW -> 72;
        };
        this.sla = new SLA(hours);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public TicketStatus getStatus() { return status; }
    public Priority getPriority() { return priority; }
    public Agent getAssignedTo() { return assignedTo; }
    public Employee getCreatedBy() { return createdBy; }
    public SLA getSla() { return sla; } // Added Getter

    public void assignAgent(Agent agent) {
        this.assignedTo = agent;
    }

    public void updateStatus(TicketStatus newStatus) {
        this.status = newStatus;
        history.add(new TicketHistory(id, newStatus));
    }

    public abstract String getType();
}