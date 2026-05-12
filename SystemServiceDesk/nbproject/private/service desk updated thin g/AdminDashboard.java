package sds.gui;

import sds.model.*;
import sds.service.*;
import sds.enums.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

public class AdminDashboard extends JFrame {

    private User currentUser;
    private UserService userService;
    private TicketService ticketService;

    private static final Color NAVY     = new Color(28, 54, 94);
    private static final Color BLUE     = new Color(46, 134, 193);
    private static final Color WHITE    = Color.WHITE;
    private static final Color LIGHT_BG = new Color(240, 244, 248);

    public AdminDashboard(User user, UserService userService, TicketService ticketService) {
        this.currentUser   = user;
        this.userService   = userService;
        this.ticketService = ticketService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Service Desk — Admin: " + currentUser.getName());
        setSize(1000, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT_BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(1000, 60));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getName() + "  |  Admin");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 15));
        welcome.setForeground(WHITE);

        JButton logoutBtn = makeButton("Logout");
        logoutBtn.setMaximumSize(new Dimension(90, 35));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginScreen(userService, ticketService).setVisible(true);
        });

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("🎫  All Tickets",       buildAllTicketsTab());
        tabs.addTab("👤  Assign Agent",      buildAssignAgentTab());
        tabs.addTab("👥  Manage Users",      buildManageUsersTab());
        tabs.addTab("📊  System Report",     buildSystemReportTab());
        tabs.addTab("⏱   SLA Report",        buildSLAReportTab());

        main.add(header, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);

        add(main);
        setVisible(true);
    }

    // ─── TAB 1: All Tickets ──────────────────────────────────────────────
    private JPanel buildAllTicketsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("All Tickets");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Title", "Type", "Priority", "Status", "Created By", "Assigned To"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadAllTickets(model);

        JTable table = buildTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JButton refreshBtn = makeButton("Refresh");
        refreshBtn.setMaximumSize(new Dimension(120, 36));
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            loadAllTickets(model);
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadAllTickets(DefaultTableModel model) {
        for (Ticket t : ticketService.getTickets()) {
            model.addRow(new Object[]{
                t.getId(),
                t.getTitle(),
                t.getType(),
                t.getPriority(),
                t.getStatus(),
                t.getCreatedBy().getName(),
                t.getAssignedTo() != null ? t.getAssignedTo().getName() : "Unassigned"
            });
        }
    }

    // ─── TAB 2: Assign Agent ─────────────────────────────────────────────
    private JPanel buildAssignAgentTab() {
        JPanel panel = new JPanel();
        panel.setBackground(LIGHT_BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel heading = new JLabel("Assign Agent to Ticket");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ticketIdLabel = makeLabel("Ticket ID");
        JTextField ticketIdField = makeTextField();

        JLabel agentLabel = makeLabel("Select Agent");
        JComboBox<String> agentBox = new JComboBox<>();
        agentBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        agentBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        agentBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Load agents into dropdown
        ArrayList<Agent> agents = userService.getAgents();
        for (Agent a : agents) {
            agentBox.addItem(a.getId() + " — " + a.getName());
        }

        JLabel feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton assignBtn = makeButton("Assign Agent");
        assignBtn.addActionListener(e -> {
            String idText = ticketIdField.getText().trim();
            if (idText.isEmpty()) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Please enter a Ticket ID.");
                return;
            }
            if (agentBox.getItemCount() == 0) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("No agents available in the system.");
                return;
            }
            try {
                int ticketId = Integer.parseInt(idText);
                Ticket ticket = ticketService.getTicket(ticketId);
                if (ticket == null) {
                    feedbackLabel.setForeground(Color.RED);
                    feedbackLabel.setText("Ticket not found: " + ticketId);
                    return;
                }
                if (ticket.getStatus() == TicketStatus.RESOLVED ||
                    ticket.getStatus() == TicketStatus.CLOSED) {
                    feedbackLabel.setForeground(Color.RED);
                    feedbackLabel.setText("Cannot assign agent to a " +
                        ticket.getStatus() + " ticket.");
                    return;
                }
                int selectedIndex = agentBox.getSelectedIndex();
                Agent selectedAgent = agents.get(selectedIndex);
                ticketService.assignTicket(ticketId, selectedAgent);
                ticket.updateStatus(TicketStatus.IN_PROGRESS);
                ticketService.saveData();
                feedbackLabel.setForeground(new Color(0, 150, 0));
                feedbackLabel.setText("Ticket " + ticketId + " assigned to " +
                    selectedAgent.getName());
                ticketIdField.setText("");
            } catch (NumberFormatException ex) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Ticket ID must be a number.");
            }
        });

        panel.add(heading);
        panel.add(Box.createVerticalStrut(25));
        panel.add(ticketIdLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(ticketIdField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(agentLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(agentBox);
        panel.add(Box.createVerticalStrut(10));
        panel.add(feedbackLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(assignBtn);

        return panel;
    }

    // ─── TAB 3: Manage Users ─────────────────────────────────────────────
    private JPanel buildManageUsersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Manage Users");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Name", "Role"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadUsers(model);

        JTable table = buildTable(model);
        JScrollPane scroll = new JScrollPane(table);

        // Bottom action panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBackground(LIGHT_BG);

        JLabel deleteLabel = new JLabel("Delete User ID:");
        deleteLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteLabel.setForeground(NAVY);

        JTextField deleteField = new JTextField(8);
        deleteField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton deleteBtn = new JButton("Delete User");
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteBtn.setBackground(new Color(180, 40, 40));
        deleteBtn.setForeground(WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setOpaque(true);
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel addLabel = new JLabel("  Add User:");
        addLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addLabel.setForeground(NAVY);

        JTextField nameField = new JTextField(10);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameField.setToolTipText("Username");

        JTextField passField = new JTextField(8);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passField.setToolTipText("Password");

        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Employee", "Agent"});
        roleBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton addBtn = new JButton("Add User");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.setBackground(BLUE);
        addBtn.setForeground(WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.setOpaque(true);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Delete action
        deleteBtn.addActionListener(e -> {
            String idText = deleteField.getText().trim();
            if (idText.isEmpty()) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Please enter a User ID to delete.");
                return;
            }
            try {
                int id = Integer.parseInt(idText);
                if (id == currentUser.getId()) {
                    feedbackLabel.setForeground(Color.RED);
                    feedbackLabel.setText("You cannot delete your own account.");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete User " + id + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = userService.deleteUser(id);
                    if (success) {
                        model.setRowCount(0);
                        loadUsers(model);
                        feedbackLabel.setForeground(new Color(0, 150, 0));
                        feedbackLabel.setText("User " + id + " deleted successfully.");
                        deleteField.setText("");
                    } else {
                        feedbackLabel.setForeground(Color.RED);
                        feedbackLabel.setText("Could not delete user. Admin accounts are protected.");
                    }
                }
            } catch (NumberFormatException ex) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("User ID must be a number.");
            }
        });

        // Add user action
        addBtn.addActionListener(e -> {
            String name     = nameField.getText().trim();
            String password = passField.getText().trim();
            String role     = roleBox.getSelectedIndex() == 0 ? "1" : "2";

            if (name.isEmpty() || password.isEmpty()) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Username and password are required.");
                return;
            }
            boolean success = userService.createAccount(currentUser, role, name, password);
            if (success) {
                model.setRowCount(0);
                loadUsers(model);
                feedbackLabel.setForeground(new Color(0, 150, 0));
                feedbackLabel.setText("User " + name + " added successfully.");
                nameField.setText("");
                passField.setText("");
            } else {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Failed to add user.");
            }
        });

        actionPanel.add(deleteLabel);
        actionPanel.add(deleteField);
        actionPanel.add(deleteBtn);
        actionPanel.add(addLabel);
        actionPanel.add(nameField);
        actionPanel.add(passField);
        actionPanel.add(roleBox);
        actionPanel.add(addBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(LIGHT_BG);
        bottomPanel.add(actionPanel, BorderLayout.CENTER);
        bottomPanel.add(feedbackLabel, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadUsers(DefaultTableModel model) {
        for (User u : userService.getAllUsers()) {
            model.addRow(new Object[]{
                u.getId(),
                u.getName(),
                u.getRole()
            });
        }
    }

    // ─── TAB 4: System Report ────────────────────────────────────────────
    private JPanel buildSystemReportTab() {
        JPanel panel = new JPanel();
        panel.setBackground(LIGHT_BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel heading = new JLabel("System Report");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel reportPanel = new JPanel();
        reportPanel.setLayout(new BoxLayout(reportPanel, BoxLayout.Y_AXIS));
        reportPanel.setBackground(WHITE);
        reportPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        reportPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        reportPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        loadSystemReport(reportPanel);

        JButton refreshBtn = makeButton("Refresh Report");
        refreshBtn.setMaximumSize(new Dimension(180, 40));
        refreshBtn.addActionListener(e -> {
            reportPanel.removeAll();
            loadSystemReport(reportPanel);
            reportPanel.revalidate();
            reportPanel.repaint();
        });

        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        panel.add(reportPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(refreshBtn);

        return panel;
    }

    private void loadSystemReport(JPanel reportPanel) {
        ArrayList<Ticket> tickets = ticketService.getTickets();
        ArrayList<User> users     = userService.getAllUsers();

        int open = 0, inProgress = 0, resolved = 0, closed = 0;
        int low = 0, medium = 0, high = 0;

        for (Ticket t : tickets) {
            switch (t.getStatus()) {
                case OPEN        -> open++;
                case IN_PROGRESS -> inProgress++;
                case RESOLVED    -> resolved++;
                case CLOSED      -> closed++;
            }
            switch (t.getPriority()) {
                case LOW    -> low++;
                case MEDIUM -> medium++;
                case HIGH   -> high++;
            }
        }

        reportPanel.add(makeReportRow("Total Users",         String.valueOf(users.size())));
        reportPanel.add(makeReportRow("Total Tickets",       String.valueOf(tickets.size())));
        reportPanel.add(Box.createVerticalStrut(10));
        reportPanel.add(makeReportRow("Open Tickets",        String.valueOf(open)));
        reportPanel.add(makeReportRow("In Progress",         String.valueOf(inProgress)));
        reportPanel.add(makeReportRow("Resolved",            String.valueOf(resolved)));
        reportPanel.add(makeReportRow("Closed",              String.valueOf(closed)));
        reportPanel.add(Box.createVerticalStrut(10));
        reportPanel.add(makeReportRow("High Priority",       String.valueOf(high)));
        reportPanel.add(makeReportRow("Medium Priority",     String.valueOf(medium)));
        reportPanel.add(makeReportRow("Low Priority",        String.valueOf(low)));
    }

    private JPanel makeReportRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        labelComp.setForeground(new Color(80, 80, 80));

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valueComp.setForeground(NAVY);

        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.EAST);
        return row;
    }

    // ─── TAB 5: SLA Report ───────────────────────────────────────────────
    private JPanel buildSLAReportTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("SLA Status Report — All Tickets");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Title", "Priority", "Status", "Assigned To", "SLA"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadSLAReport(model);

        JTable table = buildTable(model);

        // Colour SLA column
        table.getColumnModel().getColumn(5).setCellRenderer(
            new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable t, Object value, boolean selected,
                        boolean focused, int row, int col) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                        t, value, selected, focused, row, col);
                    if ("BREACHED".equals(value)) {
                        label.setForeground(Color.RED);
                        label.setFont(label.getFont().deriveFont(Font.BOLD));
                    } else {
                        label.setForeground(new Color(0, 150, 0));
                        label.setFont(label.getFont().deriveFont(Font.BOLD));
                    }
                    return label;
                }
            }
        );

        JScrollPane scroll = new JScrollPane(table);

        JButton refreshBtn = makeButton("Refresh");
        refreshBtn.setMaximumSize(new Dimension(120, 36));
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            loadSLAReport(model);
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadSLAReport(DefaultTableModel model) {
        for (Ticket t : ticketService.getTickets()) {
            String slaStatus  = t.getSla().isBreached(0) ? "BREACHED" : "WITHIN SLA";
            String assignedTo = t.getAssignedTo() != null ?
                t.getAssignedTo().getName() : "Unassigned";
            model.addRow(new Object[]{
                t.getId(),
                t.getTitle(),
                t.getPriority(),
                t.getStatus(),
                assignedTo,
                slaStatus
            });
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────
    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField makeTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JButton makeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(BLUE);
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return btn;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setGridColor(new Color(220, 230, 240));
        table.setShowGrid(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(WHITE);
        table.setSelectionBackground(new Color(210, 230, 250));
        table.setFillsViewportHeight(true);
        return table;
    }
}