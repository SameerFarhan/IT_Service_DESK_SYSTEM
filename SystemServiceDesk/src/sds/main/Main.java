package sds.main;

import sds.dao.DatabaseManager;
import sds.ui.LoginFrame;
import sds.ui.Theme;
import javax.swing.*;

/**
 *
 * @author namishraniga | making main.java compatible with the changes in UI package 
 */

public class Main {
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        Theme.globalDefaults();

        SwingUtilities.invokeLater(() -> {

            try {
                DatabaseManager.getInstance();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Database failed to start:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);

            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                DatabaseManager.getInstance().shutdown()));
        });

public class Main {
    public static void main(String[] args) {
        //updating soon
    }
}