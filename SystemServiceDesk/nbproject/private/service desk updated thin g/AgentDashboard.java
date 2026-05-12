package sds.gui;

import sds.model.*;
import sds.service.*;
import sds.enums.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

public class AgentDashboard extends JFrame {

    private User currentUser;
    private UserService userService;
    private TicketService ticketService;

    private static final Color NAVY     = new Color(28, 54, 94);
    private static final Color BLUE     = new Color(46, 134, 193);
    private static final Color WHITE    = Color.WHITE;
    private static final Color LIGHT_BG = new Color(240, 244, 248);

    public AgentDashboard(User user, UserService userService, TicketService ticketService) {
        this.currentUser   = user;
        this.userService   = userService;
        this.ticketService = ticketService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Service Desk — Agent: " + currentUser.getName());
        setSize(950, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT_BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(950, 60));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getName() + "  |  Agent");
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

        tabs.addTab("🎫  Assigned Tickets",  buildAssignedTicketsTab());
        tabs.addTab("🔧  Manage Ticket",     buildManageTicketTab());
        tabs.addTab("📊  SLA Status",        buildSLATab());

        main.add(header, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);

        add(main);
        setVisible(true);
    }

    // ─── TAB 1: Assigned Tickets ─────────────────────────────────────────
    private JPanel buildAssignedTicketsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("My Assigned Tickets");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Title", "Type", "Priority", "Status", "Created By"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadAssignedTickets(model);

        JTable table = buildTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JButton refreshBtn = makeButton("Refresh");
        refreshBtn.setMaximumSize(new Dimension(120, 36));
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            loadAssignedTickets(model);
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadAssignedTickets(DefaultTableModel model) {
        for (Ticket t : ticketService.getTickets()) {
            if (t.getAssignedTo() != null &&
                t.getAssignedTo().getId() == currentUser.getId()) {
                model.addRow(new Object[]{
                    t.getId(),
                    t.getTitle(),
                    t.getType(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getCreatedBy().getName()
                });
            }
        }
    }

    // ─── TAB 2: Manage Ticket ────────────────────────────────────────────
    private JPanel buildManageTicketTab() {
        JPanel panel = new JPanel();
        panel.setBackground(LIGHT_BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel heading = new JLabel("Update Ticket Status");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = makeLabel("Ticket ID");
        JTextField idField = makeTextField();

        JLabel statusLabel = makeLabel("New Status");
        JComboBox<TicketStatus> statusBox = new JComboBox<>(TicketStatus.values());
        statusBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        statusBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton updateBtn = makeButton("Update Status");
        updateBtn.addActionListener(e -> {
            String idText = idField.getText().trim();
            if (idText.isEmpty()) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Please enter a Ticket ID.");
                return;
            }
            try {
                int id = Integer.parseInt(idText);
                Ticket ticket = ticketService.getTicket(id);
                if (ticket == null) {
                    feedbackLabel.setForeground(Color.RED);
                    feedbackLabel.setText("Ticket not found: " + id);
                    return;
                }
                if (ticket.getAssignedTo() == null ||
                    ticket.getAssignedTo().getId() != currentUser.getId()) {
                    feedbackLabel.setForeground(Color.RED);
                    feedbackLabel.setText("You can only update your assigned tickets.");
                    return;
                }
                TicketStatus newStatus = (TicketStatus) statusBox.getSelectedItem();
                ticket.updateStatus(newStatus);
                ticketService.saveData();
                feedbackLabel.setForeground(new Color(0, 150, 0));
                feedbackLabel.setText("Ticket " + id + " updated to " + newStatus);
                idField.setText("");
            } catch (NumberFormatException ex) {
                feedbackLabel.setForeground(Color.RED);
                feedbackLabel.setText("Ticket ID must be a number.");
            }
        });

        panel.add(heading);
        panel.add(Box.createVerticalStrut(25));
        panel.add(idLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(idField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(statusBox);
        panel.add(Box.createVerticalStrut(10));
        panel.add(feedbackLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(updateBtn);

        return panel;
    }

    // ─── TAB 3: SLA Status ───────────────────────────────────────────────
    private JPanel buildSLATab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("SLA Status — My Tickets");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Title", "Priority", "Status", "SLA"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadSLAData(model);

        JTable table = buildTable(model);

        // Colour SLA column
        table.getColumnModel().getColumn(4).setCellRenderer(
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
            loadSLAData(model);
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadSLAData(DefaultTableModel model) {
        for (Ticket t : ticketService.getTickets()) {
            if (t.getAssignedTo() != null &&
                t.getAssignedTo().getId() == currentUser.getId()) {
                String slaStatus = t.getSla().isBreached(0) ? "BREACHED" : "WITHIN SLA";
                model.addRow(new Object[]{
                    t.getId(),
                    t.getTitle(),
                    t.getPriority(),
                    t.getStatus(),
                    slaStatus
                });
            }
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