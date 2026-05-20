/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.model.Employee;
import sds.service.TicketService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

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
}
