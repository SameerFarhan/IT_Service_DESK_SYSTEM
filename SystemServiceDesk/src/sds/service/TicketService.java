package sds.service;

import sds.model.*;
import sds.enums.*;
import java.util.ArrayList;

public class TicketService {
    private ArrayList<Ticket> tickets;
    private final String DATA_FILE = "tickets.dat";
    private int idCounter;

    public TicketService() {
        Object data = FileService.load(DATA_FILE);
        if (data instanceof ArrayList) {
            this.tickets = (ArrayList<Ticket>) data;
            this.idCounter = tickets.stream().mapToInt(Ticket::getId).max().orElse(0) + 1;
        } else {
            this.tickets = new ArrayList<>();
            this.idCounter = 1;
        }
    }

    public void createTicket(String type, String title, String desc, String pStr, Employee e) {
        try {
            Priority p = Priority.valueOf(pStr.toUpperCase());
            Ticket t = switch (type) {
                case "1" -> new Incident(idCounter++, title, desc, p, e);
                case "2" -> new ServiceRequest(idCounter++, title, desc, p, e);
                default -> null;
            };
            if (t != null) {
                tickets.add(t);
                saveData();
            }
        } catch (Exception ex) {
            System.out.println("[!] Error: Use HIGH, MEDIUM, or LOW for priority.");
        }
    }

    public void generateSLAReport() {
        System.out.println("\n--- SLA COMPLIANCE REPORT ---");
        if (tickets.isEmpty()) {
            System.out.println("No data available for report.");
            return;
        }
        System.out.printf("%-5s | %-10s | %-15s\n", "ID", "PRIORITY", "SLA STATUS");
        System.out.println("-------------------------------------------");
        for (Ticket t : tickets) {
            String status = t.getSla().isBreached(0) ? "BREACHED ❌" : "WITHIN SLA ✅";
            System.out.printf("%-5d | %-10s | %-15s\n", t.getId(), t.getPriority(), status);
        }
    }

    public void generateSystemReport() {
        System.out.println("\n--- SYSTEM UTILIZATION ---");
        if (tickets.isEmpty()) {
            System.out.println("Total Tickets: 0\nActive Tickets: 0");
            return;
        }
        long active = tickets.stream().filter(t -> t.getStatus() != TicketStatus.CLOSED).count();
        System.out.println("Total Tickets logged: " + tickets.size());
        System.out.println("Active Tickets (Open/In Progress): " + active);
    }

    public void assignTicket(int id, Agent a) {
        Ticket t = getTicket(id);
        if (t != null) {
            t.assignAgent(a);
            saveData();
        }
    }

    public void saveData() { FileService.save(this.tickets, DATA_FILE); }
    public ArrayList<Ticket> getTickets() { return tickets; }
    public Ticket getTicket(int id) {
        return tickets.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }
}