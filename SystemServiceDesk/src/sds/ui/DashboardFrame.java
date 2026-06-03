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
public class DashboardFrame extends JFrame {

    private final User              currentUser;
    private final JFrame            loginFrame;
    private final ServiceMediator   mediator        = ServiceMediator.getInstance();
    private final UserService       userService     = mediator.users();
    private final TicketService     ticketService   = mediator.tickets();
    private final ArticleService    articleService  = mediator.articles();
    private final NotificationService notifService  = mediator.notifications();

    private JPanel    contentArea;
    private CardLayout cardLayout;
    private String    activeCard = "";

    // Notification bell
    private JButton        bellBtn;
    private JLabel         bellBadge;
    private NotificationPanel notifPanel;

    // Panels
    private AdminDashPanel   adminDash;
    private TicketsPanel     ticketsPanel;
    private SubmitTicketPanel submitPanel;
    private AgentPanel       agentPanel;
    private ManageUsersPanel usersPanel;
    private KBPanel          kbPanel;

    public DashboardFrame(User user, JFrame loginFrame) {
        this.currentUser = user;
        this.loginFrame  = loginFrame;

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
        split.setBorder(null);
        split.setBackground(Theme.BORDER);
        add(split, BorderLayout.CENTER);

        switch (currentUser.getRole()) {
            case "Admin" -> showCard("dash");
            case "Agent" -> showCard("agentTickets");
            default      -> showCard("submit");
        }
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(0, 20, 0, 20)
        ));
        bar.setPreferredSize(new Dimension(0, 52));

        JPanel brandLogoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int h = getHeight();
                int circleSize = 34;
                int cy = (h - circleSize) / 2;
                g2.setColor(new Color(37, 99, 235, 40)); 
                g2.fillOval(0, cy, circleSize, circleSize);
                
                g2.setColor(Theme.ACCENT != null ? Theme.ACCENT : Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                int boxWidth = 18;
                int boxHeight = 13;
                int bx = (circleSize - boxWidth) / 2;
                int by = cy + (circleSize - boxHeight) / 2 - 2;
                g2.drawRoundRect(bx, by, boxWidth, boxHeight, 3, 3);
                
                g2.drawLine(circleSize / 2, by + boxHeight, circleSize / 2, by + boxHeight + 3);
                g2.drawLine(circleSize / 2 - 5, by + boxHeight + 3, circleSize / 2 + 5, by + boxHeight + 3);
                
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(circleSize / 2 - 3, cy + (circleSize / 2) + 1, circleSize / 2 + 3, cy + (circleSize / 2) + 1);
            }
        };
        brandLogoPanel.setOpaque(false);
        brandLogoPanel.setPreferredSize(new Dimension(185, 52));
        
        JLabel logoText = Theme.label("IT Service Desk", Theme.FONT_H2, Theme.TEXT);
        logoText.setBorder(new EmptyBorder(0, 44, 0, 0)); 
        
        brandLogoPanel.setLayout(new OverlayLayout(brandLogoPanel));
        brandLogoPanel.add(logoText);
        bar.add(brandLogoPanel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        right.add(Theme.label(currentUser.getName(), Theme.FONT_BOLD, Theme.TEXT));
        right.add(Theme.label("[" + currentUser.getRole() + "]", Theme.FONT_SMALL, Theme.ACCENT));
        right.add(Theme.hgap(6));

        // ── Notification bell ──
        notifPanel = new NotificationPanel(this, currentUser.getId(),
            notifService, this::refreshBadge);

        bellBtn = new JButton("🔔");
        
        String os = System.getProperty("os.name").toLowerCase();
        String emojiFont = "Dialog";
        if (os.contains("mac")) {
            emojiFont = "Apple Color Emoji";
        } else if (os.contains("win")) {
            emojiFont = "Segoe UI Emoji";
        } else if (os.contains("nix") || os.contains("nux")) {
            emojiFont = "Noto Color Emoji";
        }
        
        bellBtn.setFont(new Font(emojiFont, Font.PLAIN, 18));
        bellBtn.setBackground(Theme.SURFACE);
        bellBtn.setFocusPainted(false);
        bellBtn.setBorderPainted(false);
        bellBtn.setContentAreaFilled(false); 
        bellBtn.setMargin(new Insets(0, 0, 0, 0)); 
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
            public void mouseEntered(MouseEvent e) { 
                bellBtn.setOpaque(true);
                bellBtn.setBackground(Theme.SURFACE2); 
            }
            public void mouseExited(MouseEvent e)  { 
                bellBtn.setOpaque(false);
                bellBtn.setBackground(Theme.SURFACE); 
            }
        });

        // Badge (unread count bubble layout panel adjustments)
        JLayeredPane bellLayer = new JLayeredPane();
        bellLayer.setPreferredSize(new Dimension(46, 36));
        bellLayer.setOpaque(false);
        bellBtn.setBounds(0, 0, 36, 36);
        bellBadge = new JLabel("", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.DANGER);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bellBadge.setFont(new Font("Segoe UI", Font.BOLD, 9));
        bellBadge.setForeground(Color.WHITE);
        bellBadge.setBounds(22, 0, 18, 18);
        bellBadge.setVisible(false);

        bellLayer.add(bellBtn, JLayeredPane.DEFAULT_LAYER);
        bellLayer.add(bellBadge, JLayeredPane.PALETTE_LAYER);
        right.add(bellLayer);
        right.add(Theme.hgap(4));

        JButton logout = Theme.dangerBtn("Logout");
        logout.addActionListener(e -> { dispose(); loginFrame.setVisible(true); });
        right.add(logout);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Nav rail ──────────────────────────────────────────────────────────────
    private JPanel buildNavRail() {
        JPanel nav = new JPanel();
        nav.setBackground(Theme.SURFACE);
        nav.setBorder(new MatteBorder(0, 0, 0, 1, Theme.BORDER));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setPreferredSize(new Dimension(232, 0));

        nav.add(Theme.vgap(16));
        JLabel sec = Theme.muted("  NAVIGATION");
        sec.setFont(new Font("Segoe UI", Font.BOLD, 10));
        nav.add(sec);
        nav.add(Theme.vgap(8));

        switch (currentUser.getRole()) {
            case "Admin" -> {
                addNavItem(nav, "📊", "Dashboard",     "dash");
                addNavItem(nav, "🎫", "All Tickets",   "tickets");
                addNavItem(nav, "👥", "Manage Users",  "users");
                addNavItem(nav, "📚", "Knowledge Base","kb");
            }
            case "Agent" -> {
                addNavItem(nav, "📋", "My Tickets",    "agentTickets");
                addNavItem(nav, "📚", "Knowledge Base","kb");
            }
            default -> {
                addNavItem(nav, "➕", "New Ticket",    "submit");
                addNavItem(nav, "🎫", "My Tickets",    "tickets");
                addNavItem(nav, "📚", "Knowledge Base","kb");
            }
        }
        nav.add(Box.createVerticalGlue());

        // User footer
        JPanel footer = new JPanel();
        footer.setBackground(Theme.SURFACE2);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, Theme.BORDER),
            new EmptyBorder(12, 16, 12, 16)
        ));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setMaximumSize(new Dimension(232, 64));
        JLabel fn = Theme.label(currentUser.getName(), Theme.FONT_BOLD, Theme.TEXT);
        fn.setAlignmentX(LEFT_ALIGNMENT);
        String extra = currentUser instanceof Employee emp ? emp.getDepartment()
                     : currentUser instanceof Agent ag    ? ag.getSpecialty()
                     : "Administrator";
        JLabel fe = Theme.muted(extra);
        fe.setAlignmentX(LEFT_ALIGNMENT);
        footer.add(fn); footer.add(fe);
        nav.add(footer);
        return nav;
    }

    private void addNavItem(JPanel nav, String icon, String label, String card) {
        JButton b = new JButton(icon + "  " + label);
        b.setFont(Theme.FONT_BODY);
        b.setBackground(Theme.SURFACE);
        b.setForeground(Theme.TEXT_MUTE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(232, 44));
        b.setPreferredSize(new Dimension(232, 44));
        b.setBorder(new EmptyBorder(0, 18, 0, 0));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!card.equals(activeCard)) b.setBackground(Theme.SURFACE2);
            }
            public void mouseExited(MouseEvent e) {
                if (!card.equals(activeCard)) b.setBackground(Theme.SURFACE);
            }
        });
        b.addActionListener(e -> showCard(card));
        nav.add(b);
    }

    // ── Content area ──────────────────────────────────────────────────────────
    private JPanel buildContentArea() {
        contentArea = new JPanel();
        cardLayout  = new CardLayout();
        contentArea.setLayout(cardLayout);
        contentArea.setBackground(Theme.BG);

        boolean admin = "Admin".equals(currentUser.getRole());

        if (admin) {
            adminDash    = new AdminDashPanel(ticketService, userService);
            ticketsPanel = new TicketsPanel(ticketService, userService, currentUser);
            usersPanel   = new ManageUsersPanel(userService);
            kbPanel      = new KBPanel(articleService, true);
            contentArea.add(adminDash,    "dash");
            contentArea.add(ticketsPanel, "tickets");
            contentArea.add(usersPanel,   "users");
            contentArea.add(kbPanel,      "kb");

        } else if ("Agent".equals(currentUser.getRole())) {
            agentPanel = new AgentPanel((Agent) currentUser, ticketService);
            kbPanel    = new KBPanel(articleService, false);
            contentArea.add(agentPanel, "agentTickets");
            contentArea.add(kbPanel,    "kb");

        } else {
            submitPanel  = new SubmitTicketPanel((Employee) currentUser, ticketService);
            ticketsPanel = new TicketsPanel(ticketService, userService, currentUser);
            kbPanel      = new KBPanel(articleService, false);
            contentArea.add(submitPanel,  "submit");
            contentArea.add(ticketsPanel, "tickets");
            contentArea.add(kbPanel,      "kb");
        }
        return contentArea;
    }

    public void showCard(String card) {
        activeCard = card;
        if ("dash".equals(card)         && adminDash    != null) adminDash.refresh();
        if ("tickets".equals(card)      && ticketsPanel != null) ticketsPanel.refresh();
        if ("agentTickets".equals(card) && agentPanel   != null) agentPanel.refresh();
        if ("users".equals(card)        && usersPanel   != null) usersPanel.refresh();
        cardLayout.show(contentArea, card);
    }

    // ── Notification badge poller (every 10 s) ────────────────────────────────
    private void startBadgePoller() {
        refreshBadge();
        Timer timer = new Timer("notif-poller", true);
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> refreshBadge());
            }
        }, 10_000, 10_000);
    }

    private void refreshBadge() {
        int unread = notifService.getUnreadCount(currentUser.getId());
        if (unread > 0) {
            bellBadge.setText(unread > 9 ? "9+" : String.valueOf(unread));
            bellBadge.setVisible(true);
        } else {
            bellBadge.setVisible(false);
        }
    }

    private void confirmExit() {
        int r = JOptionPane.showConfirmDialog(this,
            "Exit IT Service Desk?", "Confirm Exit",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) System.exit(0);
    }
}