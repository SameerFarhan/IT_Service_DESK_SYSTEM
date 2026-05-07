package sds.ui;

import sds.model.*;
import sds.service.*;
import sds.enums.*;
import java.util.Scanner;
import java.util.ArrayList;

public class ConsoleUI {
    private Scanner sc = new Scanner(System.in);
    private UserService userService = new UserService();
    private TicketService ticketService = new TicketService();
    private KnowledgeBase kb = new KnowledgeBase();
    private User currentUser;

    private void printHeader(String title) {
        int width = 52;
        String border = "═".repeat(width);
        int padding = (width - title.length()) / 2;
        String centered = " ".repeat(Math.max(0, padding)) + title;
        System.out.println("\n╔" + border + "╗");
        System.out.printf( "║%-" + width + "s║%n", centered);
        System.out.println("╚" + border + "╝");
    }

    private void printSectionHeader(String title) {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.printf( "│  %-51s│%n", title);
        System.out.println("└─────────────────────────────────────────────────────┘");
    }

    private void printMenuItem(String number, String label) {
        System.out.printf("  │  %-2s  %-46s│%n", number, label);
    }

    private void printMenuBorder(boolean top) {
        if (top) System.out.println("  ┌────────────────────────────────────────────────────┐");
        else     System.out.println("  └────────────────────────────────────────────────────┘");
    }

    private void printSuccess(String msg) {
        System.out.println("\n  ✔  " + msg);
    }

    private void printError(String msg) {
        System.out.println("\n  ✘  " + msg);
    }

    private void printInfo(String msg) {
        System.out.println("  ●  " + msg);
    }

    private void pressEnterToContinue() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }


    public void start() {
        printHeader("SERVICE DESK SYSTEM");
        while (true) {
            if (currentUser == null) {
                loginMenu();
            } else {
                if      (currentUser instanceof Admin)    adminMenu();
                else if (currentUser instanceof Agent)    agentMenu();
                else if (currentUser instanceof Employee) employeeMenu();
            }
        }
    }


    private void loginMenu() {
        printHeader("SECURE LOGIN");
        System.out.println();
        System.out.print("  Username : ");
        String name = sc.nextLine();
        System.out.print("  Password : ");
        String pass = sc.nextLine();

        currentUser = userService.login(name, pass);
        if (currentUser == null) {
            printError("Invalid credentials. Access denied.");
        } else {
            printSuccess("Welcome back, " + currentUser.getName() + "!  [ " + currentUser.getRole() + " ]");
        }
    }


    private void adminMenu() {
        printHeader("ADMIN PANEL  —  " + currentUser.getName().toUpperCase());
        printMenuBorder(true);
        printMenuItem("1", "System Utilization Report");
        printMenuItem("2", "SLA Compliance Report");
        printMenuItem("3", "View All Tickets");
        printMenuItem("4", "Assign Ticket to Agent");
        printMenuItem("5", "Create New User Account");
        printMenuItem("6", "Manage Users");
        System.out.println("  │                                                    │");
        printMenuItem("0", "Logout");
        printMenuBorder(false);
        System.out.print("\n  Selection: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> ticketService.generateSystemReport();
            case "2" -> ticketService.generateSLAReport();
            case "3" -> displayTickets(ticketService.getTickets(), "ALL SYSTEM TICKETS");
            case "4" -> assignWorkflow();
            case "5" -> createAccountWorkflow();
            case "6" -> userManagementWorkflow();
            case "0" -> { currentUser = null; printSuccess("Logged out successfully."); }
            default  -> printError("Invalid selection. Please try again.");
        }
    }

    private void agentMenu() {
        printHeader("AGENT DASHBOARD  —  " + currentUser.getName().toUpperCase());
        printMenuBorder(true);
        printMenuItem("1", "View My Assigned Tickets & SLA");
        printMenuItem("2", "Update Ticket Status");
        System.out.println("  │                                                    │");
        printMenuItem("0", "Logout");
        printMenuBorder(false);
        System.out.print("\n  Selection: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> viewAgentTicketsWithSLA();
            case "2" -> updateStatusWorkflow();
            case "0" -> { currentUser = null; printSuccess("Logged out successfully."); }
            default  -> printError("Invalid selection. Please try again.");
        }
    }

    private void employeeMenu() {
        printHeader("EMPLOYEE DASHBOARD  —  " + currentUser.getName().toUpperCase());
        printMenuBorder(true);
        printMenuItem("1", "Submit New Support Ticket");
        printMenuItem("2", "View My Tickets");
        printMenuItem("3", "Browse Knowledge Base");
        System.out.println("  │                                                    │");
        printMenuItem("0", "Logout");
        printMenuBorder(false);
        System.out.print("\n  Selection: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> createTicketWorkflow();
            case "2" -> viewEmployeeTickets();
            case "3" -> searchKBWorkflow();
            case "0" -> { currentUser = null; printSuccess("Logged out successfully."); }
            default  -> printError("Invalid selection. Please try again.");
        }
    }


    private void printTicketCard(Ticket t, boolean showSLA) {
        String priority = switch (t.getPriority()) {
            case HIGH   -> "HIGH    ▲";
            case MEDIUM -> "MEDIUM  ●";
            case LOW    -> "LOW     ▼";
        };
        String status = switch (t.getStatus()) {
            case OPEN        -> "OPEN";
            case IN_PROGRESS -> "IN PROGRESS";
            case RESOLVED    -> "RESOLVED";
            case CLOSED      -> "CLOSED";
        };
        String agent = (t.getAssignedTo() != null) ? t.getAssignedTo().getName() : "Unassigned";

        System.out.println("  ┌─────────────────────────────────────────────────────┐");
        System.out.printf( "  │  Ticket #%-5d   %-33s│%n", t.getId(), "[ " + t.getType() + " ]");
        System.out.println("  ├─────────────────────────────────────────────────────┤");
        System.out.printf( "  │  Title        : %-35s│%n", t.getTitle());
        System.out.printf( "  │  Priority     : %-35s│%n", priority);
        System.out.printf( "  │  Status       : %-35s│%n", status);
        System.out.printf( "  │  Submitted by : %-35s│%n", t.getCreatedBy().getName());
        System.out.printf( "  │  Assigned to  : %-35s│%n", agent);
        if (showSLA) {
            String sla = t.getSla().isBreached(0) ? "BREACHED  ✘" : "Within SLA ✔";
            System.out.printf("  │  SLA Status   : %-35s│%n", sla);
        }
        System.out.println("  └─────────────────────────────────────────────────────┘");
        System.out.println();
    }

    private void displayTickets(ArrayList<Ticket> list, String title) {
        printSectionHeader(title);
        if (list.isEmpty()) {
            printInfo("No tickets found.");
            pressEnterToContinue();
            return;
        }
        System.out.println();
        for (Ticket t : list) {
            printTicketCard(t, false);
        }
    }

    private void viewAgentTicketsWithSLA() {
        ArrayList<Ticket> myTickets = new ArrayList<>();
        for (Ticket t : ticketService.getTickets()) {
            if (t.getAssignedTo() != null && t.getAssignedTo().getName().equals(currentUser.getName())) {
                myTickets.add(t);
            }
        }

        printSectionHeader("MY ASSIGNED TICKETS  &  SLA STATUS");
        if (myTickets.isEmpty()) {
            printInfo("You currently have no tickets assigned to you.");
            pressEnterToContinue();
            return;
        }
        System.out.println();
        for (Ticket t : myTickets) {
            printTicketCard(t, true);
        }
        pressEnterToContinue();
    }


    private void createTicketWorkflow() {
        printSectionHeader("SUBMIT NEW SUPPORT TICKET");
        printMenuBorder(true);
        printMenuItem("1", "Incident");
        printMenuItem("2", "Service Request");
        printMenuBorder(false);
        System.out.print("\n  Ticket Type  : ");
        String type = sc.nextLine().trim();

        System.out.print("  Title        : ");
        String title = sc.nextLine();
        System.out.print("  Description  : ");
        String desc = sc.nextLine();

        System.out.println();
        printMenuBorder(true);
        printMenuItem("HIGH",   "Critical — response within 24 hrs");
        printMenuItem("MEDIUM", "Moderate — response within 48 hrs");
        printMenuItem("LOW",    "Minor    — response within 72 hrs");
        printMenuBorder(false);
        System.out.print("\n  Priority     : ");
        String p = sc.nextLine().trim().toUpperCase();

        ticketService.createTicket(type, title, desc, p, (Employee) currentUser);
        printSuccess("Ticket submitted! Our support team will be in touch.");
        pressEnterToContinue();
    }

    private void viewEmployeeTickets() {
        ArrayList<Ticket> filtered = new ArrayList<>();
        for (Ticket t : ticketService.getTickets()) {
            if (t.getCreatedBy().getName().equals(currentUser.getName())) {
                filtered.add(t);
            }
        }
        displayTickets(filtered, "MY SUPPORT TICKETS");
        pressEnterToContinue();
    }

    private void updateStatusWorkflow() {
        printSectionHeader("UPDATE TICKET STATUS");
        System.out.print("  Ticket ID : ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Ticket t = ticketService.getTicket(id);

            if (t == null) {
                printError("Ticket #" + id + " not found.");
                pressEnterToContinue();
                return;
            }
            if (t.getAssignedTo() == null || !t.getAssignedTo().getName().equals(currentUser.getName())) {
                printError("Access denied. You can only update tickets assigned to you.");
                pressEnterToContinue();
                return;
            }

            System.out.println();
            printInfo("Current status: " + t.getStatus());
            System.out.println();
            printMenuBorder(true);
            printMenuItem("1", "In Progress");
            printMenuItem("2", "Resolved");
            printMenuItem("3", "Closed");
            printMenuBorder(false);
            System.out.print("\n  New Status : ");
            String choice = sc.nextLine().trim();

            TicketStatus ns = switch (choice) {
                case "1" -> TicketStatus.IN_PROGRESS;
                case "2" -> TicketStatus.RESOLVED;
                case "3" -> TicketStatus.CLOSED;
                default  -> t.getStatus();
            };

            t.updateStatus(ns);
            ticketService.saveData();
            printSuccess("Ticket #" + id + " updated to: " + ns);
            pressEnterToContinue();

        } catch (Exception e) {
            printError("Invalid input. Please enter a numeric ticket ID.");
        }
    }

    private void assignWorkflow() {
        displayTickets(ticketService.getTickets(), "ASSIGN TICKET TO AGENT");
        if (ticketService.getTickets().isEmpty()) return;

        try {
            System.out.print("\n  Enter Ticket ID : ");
            int tid = Integer.parseInt(sc.nextLine().trim());

            ArrayList<Agent> agents = userService.getAgents();
            if (agents.isEmpty()) {
                printError("No agents available. Create an agent account first.");
                pressEnterToContinue();
                return;
            }

            printSectionHeader("SELECT AGENT");
            printMenuBorder(true);
            for (int i = 0; i < agents.size(); i++) {
                printMenuItem(String.valueOf(i + 1), agents.get(i).getName());
            }
            printMenuBorder(false);
            System.out.print("\n  Choice : ");
            int choice = Integer.parseInt(sc.nextLine().trim()) - 1;

            if (choice >= 0 && choice < agents.size()) {
                ticketService.assignTicket(tid, agents.get(choice));
                printSuccess("Ticket #" + tid + " assigned to " + agents.get(choice).getName() + ".");
            } else {
                printError("Invalid agent selection.");
            }
            pressEnterToContinue();

        } catch (Exception e) {
            printError("Operation cancelled — invalid input.");
        }
    }


    private void createAccountWorkflow() {
        printSectionHeader("CREATE NEW USER ACCOUNT");
        printMenuBorder(true);
        printMenuItem("1", "Employee");
        printMenuItem("2", "Agent");
        printMenuBorder(false);
        System.out.print("\n  Account Type : ");
        String type = sc.nextLine().trim();
        System.out.print("  Username     : ");
        String name = sc.nextLine();
        System.out.print("  Password     : ");
        String pass = sc.nextLine();

        if (userService.createAccount(currentUser, type, name, pass)) {
            printSuccess("Account for \"" + name + "\" created successfully.");
        } else {
            printError("Failed to create account. Invalid type or insufficient permissions.");
        }
        pressEnterToContinue();
    }

    private void userManagementWorkflow() {
        ArrayList<User> users = userService.getAllUsers();
        printSectionHeader("SYSTEM USER MANAGEMENT");

        System.out.println("  ┌──────┬──────────────────────┬────────────┐");
        System.out.println("  │  ID  │  Username            │  Role      │");
        System.out.println("  ├──────┼──────────────────────┼────────────┤");
        for (User u : users) {
            System.out.printf("  │  %-4d│  %-20s│  %-10s│%n",
                u.getId(), u.getName(), u.getRole());
        }
        System.out.println("  └──────┴──────────────────────┴────────────┘");

        System.out.print("\n  Enter User ID to delete (0 to cancel) : ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id == 0) { printInfo("Operation cancelled."); pressEnterToContinue(); return; }
            if (userService.deleteUser(id)) {
                printSuccess("User #" + id + " removed from the system.");
            } else {
                printError("Cannot delete user — ID invalid or account is protected.");
            }
        } catch (Exception e) {
            printError("Invalid input.");
        }
        pressEnterToContinue();
    }


    private void searchKBWorkflow() {
        kb.displayTopics();
        System.out.print("\n  Enter article number (0 to cancel) : ");
        try {
            int choice = Integer.parseInt(sc.nextLine().trim());
            if (choice > 0) {
                kb.readArticle(choice - 1);
            } else {
                printInfo("Returning to menu.");
            }
        } catch (Exception e) {
            printError("Invalid input. Please enter a valid number.");
        }
        pressEnterToContinue();
    }
}