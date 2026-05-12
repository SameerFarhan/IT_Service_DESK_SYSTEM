package sds.main;

import sds.gui.LoginScreen;
import sds.service.TicketService;
import sds.service.UserService;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserService userService     = new UserService();
            TicketService ticketService = new TicketService();
            new LoginScreen(userService, ticketService).setVisible(true);
        });
    }
}