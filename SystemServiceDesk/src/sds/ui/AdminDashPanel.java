/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.Ticket;
import sds.service.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;
import sds.service.TicketService;
import sds.service.UserService;

/**
 *
 * @author namishraniga
 */
public class AdminDashPanel extends JPanel {

    private final TicketService ticketService;
    private final UserService   userService;

    private JLabel   lblTotal, lblOpen, lblInProg, lblResolved, lblAgents;
    private JPanel   recentBody;   // rebuilt each refresh — no spacing issues
    private DonutWidget donut;

    public AdminDashPanel(TicketService ts, UserService us) {
        this.ticketService = ts;
        this.userService   = us;
        setBackground(Theme.BG);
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
        btnRow.setBackground(Theme.BG);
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
        
        cards.add(statCard(lblTotal,    "Total Tickets", "📋"));
        cards.add(statCard(lblOpen,     "Open",          "🔴"));
        cards.add(statCard(lblInProg,   "In Progress",   "🟡"));
        cards.add(statCard(lblResolved, "Resolved",      "🟢"));
        cards.add(statCard(lblAgents,   "Active Agents", "👤"));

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
        recentBody.setLayout(new BoxLayout(recentBody, BoxLayout.Y_AXIS));
        JScrollPane rScroll = new JScrollPane(recentBody);
        rScroll.setBorder(null);
        rScroll.getViewport().setBackground(Theme.SURFACE);
        recentCard.add(rTitle, BorderLayout.NORTH);
        recentCard.add(rScroll, BorderLayout.CENTER);

        // Donut chart
        JPanel donutCard = Theme.card();
        donutCard.setLayout(new BorderLayout(0, 10));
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
        int limit = Math.min(8, all.size());
        if (limit == 0) {
            JLabel empty = Theme.muted("No tickets yet.");
            empty.setBorder(new EmptyBorder(12, 4, 4, 4));
            recentBody.add(empty);
        } else {
            for (int i = 0; i < limit; i++) {
                recentBody.add(recentRow(all.get(i)));
            }
        }
        recentBody.revalidate();
        recentBody.repaint();

        donut.setCounts(c[0], c[1], c[2], c[3]);
    }

    private JPanel recentRow(Ticket t) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(7, 4, 7, 4)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel id   = Theme.label("#" + t.getId(), Theme.FONT_BOLD, Theme.ACCENT);
        id.setPreferredSize(new Dimension(36, 20));

        JLabel name = Theme.label(truncate(t.getTitle(), 28), Theme.FONT_BODY, Theme.TEXT);

        String statusTxt = t.getStatus().display();
        Color  statusClr = Theme.statusColor(t.getStatus().name());
        JLabel status = Theme.label(statusTxt, Theme.FONT_SMALL, statusClr);
        status.setHorizontalAlignment(SwingConstants.RIGHT);
        status.setPreferredSize(new Dimension(90, 20));

        row.add(id, BorderLayout.WEST);
        row.add(name, BorderLayout.CENTER);
        row.add(status, BorderLayout.EAST);
        return row;
    }

    // ── Stat card helpers ─────────────────────────────────────────────────────
private JPanel statCard(JLabel val, String caption, String emoji) {
    private JPanel statCard(JLabel val, String caption) {
        JPanel p = Theme.card();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(emoji, SwingConstants.CENTER);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        ic.setAlignmentX(CENTER_ALIGNMENT);
        val.setFont(new Font("Segoe UI", Font.BOLD, 32));
        val.setAlignmentX(CENTER_ALIGNMENT);
        JLabel cap = Theme.muted(caption);
        cap.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalGlue());
        p.add(ic); p.add(Theme.vgap(6));
        p.add(val); p.add(Theme.vgap(4));
        p.add(cap); p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel statValue(String text, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        return l;
    }

    // ── Reports ───────────────────────────────────────────────────────────────
    private void showSLAReport() {
        List<Ticket> all = ticketService.getAllTickets();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-22s %-16s %8s   %s%n",
            "ID", "Title", "Type", "SLA(hrs)", "Status"));
        sb.append("─".repeat(72)).append("\n");
        if (all.isEmpty()) {
            sb.append("No tickets in system.\n");
        } else {
            for (Ticket t : all) {
                sb.append(String.format("#%-5d %-22s %-16s %8d   %s%n",
                    t.getId(),
                    truncate(t.getTitle(), 22),
                    truncate(t.getType(), 16),
                    t.getSlaHours(),
                    t.getStatus().display()));
            }
        }
        showReport("SLA Compliance Report", sb.toString());
    }

    private void showReport(String title, String content) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(640, 460);
        d.setLocationRelativeTo(this);
        d.getContentPane().setBackground(Theme.SURFACE);
        d.setLayout(new BorderLayout());

        JTextArea ta = new JTextArea(content);
        ta.setEditable(false);
        ta.setFont(Theme.FONT_MONO);
        ta.setBackground(Theme.SURFACE);
        ta.setForeground(Theme.TEXT);
        ta.setBorder(new EmptyBorder(20, 24, 20, 24));

        d.add(Theme.scrollPane(ta), BorderLayout.CENTER);

        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        bp.setBackground(Theme.SURFACE);
        JButton close = Theme.ghostBtn("Close");
        close.addActionListener(e -> d.dispose());
        bp.add(close);
        d.add(bp, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    public static Color statusColor(String status) {
        if (status == null) return Theme.TEXT_MUTE;
        return switch (status) {
            case "OPEN"        -> Theme.DANGER;
            case "IN_PROGRESS" -> Theme.WARNING;
            case "RESOLVED"    -> Theme.SUCCESS;
            case "CLOSED"      -> Theme.TEXT_MUTE;
            default            -> Theme.TEXT;
        };
    }

    // ── Donut widget ──────────────────────────────────────────────────────────
    static class DonutWidget extends JPanel {
        private int open, inProg, resolved, closed;
        private final Color[] COLORS = {Theme.DANGER, Theme.WARNING, Theme.SUCCESS, Theme.TEXT_MUTE};

        DonutWidget() { setBackground(Theme.SURFACE); setOpaque(false); }

        void setCounts(int o, int i, int r, int c) {
            open=o; inProg=i; resolved=r; closed=c; repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int total = open + inProg + resolved + closed;
            int sz    = Math.min(getWidth(), getHeight()) - 60;
            if (sz < 30) { g2.dispose(); return; }
            int x = (getWidth() - sz) / 2, y = 10;

            if (total == 0) {
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(26f));
                g2.drawOval(x, y, sz, sz);
            } else {
                int[] vals = {open, inProg, resolved, closed};
                double startAngle = 90;
                for (int i = 0; i < vals.length; i++) {
                    if (vals[i] == 0) continue;
                    double sweep = 360.0 * vals[i] / total;
                    g2.setColor(COLORS[i]);
                    g2.setStroke(new BasicStroke(26f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
                    g2.drawArc(x, y, sz, sz, (int) startAngle, -(int) sweep);
                    startAngle -= sweep;
                }
                // Centre label
                g2.setColor(Theme.TEXT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                String t = String.valueOf(total);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, y + sz / 2 + 8);
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTE);
                g2.drawString("total", (getWidth() - g2.getFontMetrics().stringWidth("total")) / 2,
                    y + sz / 2 + 24);
            }
            // Legend
            String[] lbls = {"Open", "In Progress", "Resolved", "Closed"};
            int[] vals2 = {open, inProg, resolved, closed};
            int ly = y + sz + 16, lx = 8;
            for (int i = 0; i < 4; i++) {
                g2.setColor(COLORS[i]);
                g2.fillRoundRect(lx, ly, 10, 10, 4, 4);
                g2.setColor(Theme.TEXT_MUTE);
                g2.setFont(Theme.FONT_SMALL);
                String leg = lbls[i] + " (" + vals2[i] + ")";
                g2.drawString(leg, lx + 14, ly + 10);
                lx += g2.getFontMetrics().stringWidth(leg) + 22;
                if (lx > getWidth() - 80) { lx = 8; ly += 18; }
            }
            g2.dispose();
        }
    }
}
