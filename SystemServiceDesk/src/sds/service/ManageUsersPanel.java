/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.model.User;
import sds.service.UserService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
/**
 *
 * @author namishraniga
 */
public class ManageUsersPanel extends JPanel {
    
    private final UserService userService;
    private DefaultTableModel tableModel;
    private JTable            table;
    private JLabel            lblCount;

    public ManageUsersPanel(UserService us) {
        this.userService = us;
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
        JLabel lbl = Theme.label("Manage Users", Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(lblCount);
        header.add(hl, BorderLayout.WEST);

        JButton btnAdd = Theme.successBtn("+ Create Account");
        btnAdd.addActionListener(e -> showCreateDialog());
        JPanel br = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        header.add(br, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Username", "Role", "Email", "Dept / Specialty"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        add(Theme.scrollPane(table), BorderLayout.CENTER);

        // Footer
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
        JButton btnDel = Theme.dangerBtn("Delete Selected User");
        bar.add(btnDel);
        bar.add(Theme.muted("  Admin accounts cannot be deleted."));
        add(bar, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<User> users = userService.getAllUsers();
        for (User u : users) {
            String extra = switch (u.getRole()) {
                case "Agent"    -> { var a = (sds.model.Agent) u; yield a.getSpecialty(); }
                case "Employee" -> { var e = (sds.model.Employee) u; yield e.getDepartment(); }
                default -> "—";
            };
            tableModel.addRow(new Object[]{u.getId(), u.getName(), u.getRole(), u.getEmail(), extra});
        }
        lblCount.setText(users.size() + " user" + (users.size() == 1 ? "" : "s") + " registered");
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a user first."); return; }
        int    id   = (int)   tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String name = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);
        if ("Admin".equals(role)) { info("Admin accounts cannot be deleted."); return; }
        int r = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + name + "\"?  This cannot be undone.",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            if (userService.deleteUser(id)) { refresh(); info("User deleted."); }
            else info("Failed to delete user.");
        }
    }
}
