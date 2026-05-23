/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.model.Notification;
import sds.service.NotificationService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 *
 * @author namishraniga
 */
public class NotificationPanel extends JDialog {
        private final int                 userId;
    private final NotificationService notifService;
    private final Runnable            onRead;   

    private JPanel listPanel;
    private JLabel lblHeader;

    public NotificationPanel(Frame owner, int userId,
                             NotificationService ns, Runnable onRead) {
        super(owner, false); 
        this.userId      = userId;
        this.notifService = ns;
        this.onRead       = onRead;

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0)); 
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));
        root.setPreferredSize(new Dimension(380, 500));

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE2);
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
}
