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

}
