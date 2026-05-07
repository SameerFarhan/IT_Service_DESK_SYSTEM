package sds.model;

import java.util.ArrayList;

public class KnowledgeBase {
    private ArrayList<Article> articles = new ArrayList<>();

    public KnowledgeBase() {
        articles.add(new Article("WiFi Setup",
            "Connect to the 'SDS-Guest' network and authenticate using your employee ID as the password.\n" +
            "  For office-specific SSIDs, contact IT support with your floor and room number."));

        articles.add(new Article("Password Reset",
            "Visit the main portal and click 'Forgot Password' on the login screen.\n" +
            "  You will receive a reset link to your registered work email within 5 minutes.\n" +
            "  If you do not receive it, check your spam folder or raise an Incident ticket."));

        articles.add(new Article("VPN Access",
            "VPN access requires Multi-Factor Authentication (MFA) via the company mobile app.\n" +
            "  Step 1: Install the MFA app from the company portal.\n" +
            "  Step 2: Enrol your device under Settings > Security > MFA.\n" +
            "  Step 3: Launch the VPN client and approve the push notification."));
    }

    public void displayTopics() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║              KNOWLEDGE BASE  —  ARTICLES             ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        for (int i = 0; i < articles.size(); i++) {
            System.out.printf("║  %d.  %-48s║%n", (i + 1), articles.get(i).getTitle());
        }
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    public void readArticle(int index) {
        if (index < 0 || index >= articles.size()) {
            System.out.println("\n  ✘  Invalid article selection.");
            return;
        }
        articles.get(index).display();
    }

    public ArrayList<Article> search(String keyword) {
        ArrayList<Article> results = new ArrayList<>();
        for (Article a : articles) {
            if (a.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(a);
            }
        }
        return results;
    }
}