package sds.service;

import sds.dao.DAOFactory;
import sds.dao.TicketDAO;
import sds.model.*;
import sds.enums.*;
import java.util.ArrayList;

public class TicketService {

    private TicketDAO ticketDAO;

    public TicketService() {
        this.ticketDAO = DAOFactory.getInstance().getTicketDAO();
    }

    public void createTicket(String type, String title, 
                              String desc, String pStr, Employee e) {
        try {
            Priority p = Priority.valueOf(pStr.toUpperCase());
            Ticket t = switch (type) {
                case "1" -> new Incident(0, title, desc, p, e);
                case "2" -> new ServiceRequest(0, title, desc, p, e);
                case "3" -> new Problem(0, title, desc, p, e);
                case "4" -> new ChangeRequest(0, title, desc, p, e);
                default  -> null;
            };
            if (t != null) {
                ticketDAO.save(t);
            }
        } catch (Exception ex) {
            System.out.println("Error creating ticket: " + ex.getMessage());
        }
    }

    public void assignTicket(int id, Agent agent) {
        Ticket t = ticketDAO.findById(id);
        if (t != null) {
            t.assignAgent(agent);
            t.updateStatus(TicketStatus.IN_PROGRESS);
            ticketDAO.update(t);
            ticketDAO.saveHistory(id, TicketStatus.IN_PROGRESS);
        }
    }

    public void updateTicketStatus(int id, TicketStatus status) {
        Ticket t = ticketDAO.findById(id);
        if (t != null) {
            t.updateStatus(status);
            ticketDAO.update(t);
            ticketDAO.saveHistory(id, status);
        }
    }

    public void generateSLAReport() {
        ArrayList<Ticket> tickets = ticketDAO.findAll();
        System.out.println("\n--- SLA COMPLIANCE REPORT ---");
        if (tickets.isEmpty()) {
            System.out.println("No data available.");
            return;
        }
        for (Ticket t : tickets) {
            String status = t.getSla().isBreached(0) ? 
                "BREACHED" : "WITHIN SLA";
            System.out.println("ID: " + t.getId() +
                " | Priority: " + t.getPriority() +
                " | SLA: " + status);
        }
    }

    public void generateSystemReport() {
        ArrayList<Ticket> tickets = ticketDAO.findAll();
        long active = tickets.stream()
            .filter(t -> t.getStatus() != TicketStatus.CLOSED)
            .count();
        System.out.println("Total Tickets: " + tickets.size());
        System.out.println("Active Tickets: " + active);
    }

    public ArrayList<Ticket> getTickets() {
        return ticketDAO.findAll();
    }

    public Ticket getTicket(int id) {
        return ticketDAO.findById(id);
    }

    public ArrayList<Ticket> getTicketsByEmployee(int employeeId) {
        return ticketDAO.findByEmployee(employeeId);
    }

    public ArrayList<Ticket> getTicketsByAgent(int agentId) {
        return ticketDAO.findByAgent(agentId);
    }

    public void saveData() {
        // No longer needed - Derby persists automatically
        // Kept for compatibility
    }
}