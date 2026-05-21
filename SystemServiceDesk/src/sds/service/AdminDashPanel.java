/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.model.Ticket;
import sds.service.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 *
 * @author namishraniga
 */
public class AdminDashPanel extends JPanel {
    
    private final TicketService ticketService;
    private final UserService   userService;

    private JLabel   lblTotal, lblOpen, lblInProg, lblResolved, lblAgents;
    private JPanel   recentBody;   
    private DonutWidget donut;

    public AdminDashPanel(TicketService ts, UserService us) {
        this.ticketService = ts;
        this.userService   = us;
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(Theme.BG);
        JPanel header = Theme.pageHeader("Admin Dashboard",
            "Real-time overview of all service desk activity");
        headerRow.add(header, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 24));
        JButton btnSys = Theme.primaryBtn("System Report");
        JButton btnSLA = Theme.ghostBtn("SLA Report");
        btnSys.addActionListener(e -> showReport("System Report", ticketService.generateSystemReport()));
        btnSLA.addActionListener(e -> showSLAReport());
        btnRow.add(btnSLA); btnRow.add(btnSys);
        headerRow.add(btnRow, BorderLayout.EAST);
        add(headerRow, BorderLayout.NORTH);

        // ── Stat cards ──
        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setBackground(Theme.BG);
        cards.setBorder(new EmptyBorder(0, 24, 0, 24));

        lblTotal    = statValue("0", Theme.ACCENT);
        lblOpen     = statValue("0", Theme.DANGER);
        lblInProg   = statValue("0", Theme.WARNING);
        lblResolved = statValue("0", Theme.SUCCESS);
        lblAgents   = statValue("0", new Color(167, 139, 250));

        cards.add(statCard(lblTotal,    "Total Tickets"));
        cards.add(statCard(lblOpen,     "Open"));
        cards.add(statCard(lblInProg,   "In Progress"));
        cards.add(statCard(lblResolved, "Resolved"));
        cards.add(statCard(lblAgents,   "Active Agents"));

        // ── Lower half ──
        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0));
        lower.setBackground(Theme.BG);
        lower.setBorder(new EmptyBorder(16, 24, 20, 24));

        JPanel recentCard = Theme.card();
        recentCard.setLayout(new BorderLayout(0, 8));
        JLabel rTitle = Theme.label("Recent Tickets", Theme.FONT_H2, Theme.TEXT);
        recentBody = new JPanel();
        recentBody.setBackground(Theme.SURFACE);
        JScrollPane rScroll = new JScrollPane(recentBody);
        rScroll.setBorder(null);
        rScroll.getViewport().setBackground(Theme.SURFACE);
        recentCard.add(rTitle, BorderLayout.NORTH);
        recentCard.add(rScroll, BorderLayout.CENTER);

        // Donut chart
        JPanel donutCard = Theme.card();
        donutCard.add(Theme.label("Ticket Distribution", Theme.FONT_H2, Theme.TEXT), BorderLayout.NORTH);
        donut = new DonutWidget();
        donutCard.add(donut, BorderLayout.CENTER);

        lower.add(recentCard);
        lower.add(donutCard);

        JPanel mid = new JPanel(new BorderLayout(0, 16));
        mid.setBackground(Theme.BG);
        mid.setBorder(new EmptyBorder(16, 0, 0, 0));
        mid.add(cards,  BorderLayout.NORTH);
        mid.add(lower,  BorderLayout.CENTER);
        add(mid, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        int[] c   = ticketService.getStatusCounts();
        int total = c[0] + c[1] + c[2] + c[3];

        lblTotal.setText(String.valueOf(total));
        lblOpen.setText(String.valueOf(c[0]));
        lblInProg.setText(String.valueOf(c[1]));
        lblResolved.setText(String.valueOf(c[2] + c[3]));
        lblAgents.setText(String.valueOf(userService.getAllAgents().size()));

        recentBody.removeAll();
        List<Ticket> all = ticketService.getAllTickets();
    
}
