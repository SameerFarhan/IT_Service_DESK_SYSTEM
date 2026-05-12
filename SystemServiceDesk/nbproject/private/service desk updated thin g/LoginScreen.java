package sds.gui;

import sds.model.*;
import sds.service.*;
import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JFrame {

    private UserService userService;
    private TicketService ticketService;

    // Colours
    private static final Color NAVY     = new Color(28, 54, 94);
    private static final Color BLUE     = new Color(46, 134, 193);
    private static final Color WHITE    = Color.WHITE;
    private static final Color LIGHT_BG = new Color(240, 244, 248);

    public LoginScreen(UserService userService, TicketService ticketService) {
        this.userService   = userService;
        this.ticketService = ticketService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Service Desk System — Login");
        setSize(460, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT_BG);

        // Top banner
        JPanel banner = new JPanel();
        banner.setBackground(NAVY);
        banner.setPreferredSize(new Dimension(460, 120));
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Service Desk System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Please sign in to continue");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(180, 200, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        banner.add(Box.createVerticalGlue());
        banner.add(title);
        banner.add(Box.createVerticalStrut(6));
        banner.add(subtitle);
        banner.add(Box.createVerticalGlue());

        // Form panel
        JPanel form = new JPanel();
        form.setBackground(LIGHT_BG);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(40, 60, 30, 60));

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(NAVY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField userField = new JTextField();
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        userField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passLabel.setForeground(NAVY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField passField = new JPasswordField();
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error label
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login button
        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(BLUE);
        loginBtn.setForeground(WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Register link
        JButton registerBtn = new JButton("Don't have an account? Register here");
        registerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerBtn.setForeground(BLUE);
        registerBtn.setBackground(LIGHT_BG);
        registerBtn.setBorderPainted(false);
        registerBtn.setFocusPainted(false);
        registerBtn.setOpaque(false);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Login action
        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                return;
            }

            User user = userService.login(username, password);
            if (user == null) {
                errorLabel.setText("Invalid username or password.");
                passField.setText("");
                return;
            }

            dispose();
            openDashboard(user);
        });

        // Register action
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterScreen(userService, ticketService).setVisible(true);
        });

        // Enter key triggers login
        passField.addActionListener(e -> loginBtn.doClick());

        // Assemble form
        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(userField);
        form.add(Box.createVerticalStrut(20));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passField);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(20));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(12));
        form.add(registerBtn);

        main.add(banner, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);

        add(main);
        setVisible(true);
    }

    private void openDashboard(User user) {
        switch (user.getRole()) {
            case "Employee" ->
                new EmployeeDashboard(user, userService, ticketService).setVisible(true);
            case "Agent" ->
                new AgentDashboard(user, userService, ticketService).setVisible(true);
            case "Admin" ->
                new AdminDashboard(user, userService, ticketService).setVisible(true);
        }
    }
}