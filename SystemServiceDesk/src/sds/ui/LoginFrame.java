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
import java.awt.event.*;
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
        

    private JPanel buildCard() {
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


