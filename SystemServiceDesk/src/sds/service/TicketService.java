/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import java.util.ArrayList;
import java.util.List;
import sds.dao.TicketDAO;
import sds.enums.Priority;
import sds.enums.TicketStatus;
import sds.model.Ticket;
import sds.dao.UserDAO;

/**
 *
 * @author sameerfarhan
 */
public class TicketService {

    private final TicketDAO dao;
    private final List<TicketEventObserver> observers = new ArrayList<>();

    public TicketService()              { this.dao = new TicketDAO(); }
    public TicketService(TicketDAO dao) { this.dao = dao; }
    
    public TicketService(TicketDAO ticketDAO, UserDAO userDAO) {
        this.dao = ticketDAO;
    }

    public void addObserver(TicketEventObserver o)    { observers.add(o); }
    public void removeObserver(TicketEventObserver o) { observers.remove(o); }

    public String createTicket(String type, String title, String description,
                               String priorityStr, int createdById, String createdByName) {
        if (title == null || title.isBlank())             return "Title is required.";
        if (description == null || description.isBlank()) return "Description is required.";
        Priority priority;
        try { priority = Priority.valueOf(priorityStr.toUpperCase()); }
        catch (Exception e) { priority = Priority.LOW; }
        Ticket t = new Ticket(type, title.trim(), description.trim(), priority, createdById, createdByName);
        int id = dao.create(t);
        if (id <= 0) return "Failed to save ticket to database.";
        Ticket saved = dao.findById(id);
        if (saved != null) observers.forEach(o -> o.onTicketCreated(saved));
        return null;
    }

    public boolean assignTicket(int ticketId, int agentId, String agentName) {
        boolean ok = dao.assign(ticketId, agentId, agentName);
        if (ok) {
            Ticket t = dao.findById(ticketId);
            if (t != null) observers.forEach(o -> o.onTicketAssigned(t, agentName));
        }
        return ok;
    }

    public boolean updateStatus(int ticketId, TicketStatus status, String changedBy, String note) {
        boolean ok = dao.updateStatus(ticketId, status, changedBy, note);
        if (ok) {
            Ticket t = dao.findById(ticketId);
            if (t != null) {
                if (status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED)
                    observers.forEach(o -> o.onTicketResolved(t));
                else
                    observers.forEach(o -> o.onStatusChanged(t, changedBy));
            }
        }
        return ok;
    }

    public boolean resolveTicket(int ticketId, String resolution) {
        if (resolution == null || resolution.isBlank()) return false;
        boolean ok = dao.updateResolution(ticketId, resolution, "Agent");
        if (ok) {
            Ticket t = dao.findById(ticketId);
            if (t != null) observers.forEach(o -> o.onTicketResolved(t));
        }
        return ok;
    }

    public List<Ticket> getAllTickets()                 { return dao.findAll(); }
    public List<Ticket> getTicketsByUser(int userId)   { return dao.findByCreator(userId); }
    public List<Ticket> getTicketsByAgent(int agentId) { return dao.findByAgent(agentId); }
    public Ticket       getTicketById(int id)          { return dao.findById(id); }
    public List<Object[]> getHistory(int ticketId)     { return dao.getHistory(ticketId); }
    public int[]        getStatusCounts()              { return dao.getStatusCounts(); }

    public String generateSystemReport() {
        int[] c = getStatusCounts();
        List<Ticket> all = getAllTickets();
        long incidents = all.stream().filter(t -> "Incident".equals(t.getType())).count();
        long requests  = all.stream().filter(t -> "Service Request".equals(t.getType())).count();
        long changes   = all.stream().filter(t -> "Change Request".equals(t.getType())).count();
        long problems  = all.stream().filter(t -> "Problem".equals(t.getType())).count();
        return String.format(
            "SYSTEM UTILISATION REPORT\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
            "Total Tickets      : %d\n\n" +
            "By Type:\n" +
            "  Incidents        : %d\n" +
            "  Service Requests : %d\n" +
            "  Change Requests  : %d\n" +
            "  Problems         : %d\n\n" +
            "By Status:\n" +
            "  Open             : %d\n" +
            "  In Progress      : %d\n" +
            "  Resolved         : %d\n" +
            "  Closed           : %d\n",
            all.size(), incidents, requests, changes, problems,
            c[0], c[1], c[2], c[3]);
    }
}

