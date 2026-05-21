/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.enums.TicketStatus;
import sds.model.*;
import sds.service.TicketService;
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
public class AgentPanel extends JPanel{
    
    private final Agent         agent;
    private final TicketService ticketService;

    private DefaultTableModel tableModel;
    private JTable            table;
    private JLabel            lblCount;

    private static final String[] COLS =
        {"#", "Type", "Title", "Priority", "Status", "Submitted By", "SLA Hours", "Updated"};

    public AgentPanel(Agent agent, TicketService ts) {
        this.agent         = agent;
        this.ticketService = ts;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(new EmptyBorder(22, 24, 14, 24));

        JPanel hl = new JPanel();
        hl.setOpaque(false);
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label("My Assigned Tickets", Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        lblCount.setAlignmentX(LEFT_ALIGNMENT);
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(lblCount);
        header.add(hl, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);

        int[] widths = {40, 110, 240, 70, 110, 100, 80, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showUpdateDialog();
            }
        });

        add(Theme.scrollPane(table), BorderLayout.CENTER);

        // Action bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));

        JComboBox<String> cStatus = Theme.combo(new String[]{
            "IN_PROGRESS", "RESOLVED", "CLOSED"});

        JButton btnUpdate = Theme.primaryBtn("Update Status");
        btnUpdate.addActionListener(e -> quickUpdate(cStatus));

        JButton btnResolve = Theme.successBtn("Resolve with Note");
        btnResolve.addActionListener(e -> showResolveDialog());

        bar.add(Theme.label("Quick Status:", Theme.FONT_BOLD, Theme.TEXT_MUTE));
        bar.add(cStatus);
        bar.add(btnUpdate);
        bar.add(Theme.hgap(8));
        bar.add(btnResolve);
        bar.add(Theme.muted("  or double-click row for details"));
        add(bar, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Ticket> list = ticketService.getTicketsByAgent(agent.getId());
        for (Ticket t : list) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getType(), t.getTitle(),
                t.getPriority().name(), t.getStatus().display(),
                t.getCreatedByName(), t.getSlaHours() + " hrs",
                t.getCreatedAtFormatted()
            });
        }
        lblCount.setText(list.size() + " ticket" + (list.size() == 1 ? "" : "s") + " assigned to you");
    }

    private void quickUpdate(JComboBox<String> cStatus) {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a ticket first."); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        TicketStatus ns = TicketStatus.valueOf((String) cStatus.getSelectedItem());
        boolean ok = ticketService.updateStatus(id, ns, agent.getName(), "Quick status update");
        if (ok) { refresh(); info("Ticket #" + id + " updated to " + ns.display() + "."); }
        else info("Update failed.");
    }

    private void showResolveDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a ticket first."); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Resolve Ticket #" + id, true);
        dlg.setSize(480, 300);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.SURFACE);
        dlg.setLayout(new BorderLayout());

        JPanel p = new JPanel();
        p.setBackground(Theme.SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 28, 16, 28));

        JLabel l = Theme.label("Resolution / Fix Summary", Theme.FONT_BOLD, Theme.TEXT_MUTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        JTextArea ta = Theme.textArea(6);
        ta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel lblErr = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        lblErr.setAlignmentX(LEFT_ALIGNMENT);

        JButton ok = Theme.successBtn("Mark Resolved");
        ok.setAlignmentX(LEFT_ALIGNMENT);
        ok.addActionListener(e -> {
            String res = ta.getText().trim();
            if (res.isEmpty()) { lblErr.setText("Please enter a resolution note."); return; }
            boolean done = ticketService.resolveTicket(id, res);
            if (done) { refresh(); dlg.dispose(); info("Ticket #" + id + " resolved."); }
            else lblErr.setText("Failed to save resolution.");
        });

        p.add(l); p.add(Theme.vgap(6)); p.add(ta);
        p.add(Theme.vgap(8)); p.add(lblErr);
        p.add(Theme.vgap(14)); p.add(ok);
        dlg.add(p);
        dlg.setVisible(true);
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Ticket t = ticketService.getTicketById(id);
        if (t == null) return;

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Ticket #" + id, true);
        dlg.setSize(560, 400);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.SURFACE);
        dlg.setLayout(new BorderLayout());

        JPanel p = new JPanel();
        p.setBackground(Theme.SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 28, 16, 28));

        addRow(p, "Title",       t.getTitle());
        addRow(p, "Type",        t.getType());
        addRow(p, "Priority",    t.getPriority().name());
        addRow(p, "Status",      t.getStatus().display());
        addRow(p, "Submitted By",t.getCreatedByName());
        p.add(Theme.vgap(12)); p.add(Theme.separator()); p.add(Theme.vgap(12));

        JLabel ld = Theme.label("Description", Theme.FONT_BOLD, Theme.TEXT_MUTE);
        ld.setAlignmentX(LEFT_ALIGNMENT);
        JTextArea tad = Theme.textArea(4);
        tad.setText(t.getDescription()); tad.setEditable(false);
        tad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        p.add(ld); p.add(Theme.vgap(5)); p.add(tad);

        JButton close = Theme.ghostBtn("Close");
        close.setAlignmentX(LEFT_ALIGNMENT);
        close.addActionListener(e -> dlg.dispose());
        p.add(Theme.vgap(16)); p.add(close);

        dlg.add(Theme.scrollPane(p));
        dlg.setVisible(true);
    }

    private void addRow(JPanel p, String key, String val) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        row.setOpaque(false); row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.add(Theme.label(key + ":  ", Theme.FONT_BOLD, Theme.TEXT_MUTE));
        row.add(Theme.label(val, Theme.FONT_BODY, Theme.TEXT));
        p.add(row);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }   
}
