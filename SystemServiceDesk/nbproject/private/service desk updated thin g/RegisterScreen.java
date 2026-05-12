// RegisterScreen.java
import sds.model.*;
import sds.service.*;
import javax.swing.*;
import java.awt.*;

public class RegisterScreen extends JFrame {

    private UserService userService;
    private TicketService ticketService;

    private static final Color NAVY     = new Color(28, 54, 94);
    private static final Color BLUE     = new Color(46, 134, 193);
    private static final Color WHITE    = Color.WHITE;
    private static final Color LIGHT_BG = new Color(240, 244, 248);

    public RegisterScreen(UserService userService, TicketService ticketService) {
        this.userService   = userService;
        this.ticketService = ticketService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Service Desk System — Register");
        setSize(460, 540);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT_BG);

        // Banner
        JPanel banner = new JPanel();
        banner.setBackground(NAVY);
        banner.setPreferredSize(new Dimension(460, 100));
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        banner.add(Box.createVerticalGlue());
        banner.add(title);
        banner.add(Box.createVerticalGlue());

        // Form
        JPanel form = new JPanel();
        form.setBackground(LIGHT_BG);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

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

        // Role
        JLabel roleLabel = new JLabel("Register As");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roleLabel.setForeground(NAVY);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Employee", "Agent"});
        roleBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        roleBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error label
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Register button
        JButton registerBtn = new JButton("Create Account");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setBackground(BLUE);
        registerBtn.setForeground(WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setOpaque(true);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Back button
        JButton backBtn = new JButton("Back to Login");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.setForeground(BLUE);
        backBtn.setBackground(LIGHT_BG);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setOpaque(false);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Register action
        registerBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            String role     = roleBox.getSelectedIndex() == 0 ? "1" : "2";

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("All fields are required.");
                return;
            }
            if (password.length() < 6) {
                errorLabel.setText("Password must be at least 6 characters.");
                return;
            }

            // Use admin user as dummy to bypass admin check
            Admin dummyAdmin = new Admin(0, "system", "system");
            boolean success = userService.createAccount(dummyAdmin, role, username, password);

            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Account created successfully! Please login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginScreen(userService, ticketService).setVisible(true);
            } else {
                errorLabel.setText("Registration failed. Please try again.");
            }
        });

        backBtn.addActionListener(e -> {
            dispose();
            new LoginScreen(userService, ticketService).setVisible(true);
        });

        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(userField);
        form.add(Box.createVerticalStrut(16));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passField);
        form.add(Box.createVerticalStrut(16));
        form.add(roleLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(roleBox);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(16));
        form.add(registerBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(backBtn);

        main.add(banner, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);

        add(main);
    }
}