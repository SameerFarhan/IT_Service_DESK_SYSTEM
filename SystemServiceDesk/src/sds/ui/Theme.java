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
}
