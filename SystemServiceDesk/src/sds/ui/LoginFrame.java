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
        

   
    private JPanel buildCard() {
    JPanel card = new JPanel(new GridBagLayout());
    card.setBackground(Theme.SURFACE);
    card.setBorder(new CompoundBorder(
        new LineBorder(Theme.BORDER, 1, true),
        new EmptyBorder(40, 48, 40, 48)
    ));
    card.setPreferredSize(new Dimension(380, 460));

    GridBagConstraints c = new GridBagConstraints();
    c.fill = GridBagConstraints.HORIZONTAL;
    c.weightx = 1.0;
    c.gridx = 0;
    c.gridy = 0;

    JLabel icon = new JLabel("\uD83D\uDDB5", SwingConstants.CENTER);
    String emojiFont = System.getProperty("os.name").toLowerCase().contains("mac")
        ? "Apple Color Emoji" : "Segoe UI Emoji";
    icon.setFont(new Font(emojiFont, Font.PLAIN, 42));
    card.add(icon, c);

    c.gridy++;
    JLabel title = Theme.label("IT Service Desk", Theme.FONT_TITLE, Theme.TEXT);
    title.setHorizontalAlignment(SwingConstants.CENTER);
    card.add(title, c);

    c.gridy++;
    JLabel sub = Theme.muted("Secure Employee Portal");
    sub.setHorizontalAlignment(SwingConstants.CENTER);
    card.add(sub, c);

    c.gridy++;
    card.add(new JSeparator(), c);

    c.gridy++;
    card.add(Theme.label("Username", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

    c.gridy++;
    tfUser = Theme.field();
    card.add(tfUser, c);

    c.gridy++;
    card.add(Theme.label("Password", Theme.FONT_BOLD, Theme.TEXT_MUTE), c);

    c.gridy++;
    tfPass = Theme.passwordField();
    card.add(tfPass, c);

    c.gridy++;
    lblStatus = new JLabel(" ");
    lblStatus.setFont(Theme.FONT_SMALL);
    lblStatus.setForeground(Theme.DANGER);
    card.add(lblStatus, c);

    c.gridy++;
    JButton btnLogin = Theme.button("Sign In  →", Theme.ACCENT_DIM);
    btnLogin.addActionListener(e -> doLogin());
    card.add(btnLogin, c);

    c.gridy++;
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
