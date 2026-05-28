/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 *
 * @author namishraniga
 */

/**
 * Design system for the IT Service Desk UI.
 *
 * Contains all colour constants, font constants, and factory methods
 * used by every panel and frame in the application. Changing a value
 * here instantly updates the entire UI.
 */
public class Theme {
    
    private Theme() {}

    // ── Palette ──────────────────────────────────────────────────────────────
    public static final Color BG           = new Color(13,  17,  23);
    public static final Color SURFACE      = new Color(22,  27,  34);
    public static final Color SURFACE2     = new Color(30,  37,  46);
    public static final Color BORDER       = new Color(48,  54,  61);
    public static final Color ACCENT       = new Color(88, 166, 255);
    public static final Color ACCENT_DIM   = new Color(31,  96, 180);
    public static final Color TEXT         = new Color(230, 237, 243);
    public static final Color TEXT_MUTE    = new Color(125, 133, 144);
    public static final Color SUCCESS      = new Color( 63, 185,  80);
    public static final Color DANGER       = new Color(248,  81,  73);
    public static final Color WARNING      = new Color(210, 153,  34);

     // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_H2    = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_MONO  = new Font("Consolas",  Font.PLAIN, 12);
    
    // ── Labels ────────────────────────────────────────────────────────────────
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font); l.setForeground(color);
        return l;
    }
    public static JLabel label(String text) { return label(text, FONT_BODY, TEXT); }
    public static JLabel muted(String text) { return label(text, FONT_SMALL, TEXT_MUTE); }
    
        // ── Inputs ────────────────────────────────────────────────────────────────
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
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        // Focus highlight
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(ACCENT_DIM, 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            }
        });
    }

    public static JTextArea textArea(int rows) {
        JTextArea ta = new JTextArea(rows, 0);
        ta.setFont(FONT_BODY);
        ta.setBackground(BG);
        ta.setForeground(TEXT);
        ta.setCaretColor(ACCENT);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        return ta;
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setFont(FONT_BODY);
        c.setBackground(SURFACE2);
        c.setForeground(TEXT);
        c.setMaximumRowCount(10);
        c.setBorder(new LineBorder(BORDER, 1));

        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(new EmptyBorder(6, 12, 6, 12));
                if (isSelected) {
                    lbl.setBackground(ACCENT_DIM);
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(index == -1 ? SURFACE2 : new Color(22, 27, 34));
                    lbl.setForeground(TEXT);
                }
                return lbl;
            }
        });

        // Popup list colours
        Object child = c.getAccessibleContext().getAccessibleChild(0);
        if (child instanceof javax.accessibility.Accessible) {
            try {
                java.lang.reflect.Field f = c.getClass().getDeclaredField("popup");
            } catch (Exception ignored) {}
        }
        return c;
    }

    // ── Buttons ───────────────────────────────────────────────────────────────
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.addMouseListener(new MouseAdapter() {
            final Color orig = bg;
            public void mouseEntered(MouseEvent e) { b.setBackground(orig.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(orig); }
        });
        return b;
    }

    public static JButton primaryBtn(String text) { return button(text, ACCENT_DIM); }
    public static JButton successBtn(String text) { return button(text, new Color(35, 134, 54)); }
    public static JButton dangerBtn(String text)  { return button(text, new Color(185, 40, 40)); }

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
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(BORDER); b.setForeground(TEXT); }
            public void mouseExited(MouseEvent e)  { b.setBackground(SURFACE2); b.setForeground(TEXT_MUTE); }
        });
        return b;
    }
    
    // ── Table ─────────────────────────────────────────────────────────────────
public static void styleTable(JTable t) {
    t.setFont(FONT_BODY);
    t.setBackground(SURFACE);
    t.setForeground(TEXT);
    t.setSelectionBackground(SURFACE2);
    t.setSelectionForeground(ACCENT);
    t.setRowHeight(38);
    t.setShowHorizontalLines(true);
    t.setShowVerticalLines(false);
    t.setGridColor(BORDER);
    t.setFillsViewportHeight(true);
    t.setIntercellSpacing(new Dimension(0, 0));
    t.setAutoCreateRowSorter(true);

    JTableHeader h = t.getTableHeader();
    h.setBackground(SURFACE2);
    h.setForeground(TEXT_MUTE);
    h.setFont(FONT_BOLD);
    h.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
    h.setReorderingAllowed(false);

    t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val,
                boolean sel, boolean focus, int row, int col) {
    public static void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setSelectionBackground(SURFACE);
        t.setSelectionForeground(ACCENT);
        t.setRowHeight(38);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setFillsViewportHeight(null);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setAutoCreateRowSorter(true);
                
        JTableHeader h = t.getTableHeader();
        h.setBackground(SURFACE2);
        h.setForeground(TEXT_MUTE);
        h.setFont(FONT_BOLD);
        h.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        h.setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
            boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
            String s = val == null ? "" : val.toString();
            setBackground(sel ? SURFACE2 : (row % 2 == 0 ? SURFACE : new Color(25, 31, 40)));
            setForeground(sel ? ACCENT : colorForCell(s));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(FONT_BODY);
            return this;
        }

        private Color colorForCell(String s) {
            return switch (s) {
                case "HIGH"        -> DANGER;
                case "MEDIUM"      -> WARNING;
                case "LOW"         -> SUCCESS;
                case "OPEN"        -> DANGER;
                case "IN PROGRESS" -> WARNING;
                case "RESOLVED"    -> SUCCESS;
                case "CLOSED"      -> TEXT_MUTE;
                default            -> TEXT;
            };
        }
    });
}
            setForeground(sel ? ACCENT : colorForCell(String.valueOf(val)));
           setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(FONT_BODY);
            return this;
            }
            private Color colorForCell(String s) {
              return switch (s) {
                    case "HIGH"        -> DANGER;
                    case "MEDIUM"      -> WARNING;
                    case "LOW"         -> SUCCESS;
                    case "OPEN"        -> DANGER;
                    case "IN PROGRESS" -> WARNING;
                    case "RESOLVED"    -> SUCCESS;
                    case "CLOSED"      -> TEXT_MUTE;
                    default            -> TEXT;
                };
            }
        });
    }

    // ── Layout helpers ────────────────────────────────────────────────────────
    public static JScrollPane scrollPane(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(SURFACE);
        sp.getViewport().setBackground(SURFACE);
        sp.setBorder(new LineBorder(BORDER, 1));
        return sp;
    }
    
    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel t = label(title, FONT_TITLE, TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = label(subtitle, FONT_SMALL, TEXT_MUTE);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t); p.add(vgap(3)); p.add(s);
        return p;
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

    public static JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public static Color statusColor(String status) {
        if (status == null) return TEXT_MUTE;
        return switch (status) {
            case "OPEN"        -> DANGER;
            case "IN_PROGRESS" -> WARNING;
            case "RESOLVED"    -> SUCCESS;
            case "CLOSED"      -> TEXT_MUTE;
            default            -> TEXT;
        };
    }
    
 
    
    
    
    public static Component vgap(int h) { return Box.createVerticalStrut(h); }
    public static Component hgap(int w) { return Box.createHorizontalStrut(w); }

    // ── Global UIManager defaults ─────────────────────────────────────────────
    public static void globalDefaults() {
        UIManager.put("OptionPane.background",         SURFACE);
        UIManager.put("Panel.background",              SURFACE);
        UIManager.put("OptionPane.messageForeground",  TEXT);
        UIManager.put("Button.background",             ACCENT_DIM);
        UIManager.put("Button.foreground",             Color.WHITE);
        UIManager.put("ComboBox.background",           SURFACE2);
        UIManager.put("ComboBox.foreground",           TEXT);
        UIManager.put("ComboBox.selectionBackground",  ACCENT_DIM);
        UIManager.put("ComboBox.selectionForeground",  Color.WHITE);
        UIManager.put("ComboBox.buttonBackground",     SURFACE2);
        UIManager.put("List.background",               BG);
        UIManager.put("List.foreground",               TEXT);
        UIManager.put("List.selectionBackground",      ACCENT_DIM);
        UIManager.put("List.selectionForeground",      Color.WHITE);
        UIManager.put("ScrollBar.background",          SURFACE);
        UIManager.put("ScrollBar.thumb",               BORDER);
        UIManager.put("ScrollBar.track",               SURFACE);
        UIManager.put("TextField.background",          BG);
        UIManager.put("TextField.foreground",          TEXT);
        UIManager.put("TextArea.background",           BG);
        UIManager.put("TextArea.foreground",           TEXT);
        UIManager.put("PasswordField.background",      BG);
        UIManager.put("PasswordField.foreground",      TEXT);
        UIManager.put("ScrollPane.background",         SURFACE);
        UIManager.put("Viewport.background",           SURFACE);
        UIManager.put("SplitPane.background",          BG);
        UIManager.put("SplitPane.dividerSize",         1);
        UIManager.put("Label.foreground",              TEXT);
        UIManager.put("CheckBox.background",           SURFACE);
        UIManager.put("CheckBox.foreground",           TEXT);
        UIManager.put("PopupMenu.background",          BG);
        UIManager.put("PopupMenu.foreground",          TEXT);
        UIManager.put("MenuItem.background",           BG);
        UIManager.put("MenuItem.foreground",           TEXT);
        UIManager.put("MenuItem.selectionBackground",  ACCENT_DIM);
        UIManager.put("MenuItem.selectionForeground",  Color.WHITE);
    }
}     
}

    


