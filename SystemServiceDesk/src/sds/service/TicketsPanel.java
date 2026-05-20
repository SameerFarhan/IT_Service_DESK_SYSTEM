/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.enums.TicketStatus;
import sds.model.*;
import sds.service.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
/**
 *
 * @author namishraniga
 */
public class TicketsPanel extends JPanel{
        private final TicketService ticketService;
    private final UserService   userService;
    private final User          currentUser;

    private DefaultTableModel tableModel;
    private JTable            table;
    private JLabel            lblCount;
    private JTextField        tfSearch;

    private static final String[] COLS = {"#", "Type", "Title", "Priority", "Status",
                                           "Submitted By", "Assigned To", "Created"};

    public TicketsPanel(TicketService ts, UserService us, User user) {
        this.ticketService = ts;
        this.userService   = us;
        this.currentUser   = user;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Theme.BG);
        header.setBorder(new EmptyBorder(22, 24, 14, 24));

        String title = currentUser instanceof Admin ? "All Tickets" : "My Tickets";
        JPanel hl = new JPanel();
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label(title, Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        header.add(hl, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        tfSearch = Theme.field();
        tfSearch.setPreferredSize(new Dimension(200, 36));
        tfSearch.setMaximumSize(new Dimension(200, 36));
        JButton btnSearch = Theme.ghostBtn("🔍");
        tfSearch.addActionListener(e -> refresh());
        
                actions.add(tfSearch);
        actions.add(btnSearch);

        if (currentUser instanceof Admin) {
            JButton btnAssign = Theme.primaryBtn("Assign Ticket");
            btnAssign.addActionListener(e -> showAssignDialog());
            actions.add(btnAssign);
        }

        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Table ──
        tableModel = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);

        // Column widths
        int[] widths = {40, 110, 220, 70, 100, 100, 100, 130};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Double-click to view detail
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showDetail();
            }
        });

        JScrollPane scroll = Theme.scrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ── Footer bar ──
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        footer.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
        JLabel tip = Theme.muted("Double-click a row to view full ticket details");
        footer.add(tip);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        String kw = tfSearch != null ? tfSearch.getText().trim().toLowerCase() : "";
        tableModel.setRowCount(0);

        List<Ticket> list = currentUser instanceof Admin
            ? ticketService.getAllTickets()
            : ticketService.getTicketsByUser(currentUser.getId());

        int shown = 0;
        for (Ticket t : list) {
            if (!kw.isEmpty() &&
                !t.getTitle().toLowerCase().contains(kw) &&
                !t.getType().toLowerCase().contains(kw) &&
                !t.getStatus().name().toLowerCase().contains(kw)) continue;

            tableModel.addRow(new Object[]{
                t.getId(), t.getType(), t.getTitle(),
                t.getCreatedByName(), t.getAssignedToName(),
                t.getCreatedAtFormatted()
            });
            shown++;
        }
    }

    private void showAssignDialog() {
        List<Ticket> tickets = ticketService.getAllTickets()
            .stream().filter(t -> t.getAssignedToId() == null
                || t.getStatus() == TicketStatus.OPEN).toList();
        List<Agent> agents = userService.getAllAgents();

        if (tickets.isEmpty()) { info("No unassigned open tickets."); return; }
        if (agents.isEmpty())  { info("No agents available. Create an agent account first."); return; }

        JDialog dlg = dialog("Assign Ticket to Agent", 440, 340);
        JPanel content = new JPanel();
        content.setBackground(Theme.SURFACE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 32, 16, 32));
        
}
