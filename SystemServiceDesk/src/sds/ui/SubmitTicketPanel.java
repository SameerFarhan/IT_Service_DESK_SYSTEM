/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.Employee;
import sds.service.TicketService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import sds.service.TicketService;

/**
 *
 * @author namishraniga
 */
public class SubmitTicketPanel extends JPanel {

    private final Employee      employee;
    private final TicketService ticketService;

    private JComboBox<String> cType, cPriority;
    private JTextField        tfTitle;
    private JTextArea         taDesc;
    private JLabel            lblResult;

    private static final String[] TYPES     = {"Incident", "Service Request", "Change Request", "Problem"};
    private static final String[] PRIORITIES = {"LOW — response within 72 hrs",
                                                "MEDIUM — response within 48 hrs",
                                                "HIGH — response within 24 hrs"};

    public SubmitTicketPanel(Employee emp, TicketService ts) {
        this.employee      = emp;
        this.ticketService = ts;
        setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel form = Theme.card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(560, 560));
        form.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(36, 44, 36, 44)
        ));

        JLabel title = Theme.label("Submit a Support Ticket", Theme.FONT_TITLE, Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = Theme.muted("Describe your issue and our team will respond promptly.");
        sub.setAlignmentX(LEFT_ALIGNMENT);

        // Type
        cType = Theme.combo(TYPES);
        cType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cType.setAlignmentX(LEFT_ALIGNMENT);

        // Title
        tfTitle = Theme.field();

        // Description
        taDesc = Theme.textArea(5);
        JScrollPane descScroll = new JScrollPane(taDesc);
        descScroll.setBorder(new LineBorder(Theme.BORDER, 1));
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        descScroll.setAlignmentX(LEFT_ALIGNMENT);

        // Priority
        cPriority = Theme.combo(PRIORITIES);
        cPriority.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cPriority.setAlignmentX(LEFT_ALIGNMENT);

        lblResult = Theme.label("", Theme.FONT_BOLD, Theme.SUCCESS);
        lblResult.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnSubmit = Theme.successBtn("Submit Ticket  →");
        btnSubmit.setAlignmentX(LEFT_ALIGNMENT);
        btnSubmit.addActionListener(e -> doSubmit());

        form.add(title); form.add(Theme.vgap(4));
        form.add(sub);   form.add(Theme.vgap(20));
        form.add(Theme.separator()); form.add(Theme.vgap(20));

        addField(form, "Ticket Type",   cType);      form.add(Theme.vgap(14));
        addField(form, "Title",         tfTitle);    form.add(Theme.vgap(14));
        addField(form, "Description",   descScroll); form.add(Theme.vgap(14));
        addField(form, "Priority",      cPriority);  form.add(Theme.vgap(22));

        form.add(btnSubmit);
        form.add(Theme.vgap(10));
        form.add(lblResult);

        add(form);
    }

    private void addField(JPanel p, String label, JComponent comp) {
        JLabel l = Theme.label(label, Theme.FONT_BOLD, Theme.TEXT_MUTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Theme.vgap(5)); p.add(comp);
    }

    private void doSubmit() {
        String type  = (String) cType.getSelectedItem();
        String title = tfTitle.getText().trim();
        String desc  = taDesc.getText().trim();
        String prioRaw = (String) cPriority.getSelectedItem();
        String prio  = prioRaw.startsWith("HIGH") ? "HIGH"
                     : prioRaw.startsWith("MEDIUM") ? "MEDIUM" : "LOW";

        String err = ticketService.createTicket(type, title, desc, prio,
            employee.getId(), employee.getName());

        if (err != null) {
            lblResult.setForeground(Theme.DANGER);
            lblResult.setText("⚠  " + err);
        } else {
            tfTitle.setText("");
            taDesc.setText("");
            cType.setSelectedIndex(0);
            cPriority.setSelectedIndex(0);
            lblResult.setForeground(Theme.SUCCESS);
            lblResult.setText("✔  Ticket submitted successfully! We'll be in touch.");
        }
    }
}