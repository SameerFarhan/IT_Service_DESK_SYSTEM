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
    }

