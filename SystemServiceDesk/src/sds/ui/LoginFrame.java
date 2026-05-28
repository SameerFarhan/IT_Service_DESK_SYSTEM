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
        setTitle("IT Service Desk — Login"); // Title of window for login
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 530);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        add(buildCard());
    }
        

    public JPanel buildCard() {
    }
    private JPanel buildCard() {
        // GridBagLayout guarantees every row is exactly the same width —
        // the root cause of the previous misalignment was BoxLayout's
        // inconsistent handling of mixed CENTER/LEFT alignment components.
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(40, 48, 40, 48)
        ));
        card.setPreferredSize(new Dimension(380, 460));

        GridBagConstraints c = new GridBagConstraints();
        c.fill    = GridBagConstraints.HORIZONTAL;  // every row stretches full width
        c.weightx = 1.0;
        c.gridx   = 0;
        c.gridy   = 0;

        // ── Logo ──────────────────────────────────────────────────────────────
        c.insets = new Insets(0, 0, 0, 0);
        JLabel icon = new JLabel("\uD83D\uDDB5", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        card.add(icon, c);

        // ── Title ─────────────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(8, 0, 0, 0);
        JLabel title = Theme.label("IT Service Desk", Theme.FONT_TITLE, Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, c);


        // ── Subtitle ──────────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(4, 0, 0, 0);
        JLabel sub = Theme.muted("Secure Employee Portal");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(sub, c);

        // ── Divider ───────────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(22, 0, 0, 0);
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        card.add(sep, c);

        // ── Username label — left-aligned naturally by HORIZONTAL fill ────────
        c.gridy++; c.insets = new Insets(20, 0, 0, 0);
        card.add(Theme.label("Username", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

        // ── Username field ────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(5, 0, 0, 0);
        tfUser = Theme.field();
        card.add(tfUser, c);

        // ── Password label ────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(16, 0, 0, 0);
        card.add(Theme.label("Password", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

        // ── Password field ────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(5, 0, 0, 0);
        tfPass = Theme.passwordField();
        card.add(tfPass, c);

        // ── Error / status line ───────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(6, 0, 0, 0);
        lblStatus = new JLabel(" ");
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.DANGER);
        card.add(lblStatus, c);

        // ── Sign-in button ────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(14, 0, 0, 0);
        JButton btnLogin = Theme.button("Sign In  \u2192", Theme.ACCENT_DIM);
        btnLogin.setFont(Theme.FONT_BOLD);
        btnLogin.setPreferredSize(new Dimension(0, 44));
        btnLogin.addActionListener(e -> doLogin());
        tfPass.addActionListener(e -> doLogin());
        tfUser.addActionListener(e -> tfPass.requestFocus());
        card.add(btnLogin, c);

        // ── Hint ──────────────────────────────────────────────────────────────
        c.gridy++; c.insets = new Insets(16, 0, 0, 0);
        JLabel hint = Theme.muted("Default: admin / admin  \u00B7  agent1 / agent1  \u00B7  emp1 / emp1");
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
