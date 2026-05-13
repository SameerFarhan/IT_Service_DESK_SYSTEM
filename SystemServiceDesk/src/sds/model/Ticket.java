package sds.model;

import sds.enums.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Ticket{
    private int id;
    private String type;
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private int createdById;
    private String createdByName;
    private Integer assignedToId;
    private String assignedToName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String resolution;

    public Ticket(int id, String type, String title, String description,
                  TicketStatus status, Priority priority,
                  int createdById, String createdByName,
                  Integer assignedToId, String assignedToName,
                  LocalDateTime createdAt, LocalDateTime updatedAt,
                  String resolution) {
        this.id = id; this.type = type; this.title = title;
        this.description = description; this.status = status;
        this.priority = priority; this.createdById = createdById;
        this.createdByName = createdByName; this.assignedToId = assignedToId;
        this.assignedToName = assignedToName; this.createdAt = createdAt;
        this.updatedAt = updatedAt; this.resolution = resolution;
    }

    // new ticket constructor
    public Ticket(String type, String title, String description,
                  Priority priority, int createdById, String createdByName) {
        this(0, type, title, description, TicketStatus.OPEN, priority,
             createdById, createdByName, null, null,
             LocalDateTime.now(), LocalDateTime.now(), null);
    }

    public int getId() { return id; }
    public void setId(int id)           { this.id = id; }
    public String getType()             { return type; }
    public String getTitle() { return title; }
    public String getDescription()      { return description; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus s) { this.status = s; this.updatedAt = LocalDateTime.now(); }
    public Priority getPriority()       { return priority; }
    public int getCreatedById()         { return createdById; }
    public String getCreatedByName()    { return createdByName; }
    public Integer getAssignedToId()    { return assignedToId; }
    public void setAssignedToId(Integer id)   { this.assignedToId = id; }
    public String getAssignedToName()   { return assignedToName != null ? assignedToName : "Unassigned"; }
    public void setAssignedToName(String n)   { this.assignedToName = n; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime t) { this.updatedAt = t; }
    public String getResolution()       { return resolution; }
    public void setResolution(String r) { this.resolution = r; }

    public int getSlaHours()   { return priority.slaHours(); }
    public boolean isSlaBreached() { return false; } // simplified — real elapsed tracking via DB

    public String getCreatedAtFormatted() {
        return createdAt != null
            ? createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"))
            : "—";
   }
}