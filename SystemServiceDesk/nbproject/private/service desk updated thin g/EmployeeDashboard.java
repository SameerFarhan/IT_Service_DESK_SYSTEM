package sds.gui;

import sds.model.*;
import sds.service.*;
import sds.enums.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

public class EmployeeDashboard extends JFrame {

    private User currentUser;
    private UserService userService;
    private TicketService ticketService;
    private KnowledgeBase knowledgeBase;

    private static final Color NAVY     = new Color(28, 54, 94);
    private static final Color BLUE     = new Color(46, 134, 193);
    private static final Color WHITE    = Color.WHITE;
    private static final Color LIGHT_BG = new Color(240, 244, 248);
    private static final Color TAB_BG   = new Color(34, 66, 110);

    public EmployeeDashboard(User user, UserService userService, TicketService ticketService) {
        this.currentUser    = user;
        this.userService    = userService;
        this.ticketService  = ticketService;
        this.knowledgeBase  = new KnowledgeBase();
        buildUI();
    }

    private void buildUI() {
        setTitle("Service Desk — Employee: " + currentUser.getName());
        setSize(900, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT_BG);

        // Top header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(900, 60));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getName() + "  |  Employee");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 15));
        welcome.setForeground(WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setBackground(BLUE);
        logoutBtn.setForeground(WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginScreen(userService, ticketService).setVisible(true);
        });

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(TAB_BG);
        tabs.setForeground(WHITE);

        tabs.addTab("📋  Create Ticket",     buildCreateTicketTab());
        tabs.addTab("🎫  My Tickets",        buildMyTicketsTab());
        tabs.addTab("📚  Knowledge Base",    buildKnowledgeBaseTab());

        main.add(header, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);

        add(main);
        setVisible(true);
    }

    // ─── TAB 1: Create Ticket ────────────────────────────────────────────
    private JPanel buildCreateTicketTab() {
        JPanel panel = new JPanel();
        panel.setBackground(LIGHT_BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel heading = new JLabel("Submit a New Ticket");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Title field
        JLabel titleLabel = makeLabel("Ticket Title");
        JTextField titleField = makeTextField();

        // Description
        JLabel descLabel = makeLabel("Description");
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // Type
        JLabel typeLabel = makeLabel("Ticket Type");
        JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Incident", "Service Request", "Problem", "Change Request"}
        );
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        typeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        typeBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Priority
        JLabel priorityLabel = makeLabel("Priority");
        JComboBox<String> priorityBox = new JComboBox<>(
            new String[]{"LOW", "MEDIUM", "HIGH"}
        );
        priorityBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        priorityBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        priorityBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error label
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Submit button
        JButton submitBtn = makeButton("Submit Ticket");
        submitBtn.addActionListener(e -> {
            String title    = titleField.getText().trim();
            String desc     = descArea.getText().trim();
            String priority = (String) priorityBox.getSelectedItem();
            String type     = typeBox.getSelectedIndex() == 0 ? "1" : "2";

            if (title.isEmpty() || desc.isEmpty()) {
                errorLabel.setText("Title and description are required.");
                return;
            }

            ticketService.createTicket(type, title, desc, priority, (Employee) currentUser);
            JOptionPane.showMessageDialog(this,
                "Ticket submitted successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);

            titleField.setText("");
            descArea.setText("");
            errorLabel.setText(" ");
        });

        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(titleField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(descLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descScroll);
        panel.add(Box.createVerticalStrut(15));
        panel.add(typeLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(typeBox);
        panel.add(Box.createVerticalStrut(15));
        panel.add(priorityLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(priorityBox);
        panel.add(Box.createVerticalStrut(8));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(submitBtn);

        return panel;
    }

    // ─── TAB 2: My Tickets ───────────────────────────────────────────────
    private JPanel buildMyTicketsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("My Submitted Tickets");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        String[] columns = {"ID", "Title", "Type", "Priority", "Status", "Assigned To"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Load employee's tickets
        for (Ticket t : ticketService.getTickets()) {
            if (t.getCreatedBy().getId() == currentUser.getId()) {
                model.addRow(new Object[]{
                    t.getId(),
                    t.getTitle(),
                    t.getType(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getAssignedTo() != null ? t.getAssignedTo().getName() : "Unassigned"
                });
            }
        }

        JTable table = buildTable(model);
        JScrollPane scroll = new JScrollPane(table);

        // Refresh button
        JButton refreshBtn = makeButton("Refresh");
        refreshBtn.setMaximumSize(new Dimension(120, 38));
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            for (Ticket t : ticketService.getTickets()) {
                if (t.getCreatedBy().getId() == currentUser.getId()) {
                    model.addRow(new Object[]{
                        t.getId(),
                        t.getTitle(),
                        t.getType(),
                        t.getPriority(),
                        t.getStatus(),
                        t.getAssignedTo() != null ? t.getAssignedTo().getName() : "Unassigned"
                    });
                }
            }
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(LIGHT_BG);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ─── TAB 3: Knowledge Base ───────────────────────────────────────────
    private JPanel buildKnowledgeBaseTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Knowledge Base");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(LIGHT_BG);
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JButton searchBtn = makeButton("Search");
        searchBtn.setPreferredSize(new Dimension(100, 38));

        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchBtn, BorderLayout.EAST);

        // Articles list
        DefaultListModel<String> listModel = new DefaultListModel<>();
        ArrayList<Article> allArticles = knowledgeBase.getArticles();
        for (Article a : allArticles) {
            listModel.addElement(a.getTitle());
        }

        JList<String> articleList = new JList<>(listModel);
        articleList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        articleList.setSelectionBackground(BLUE);
        articleList.setSelectionForeground(WHITE);
        articleList.setFixedCellHeight(35);

        // Content area
        JTextArea contentArea = new JTextArea();
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentArea.setBackground(WHITE);

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(articleList),
            new JScrollPane(contentArea)
        );
        splitPane.setDividerLocation(250);

        // Article selection
        articleList.addListSelectionListener(e -> {
            int idx = articleList.getSelectedIndex();
            if (idx >= 0) {
                Article selected = allArticles.get(idx);
                contentArea.setText(
                    selected.getTitle() + "\n\n" + selected.getContent()
                );
            }
        });

        // Search action
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            listModel.clear();
            ArrayList<Article> results = knowledgeBase.search(keyword);
            if (results.isEmpty()) {
                listModel.addElement("No results found for: " + keyword);
            } else {
                for (Article a : results) listModel.addElement(a.getTitle());
            }
        });

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(LIGHT_BG);
        topSection.add(heading, BorderLayout.NORTH);
        topSection.add(searchBar, BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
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