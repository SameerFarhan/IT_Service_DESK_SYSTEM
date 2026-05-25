/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.User;
import sds.service.UserService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import sds.service.UserService;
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
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label("Manage Users", Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        lblCount.setAlignmentX(LEFT_ALIGNMENT);
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(lblCount);
        header.add(hl, BorderLayout.WEST);

        JButton btnAdd = Theme.successBtn("+ Create Account");
        btnAdd.addActionListener(e -> showCreateDialog());
        JPanel br = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        br.setOpaque(false); br.add(btnAdd);
        header.add(br, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Username", "Role", "Email", "Dept / Specialty"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        int[] widths = {50, 140, 90, 180, 160};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        add(Theme.scrollPane(table), BorderLayout.CENTER);

        // Footer
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
        JButton btnDel = Theme.dangerBtn("Delete Selected User");
        btnDel.addActionListener(e -> deleteSelected());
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
        String role = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 2);
        if ("Admin".equals(role)) { info("Admin accounts cannot be deleted."); return; }
        int r = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + name + "\"?  This cannot be undone.",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            if (userService.deleteUser(id)) { refresh(); info("User deleted."); }
            else info("Failed to delete user.");
        }
    }

    private void showCreateDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Create New User Account", true);
        dlg.setSize(420, 420);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.SURFACE);
        dlg.setLayout(new BorderLayout());

        JPanel p = new JPanel();
        p.setBackground(Theme.SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(28, 36, 20, 36));

        JLabel header = Theme.label("Create Account", Theme.FONT_H2, Theme.TEXT);
        header.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> cRole = Theme.combo(new String[]{"Employee", "Agent"});
        cRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cRole.setAlignmentX(LEFT_ALIGNMENT);

        JTextField tfUser  = Theme.field();
        JTextField tfEmail = Theme.field();
        JTextField tfExtra = Theme.field();
        JPasswordField tfPass = Theme.passwordField();

        JLabel lblExtra = Theme.label("Department", Theme.FONT_BOLD, Theme.TEXT_MUTE);
        lblExtra.setAlignmentX(LEFT_ALIGNMENT);

        cRole.addActionListener(e -> {
            boolean isAgent = cRole.getSelectedIndex() == 1;
            lblExtra.setText(isAgent ? "Specialty / Team" : "Department");
        });

        JLabel lblErr = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        lblErr.setAlignmentX(LEFT_ALIGNMENT);

        JButton ok = Theme.successBtn("Create Account");
        ok.setAlignmentX(LEFT_ALIGNMENT);
        ok.addActionListener(e -> {
            String role  = (String) cRole.getSelectedItem();
            String uname = tfUser.getText().trim();
            String pass  = new String(tfPass.getPassword());
            String email = tfEmail.getText().trim();
            String extra = tfExtra.getText().trim();
            String err = userService.createUser(uname, pass, role, email, extra);
            if (err != null) { lblErr.setText("⚠  " + err); }
            else { refresh(); dlg.dispose(); info("Account \"" + uname + "\" created."); }
        });

        addF(p, "Account Type",  cRole);   p.add(Theme.vgap(12));
        addF(p, "Username",      tfUser);  p.add(Theme.vgap(12));
        addF(p, "Password",      tfPass);  p.add(Theme.vgap(12));
        addF(p, "Email",         tfEmail); p.add(Theme.vgap(12));
        p.add(lblExtra); p.add(Theme.vgap(5)); p.add(tfExtra); p.add(Theme.vgap(10));
        p.add(lblErr); p.add(Theme.vgap(14));
        p.add(ok);

        dlg.add(header, BorderLayout.NORTH);
        dlg.add(p, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void addF(JPanel p, String label, JComponent comp) {
        JLabel l = Theme.label(label, Theme.FONT_BOLD, Theme.TEXT_MUTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Theme.vgap(4)); p.add(comp);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
