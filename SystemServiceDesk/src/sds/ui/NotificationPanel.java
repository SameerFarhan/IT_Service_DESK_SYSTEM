/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.Notification;
import sds.service.NotificationService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import sds.service.NotificationService;

/**
 *
 * @author namishraniga
 */
public class NotificationPanel extends JDialog {

    private final int                 userId;
    private final NotificationService notifService;
    private final Runnable            onRead;   // callback to refresh the bell badge

    private JPanel listPanel;
    private JLabel lblHeader;

    public NotificationPanel(Frame owner, int userId,
                             NotificationService ns, Runnable onRead) {
        super(owner, false); // non-modal so user can keep working
        this.userId      = userId;
        this.notifService = ns;
        this.onRead       = onRead;

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0)); // transparent root
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.SURFACE);
        root.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));
        root.setPreferredSize(new Dimension(380, 500));

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE2);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(12, 16, 12, 12)
        ));

        lblHeader = Theme.label("Notifications", Theme.FONT_H2, Theme.TEXT);
        header.add(lblHeader, BorderLayout.WEST);

        JPanel headerBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        headerBtns.setOpaque(false);

        JButton btnMarkAll = Theme.ghostBtn("Mark all read");
        btnMarkAll.setFont(Theme.FONT_SMALL);
        btnMarkAll.addActionListener(e -> { notifService.markAllRead(userId); refresh(); onRead.run(); });

        JButton btnClear = Theme.dangerBtn("Clear all");
        btnClear.setFont(Theme.FONT_SMALL);
        btnClear.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                "Clear all notifications?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                notifService.clearAll(userId); refresh(); onRead.run();
            }
        });

        JButton btnClose = new JButton("✕");
        btnClose.setFont(Theme.FONT_SMALL);
        btnClose.setBackground(Theme.SURFACE2);
        btnClose.setForeground(Theme.TEXT_MUTE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> setVisible(false));

        headerBtns.add(btnMarkAll);
        headerBtns.add(btnClear);
        headerBtns.add(btnClose);
        header.add(headerBtns, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Scrollable list ──
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.SURFACE);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
        pack();
    }

    public void refresh() {
        listPanel.removeAll();
        List<Notification> list = notifService.getForUser(userId);

        int unread = (int) list.stream().filter(n -> !n.isRead()).count();
        lblHeader.setText("Notifications" + (unread > 0 ? "  (" + unread + " new)" : ""));

        if (list.isEmpty()) {
            JLabel empty = Theme.muted("No notifications yet.");
            empty.setBorder(new EmptyBorder(24, 20, 24, 20));
            empty.setAlignmentX(LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (Notification n : list) {
                listPanel.add(buildRow(n));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildRow(Notification n) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(n.isRead() ? Theme.SURFACE : new Color(30, 45, 65));
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(12, 14, 12, 14)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Coloured left accent bar for unread
        if (!n.isRead()) {
            JPanel accent = new JPanel();
            accent.setBackground(Theme.ACCENT);
            accent.setPreferredSize(new Dimension(3, 0));
            row.add(accent, BorderLayout.WEST);
        }

        // Icon
        JLabel icon = new JLabel(n.icon());
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        icon.setVerticalAlignment(SwingConstants.TOP);
        icon.setBorder(new EmptyBorder(0, 6, 0, 6));

        // Message + time
        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel msg = new JLabel("<html><body style='width:270px'>" +
            escHtml(n.getMessage()) + "</body></html>");
        msg.setFont(n.isRead() ? Theme.FONT_BODY : Theme.FONT_BOLD);
        msg.setForeground(n.isRead() ? Theme.TEXT_MUTE : Theme.TEXT);

        JLabel time = Theme.muted(n.getTimeFormatted());
        time.setFont(Theme.FONT_SMALL);

        textCol.add(msg);
        textCol.add(Theme.vgap(3));
        textCol.add(time);

        row.add(icon, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);

        // Mark-read on click
        if (!n.isRead()) {
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    notifService.markRead(n.getId());
                    refresh();
                    onRead.run();
                }
                public void mouseEntered(MouseEvent e) { row.setBackground(new Color(40, 58, 80)); }
                public void mouseExited(MouseEvent e)  { row.setBackground(new Color(30, 45, 65)); }
            });
        }

        return row;
    }

    public void showBelow(Component anchor) {
        refresh();
        Point p = anchor.getLocationOnScreen();
        int x = p.x + anchor.getWidth() - getWidth();
        int y = p.y + anchor.getHeight() + 4;
        setLocation(x, y);
        setVisible(true);
        toFront();
    }

    private String escHtml(String s) {
        return s == null ? "" : s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
