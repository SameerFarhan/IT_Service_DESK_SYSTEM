/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.ui;

import sds.model.*;
import sds.service.ArticleService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 *
 * @author namishraniga
 */
public class KBPanel extends JPanel {
    
    private final ArticleService articleService;
    private final boolean        isAdmin;

    private JList<String> articleList;
    private JTextArea     contentArea;
    private JTextField    tfSearch;
    private List<Article> currentArticles;

    public KBPanel(ArticleService as, boolean isAdmin) {
        this.articleService = as;
        this.isAdmin        = isAdmin;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Theme.BG);
        header.setBorder(new EmptyBorder(22, 24, 10, 24));
}
