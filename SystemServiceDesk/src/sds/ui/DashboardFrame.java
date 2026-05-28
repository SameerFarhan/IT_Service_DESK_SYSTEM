/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.*;
import sds.service.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 *
 * @author namishraniga
 */
public class DashboardFrame {
    public class DashboardFrame extends JFrame {

    private final User              currentUser;
    private final JFrame            loginFrame;
    private final UserService       userService     = new UserService();
    private final ArticleService    articleService  = new ArticleService();
    private final NotificationService notifService  = new NotificationService();

    private JPanel    contentArea;
    private CardLayout cardLayout;
    private String    activeCard = "";

    // Notification bell
    private JButton          bellBtn;
    private JLabel           bellBadge;
    private NotificationPanel notifPanel;

    // Panels
    private AdminDashPanel   adminDash;
    private SubmitTicketPanel submitPanel;
    private AgentPanel       agentPanel;
    private ManageUsersPanel usersPanel;
    private KBPanel          kbPanel;

    public DashboardFrame(User user, JFrame loginFrame) {
        this.currentUser = user;
        this.loginFrame  = loginFrame;

        ticketService.addObserver(notifService);

        setTitle("IT Service Desk  ·  " + user.getName() + "  [" + user.getRole() + "]");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { confirmExit(); }
        });
        setSize(1200, 730);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);

        buildUI();
        startBadgePoller();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildNavRail(), buildContentArea());
        split.setDividerSize(1);
        split.setEnabled(false);
        split.setDividerLocation(232);
        split.setBackground(Theme.BORDER);
        add(split, BorderLayout.CENTER);

        switch (currentUser.getRole()) {
            case "Admin" -> showCard("dash");
            case "Agent" -> showCard("agentTickets");
            default      -> showCard("submit");
        }
    }

    // Top bar 
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(0, 20, 0, 20)
        ));
        bar.setPreferredSize(new Dimension(0, 52));

        JLabel logo = Theme.label("  🖥  IT Service Desk", Theme.FONT_H2, Theme.ACCENT);
        bar.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        right.add(Theme.label(currentUser.getName(), Theme.FONT_BOLD, Theme.TEXT));
        right.add(Theme.label("[" + currentUser.getRole() + "]", Theme.FONT_SMALL, Theme.ACCENT));
        right.add(Theme.hgap(6));

        // ── Notification bell ──
        notifPanel = new NotificationPanel(this, currentUser.getId(),
            notifService, this::refreshBadge);

        bellBtn = new JButton("🔔");
        bellBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        bellBtn.setBackground(Theme.SURFACE);
        bellBtn.setFocusPainted(false);
        bellBtn.setBorderPainted(false);
        bellBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bellBtn.setPreferredSize(new Dimension(36, 36));
        bellBtn.addActionListener(e -> {
            if (notifPanel.isVisible()) {
                notifPanel.setVisible(false);
            } else {
                notifPanel.showBelow(bellBtn);
            }
        });
        bellBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { bellBtn.setBackground(Theme.SURFACE2); }
            public void mouseExited(MouseEvent e)  { bellBtn.setBackground(Theme.SURFACE); }
        });

}
