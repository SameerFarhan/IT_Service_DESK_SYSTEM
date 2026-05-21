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
    private Table            table;
    private JLabel            lblCount;

    private static final String[] COLS =
        {"#", "Type", "Title", "Priority", "Status", "Submitted By", "SLA Hours", "Updated"};

    public AgentPanel(Agent agent, TicketService ts) {
        this.agent         = agent;
        this.ticketService = ts;
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(new EmptyBorder(22, 24, 14, 24));

        JPanel hl = new JPanel();
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label("My Assigned Tickets", Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lblCount = Theme.muted("Loading…");
        lblCount.setAlignmentX(LEFT_ALIGNMENT);
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(lblCount);
        header.add(hl, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

}
