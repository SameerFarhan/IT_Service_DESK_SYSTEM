package sds.enums;

public enum TicketStatus {
    
    OPEN, IN_PROGRESS, RESOLVED, CLOSED;
    
    public String display() {
        return name().replace('_', ' ');
    }
}