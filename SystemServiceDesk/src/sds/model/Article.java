package sds.model;

public class Article {
    private String title;
    private String content;

    public Article(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }

    public void display() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-52s║%n", title);
        System.out.println("╠══════════════════════════════════════════════════════╣");
        // Print each line of content padded inside the box
        for (String line : content.split("\n")) {
            System.out.printf("║  %-52s║%n", line);
        }
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}