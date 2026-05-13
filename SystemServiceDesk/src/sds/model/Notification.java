/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.model;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author sameerfarhan
 */
public class Notification {
    private int           id;
    private int           userId;
    private String        message;
    private boolean       read;
    private LocalDateTime createdAt;
    private String        type;

    public Notification(int id, int userId, String message,
                        boolean read, LocalDateTime createdAt, String type) {
        this.id        = id;
        this.userId    = userId;
        this.message   = message;
        this.read      = read;
        this.createdAt = createdAt;
        this.type      = type;
    }

    public int getId()               { return id; }
    public int getUserId()           { return userId; }
    public String getMessage()       { return message; }
    public boolean isRead()          { return read; }
    public void setRead(boolean r)   { this.read = r; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getType()          { return type; }

    public String icon() {
        return switch (type) {
            case "TICKET_CREATED"  -> "🎫";
            case "TICKET_ASSIGNED" -> "👤";
            case "STATUS_CHANGED"  -> "🔄";
            case "RESOLVED"        -> "✅";
            case "CLOSED"          -> "🔒";
            default                -> "🔔";
        };
    }

    public String getTimeFormatted() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd MMM  HH:mm"));
    }
}
