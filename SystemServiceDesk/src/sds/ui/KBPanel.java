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
        
                JPanel hl = new JPanel();
        hl.setOpaque(false);
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        JLabel lbl = Theme.label("Knowledge Base", Theme.FONT_TITLE, Theme.TEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = Theme.muted("Browse or search self-service articles");
        sub.setAlignmentX(LEFT_ALIGNMENT);
        hl.add(lbl); hl.add(Theme.vgap(2)); hl.add(sub);
        header.add(hl, BorderLayout.WEST);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setOpaque(false);
        tfSearch = Theme.field();
        tfSearch.setMaximumSize(new Dimension(200, 34));
        JButton btnSearch = Theme.primaryBtn("Search");
        JButton btnAll    = Theme.ghostBtn("Show All");
        tfSearch.addActionListener(e -> doSearch());
        btnAll.addActionListener(e -> { tfSearch.setText(""); loadAll(); });
        searchRow.add(tfSearch); searchRow.add(btnSearch); searchRow.add(btnAll);

        if (isAdmin) {
            JButton btnAdd = Theme.successBtn("+ New Article");
            btnAdd.addActionListener(e -> showEditDialog(null));
            searchRow.add(btnAdd);
        }
        header.add(searchRow, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Category pills ──
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setBackground(Theme.BG);
        filterRow.add(Theme.muted("Filter: "));
        for (String cat : articleService.getCategories()) {
            JButton pill = Theme.ghostBtn(cat);
            pill.setFont(Theme.FONT_SMALL);
            pill.addActionListener(e -> filterByCategory(cat));
            filterRow.add(pill);
        }
        add(filterRow, BorderLayout.AFTER_LAST_LINE);

        // ── Split: list | content ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildListPane(), buildContentPane());
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(Theme.BORDER);
        add(split, BorderLayout.CENTER);

        loadAll();
    }

    private JPanel buildListPane() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.SURFACE);
        p.setBorder(new MatteBorder(1, 0, 0, 1, Theme.BORDER));

}
