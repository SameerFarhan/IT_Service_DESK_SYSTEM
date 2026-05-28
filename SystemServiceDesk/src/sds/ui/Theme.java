package sds.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class Theme {

    private Theme() {}

    // ── Palette ─────────────────────────────
    public static final Color BG = new Color(13, 17, 23);
    public static final Color SURFACE = new Color(22, 27, 34);
    public static final Color SURFACE2 = new Color(30, 37, 46);
    public static final Color BORDER = new Color(48, 54, 61);
    public static final Color ACCENT = new Color(88, 166, 255);
    public static final Color ACCENT_DIM = new Color(31, 96, 180);
    public static final Color TEXT = new Color(230, 237, 243);
    public static final Color TEXT_MUTE = new Color(125, 133, 144);
    public static final Color SUCCESS = new Color(63, 185, 80);
    public static final Color DANGER = new Color(248, 81, 73);
    public static final Color WARNING = new Color(210, 153, 34);

    // ── Fonts ───────────────────────────────
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_H2 = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    // ── Labels ──────────────────────────────
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel muted(String text) {
        return label(text, FONT_SMALL, TEXT_MUTE);
    }

    // ── Inputs ───────────────────────────────
    public static JTextField field() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleInput(f);
        return f;
    }

    private static void styleInput(JTextField f) {
        f.setFont(FONT_BODY);
        f.setBackground(BG);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    // ── Buttons ─────────────────────────────
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton primaryBtn(String text) {
        return button(text, ACCENT_DIM);
    }

    public static JButton successBtn(String text) {
        return button(text, new Color(35, 134, 54));
    }

    public static JButton dangerBtn(String text) {
        return button(text, new Color(185, 40, 40));
    }

    public static JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(SURFACE2);
        b.setForeground(TEXT_MUTE);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return b;
    }

    // ── Layout helpers ───────────────────────
    public static Component vgap(int h) {
        return Box.createVerticalStrut(h);
    }

    public static Component hgap(int w) {
        return Box.createHorizontalStrut(w);
    }

    public static JSeparator separator() {
        return new JSeparator();
    }

    // ── Inputs helpers ───────────────────────
    public static <T> JComboBox<T> combo(T[] items) {
        return new JComboBox<>(items);
    }

    public static JTextArea textArea(int rows) {
        JTextArea ta = new JTextArea(rows, 0);
        ta.setFont(FONT_BODY);
        ta.setBackground(BG);
        ta.setForeground(TEXT);
        ta.setLineWrap(true);
        return ta;
    }

    // ── System ───────────────────────────────
    public static void globalDefaults() {
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("Button.background", ACCENT_DIM);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Label.foreground", TEXT);
    }

    // ── Table ────────────────────────────────
    public static void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setRowHeight(38);
        t.setGridColor(BORDER);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);

        JTableHeader h = t.getTableHeader();
        h.setBackground(SURFACE2);
        h.setForeground(TEXT_MUTE);
        h.setFont(FONT_BOLD);
    }

    // ── UI helpers ───────────────────────────
    public static JScrollPane scrollPane(Component c) {
        return new JScrollPane(c);
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));
        return p;
    }

    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        p.add(label(title, FONT_TITLE, TEXT));
        p.add(vgap(3));
        p.add(label(subtitle, FONT_SMALL, TEXT_MUTE));

        return p;
    }

    public static Color statusColor(String status) {
        return switch (status) {
            case "OPEN" -> DANGER;
            case "IN_PROGRESS" -> WARNING;
            case "RESOLVED" -> SUCCESS;
            case "CLOSED" -> TEXT_MUTE;
            default -> TEXT;
        };
    }
}