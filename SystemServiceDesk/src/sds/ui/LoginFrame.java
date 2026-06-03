/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.User;
import sds.service.UserService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 *
 * @author namishraniga
 */
public class LoginFrame extends JFrame {

    private final UserService  userService = new UserService();
    private JTextField         tfUser;
    private JPasswordField     tfPass;
    private JLabel             lblStatus;

    public LoginFrame() {
        setTitle("IT Service Desk — Login"); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 580); 
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        
        add(buildCard());
    }
        
    private JPanel buildCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(30, 48, 30, 48)
        ));
        card.setPreferredSize(new Dimension(380, 500));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;
        c.gridy = 0;


        JPanel logoContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // 1. Draw a clean, subtle blue accent circle background
                g2.setColor(new Color(37, 99, 235, 40)); // Modern deep blue translucent tint
                g2.fillOval((w - 64) / 2, (h - 64) / 2, 64, 64);
                
                // 2. Setup styles for drawing a sleek tech monitor geometry
                g2.setColor(Theme.TEXT != null ? Theme.TEXT : Color.WHITE);
                g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Outer monitor display box
                int boxWidth = 32;
                int boxHeight = 22;
                int bx = (w - boxWidth) / 2;
                int by = (h - boxHeight) / 2 - 4;
                g2.drawRoundRect(bx, by, boxWidth, boxHeight, 4, 4);
                
                // Monitor base/stand
                g2.drawLine(w / 2, by + boxHeight, w / 2, by + boxHeight + 6);
                g2.drawLine(w / 2 - 10, by + boxHeight + 6, w / 2 + 10, by + boxHeight + 6);
                
                // Inner terminal cursor symbol line (_)
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(w / 2 - 6, h / 2 - 2, w / 2 + 6, h / 2 - 2);
            }
        };
        logoContainer.setOpaque(false);
        // Explicitly set sizing so Java guarantees its presence in the layout frame
        logoContainer.setMinimumSize(new Dimension(380, 75));
        logoContainer.setPreferredSize(new Dimension(380, 75));

        c.insets = new Insets(10, 0, 10, 0); 
        card.add(logoContainer, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 4, 0);
        JLabel title = Theme.label("IT Service Desk", Theme.FONT_TITLE, Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 15, 0);
        JLabel sub = Theme.muted("Secure Employee Portal");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(sub, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 15, 0);
        card.add(new JSeparator(), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(Theme.label("Username", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 15, 0);
        tfUser = Theme.field();
        card.add(tfUser, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(Theme.label("Password", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        tfPass = Theme.passwordField();
        card.add(tfPass, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 10, 0);
        lblStatus = new JLabel(" ");
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.DANGER);
        card.add(lblStatus, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 15, 0);
        JButton btnLogin = Theme.button("Sign In  →", Theme.ACCENT_DIM);
        btnLogin.addActionListener(e -> doLogin());
        card.add(btnLogin, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        JLabel hint = Theme.muted("Default: admin / admin · agent1 / agent1 · emp1 / emp1");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(hint, c);

        return card;
    }

    private void doLogin() {
        String u  = tfUser.getText().trim();
        String pw = new String(tfPass.getPassword());
        User user = userService.login(u, pw);
        if (user == null) {
            lblStatus.setText("\u26A0  Invalid username or password.");
            tfPass.setText("");
            tfPass.requestFocus();
        } else {
            lblStatus.setText(" ");
            setVisible(false);
            new DashboardFrame(user, this).setVisible(true);
        }
    }
}