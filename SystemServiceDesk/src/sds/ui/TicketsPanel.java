/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.enums.TicketStatus;
import sds.model.*;
import sds.service.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import sds.service.TicketService;
import sds.service.UserService;
/**
 *
 * @author namishraniga
 */
public class TicketsPanel extends JPanel {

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
        hl.setOpaque(false);
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label(title, Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        lblCount.setAlignmentX(LEFT_ALIGNMENT);
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(lblCount);
        header.add(hl, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        tfSearch = Theme.field();
        tfSearch.setPreferredSize(new Dimension(200, 36));
        tfSearch.setMaximumSize(new Dimension(200, 36));
        JButton btnSearch = Theme.ghostBtn("🔍");
        btnSearch.addActionListener(e -> refresh());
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
        footer.setBackground(Theme.SURFACE);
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
                t.getPriority().name(), t.getStatus().display(),
                t.getCreatedByName(), t.getAssignedToName(),
                t.getCreatedAtFormatted()
            });
            shown++;
        }
        lblCount.setText(shown + " ticket" + (shown == 1 ? "" : "s"));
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

        // Ticket selector
        String[] tOpts = tickets.stream()
            .map(t -> "#" + t.getId() + " — " + truncate(t.getTitle(), 35))
            .toArray(String[]::new);
        JComboBox<String> cTicket = Theme.combo(tOpts);
        cTicket.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cTicket.setAlignmentX(LEFT_ALIGNMENT);

        // Agent selector
        String[] aOpts = agents.stream()
            .map(a -> a.getName() + " (" + a.getSpecialty() + ")")
            .toArray(String[]::new);
        JComboBox<String> cAgent = Theme.combo(aOpts);
        cAgent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cAgent.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblErr = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        lblErr.setAlignmentX(LEFT_ALIGNMENT);

        JButton ok = Theme.primaryBtn("Assign →");
        ok.setAlignmentX(LEFT_ALIGNMENT);
        ok.addActionListener(e -> {
            int ti = cTicket.getSelectedIndex();
            int ai = cAgent.getSelectedIndex();
            if (ti < 0 || ai < 0) { lblErr.setText("Please make a selection."); return; }
            Ticket ticket = tickets.get(ti);
            Agent  agent  = agents.get(ai);
            boolean ok2 = ticketService.assignTicket(ticket.getId(), agent.getId(), agent.getName());
            if (ok2) { refresh(); dlg.dispose(); info("Ticket assigned to " + agent.getName() + "."); }
            else lblErr.setText("Assignment failed — check database.");
        });

        addRow(content, "Select Ticket:", cTicket);
        content.add(Theme.vgap(14));
        addRow(content, "Assign To:", cAgent);
        content.add(Theme.vgap(8));
        content.add(lblErr);
        content.add(Theme.vgap(16));
        content.add(ok);

        dlg.add(content);
        dlg.setVisible(true);
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Ticket t = ticketService.getTicketById(id);
        if (t == null) return;

        JDialog dlg = dialog("Ticket #" + id + " — " + t.getTitle(), 600, 480);
        JPanel p = new JPanel();
        p.setBackground(Theme.SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 28, 16, 28));

        addDetailRow(p, "Type",        t.getType());
        addDetailRow(p, "Priority",    t.getPriority().name());
        addDetailRow(p, "Status",      t.getStatus().display());
        addDetailRow(p, "Created By",  t.getCreatedByName());
        addDetailRow(p, "Assigned To", t.getAssignedToName());
        addDetailRow(p, "Created",     t.getCreatedAtFormatted());
        p.add(Theme.vgap(12));
        p.add(Theme.separator());
        p.add(Theme.vgap(12));

        JLabel lDesc = Theme.label("Description", Theme.FONT_BOLD, Theme.TEXT_MUTE);
        lDesc.setAlignmentX(LEFT_ALIGNMENT);
        JTextArea taDesc = Theme.textArea(4);
        taDesc.setText(t.getDescription());
        taDesc.setEditable(false);
        taDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        p.add(lDesc); p.add(Theme.vgap(4)); p.add(taDesc);

        if (t.getResolution() != null && !t.getResolution().isBlank()) {
            p.add(Theme.vgap(12));
            JLabel lRes = Theme.label("Resolution", Theme.FONT_BOLD, Theme.SUCCESS);
            lRes.setAlignmentX(LEFT_ALIGNMENT);
            JTextArea taRes = Theme.textArea(3);
            taRes.setText(t.getResolution());
            taRes.setEditable(false);
            taRes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            p.add(lRes); p.add(Theme.vgap(4)); p.add(taRes);
        }

        JButton close = Theme.ghostBtn("Close");
        close.setAlignmentX(LEFT_ALIGNMENT);
        close.addActionListener(e -> dlg.dispose());
        p.add(Theme.vgap(16));
        p.add(close);

        dlg.add(Theme.scrollPane(p));
        dlg.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void addRow(JPanel p, String lbl, JComponent comp) {
        JLabel l = Theme.label(lbl, Theme.FONT_BOLD, Theme.TEXT_MUTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Theme.vgap(5)); p.add(comp);
    }

    private void addDetailRow(JPanel p, String key, String val) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel k = Theme.label(key + ":  ", Theme.FONT_BOLD, Theme.TEXT_MUTE);
        JLabel v = Theme.label(val, Theme.FONT_BODY, Theme.TEXT);
        row.add(k); row.add(v);
        p.add(row);
    }

    private JDialog dialog(String title, int w, int h) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(w, h); d.setLocationRelativeTo(this);
        d.getContentPane().setBackground(Theme.SURFACE);
        d.setLayout(new BorderLayout());
        return d;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
