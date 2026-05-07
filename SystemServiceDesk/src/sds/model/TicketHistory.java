package sds.model;

import sds.enums.TicketStatus;
import java.io.Serializable;
import java.time.LocalDateTime;

public class TicketHistory implements Serializable {
    private int ticketId;
    private TicketStatus status;
    private LocalDateTime timestamp;

    public TicketHistory(int ticketId, TicketStatus status) {
        this.ticketId = ticketId;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }

    public TicketStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
}