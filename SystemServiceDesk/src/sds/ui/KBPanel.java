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
        tfSearch.setPreferredSize(new Dimension(200, 34));
        tfSearch.setMaximumSize(new Dimension(200, 34));
        JButton btnSearch = Theme.primaryBtn("Search");
        JButton btnAll    = Theme.ghostBtn("Show All");
        btnSearch.addActionListener(e -> doSearch());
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
        filterRow.setBorder(new EmptyBorder(0, 22, 8, 22));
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
        split.setDividerLocation(260);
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

        DefaultListModel<String> model = new DefaultListModel<>();
        articleList = new JList<>(model);
        articleList.setBackground(Theme.SURFACE);
        articleList.setForeground(Theme.TEXT);
        articleList.setFont(Theme.FONT_BODY);
        articleList.setFixedCellHeight(52);
        articleList.setSelectionBackground(Theme.SURFACE2);
        articleList.setSelectionForeground(Theme.ACCENT);

        articleList.setCellRenderer((list, val, idx, isSel, hasFocus) -> {
            JPanel cell = new JPanel(new BorderLayout(0, 0));
            cell.setBackground(isSel ? Theme.SURFACE2 : Theme.SURFACE);
            cell.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(8, 14, 8, 14)
            ));
            if (isSel) {
                JPanel bar = new JPanel();
                bar.setBackground(Theme.ACCENT);
                bar.setPreferredSize(new Dimension(3, 0));
                cell.add(bar, BorderLayout.WEST);
            }
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            JLabel t = new JLabel(val);
            t.setFont(isSel ? Theme.FONT_BOLD : Theme.FONT_BODY);
            t.setForeground(isSel ? Theme.ACCENT : Theme.TEXT);
            String cat = (currentArticles != null && idx < currentArticles.size())
                ? currentArticles.get(idx).getCategory() : "";
            JLabel c = Theme.muted(cat);
            txt.add(t); txt.add(c);
            cell.add(txt, BorderLayout.CENTER);
            return cell;
        });

        articleList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showArticle(articleList.getSelectedIndex());
        });

        JScrollPane scroll = new JScrollPane(articleList);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildContentPane() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);

        contentArea = new JTextArea();
        contentArea.setEditable(false);
        contentArea.setBackground(Theme.BG);
        contentArea.setForeground(Theme.TEXT);
        contentArea.setFont(Theme.FONT_BODY);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(new EmptyBorder(24, 28, 24, 28));
        contentArea.setText("Select an article from the left to read it here.\n\n" +
            "Use the search bar or category filters above.");

        JScrollPane scroll = new JScrollPane(contentArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        p.add(scroll, BorderLayout.CENTER);

        // Admin action bar at bottom of content pane
        if (isAdmin) {
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
            bar.setBackground(Theme.SURFACE);
            bar.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
            JButton btnEdit = Theme.ghostBtn("✏  Edit Article");
            JButton btnDel  = Theme.dangerBtn("🗑  Delete Article");
            btnEdit.addActionListener(e -> {
                int idx = articleList.getSelectedIndex();
                if (idx < 0 || currentArticles == null) { info("Select an article first."); return; }
                showEditDialog(currentArticles.get(idx));
            });
            btnDel.addActionListener(e -> {
                int idx = articleList.getSelectedIndex();
                if (idx < 0 || currentArticles == null) { info("Select an article first."); return; }
                Article a = currentArticles.get(idx);
                int r = JOptionPane.showConfirmDialog(this,
                    "Delete article \"" + a.getTitle() + "\"?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    articleService.deleteArticle(a.getId());
                    loadAll();
                }
            });
            bar.add(btnEdit); bar.add(btnDel);
            p.add(bar, BorderLayout.SOUTH);
        }
        return p;
    }

    // ── Edit / New article dialog ─────────────────────────────────────────────
    private void showEditDialog(Article existing) {
        boolean isNew = (existing == null);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isNew ? "New Knowledge Base Article" : "Edit Article", true);
        dlg.setSize(560, 500);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Theme.SURFACE);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(Theme.SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(24, 28, 16, 28));

        JLabel hdr = Theme.label(isNew ? "New Article" : "Edit Article", Theme.FONT_H2, Theme.TEXT);
        hdr.setAlignmentX(LEFT_ALIGNMENT);

        JTextField tfTitle = Theme.field();
        JTextField tfCat   = Theme.field();
        JTextArea  taBody  = Theme.textArea(10);
        JScrollPane bodyScroll = new JScrollPane(taBody);
        bodyScroll.setBorder(new LineBorder(Theme.BORDER, 1));
        bodyScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        bodyScroll.setAlignmentX(LEFT_ALIGNMENT);

        if (!isNew) {
            tfTitle.setText(existing.getTitle());
            tfCat.setText(existing.getCategory());
            taBody.setText(existing.getContent());
        }

        JLabel lblErr = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        lblErr.setAlignmentX(LEFT_ALIGNMENT);

        JButton save = isNew ? Theme.successBtn("Add Article") : Theme.primaryBtn("Save Changes");
        save.setAlignmentX(LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            String t = tfTitle.getText().trim();
            String c = tfCat.getText().trim();
            String b = taBody.getText().trim();
            String err = isNew
                ? articleService.createArticle(t, b, c.isEmpty() ? "General" : c)
                : articleService.updateArticle(existing.getId(), t, b, c.isEmpty() ? "General" : c);
            if (err != null) { lblErr.setText("⚠  " + err); return; }
            loadAll();
            dlg.dispose();
        });

        addF(form, "Title",    tfTitle);    form.add(Theme.vgap(12));
        addF(form, "Category", tfCat);      form.add(Theme.vgap(12));
        addF(form, "Content",  bodyScroll); form.add(Theme.vgap(10));
        form.add(lblErr); form.add(Theme.vgap(14));
        form.add(save);

        dlg.add(hdr, BorderLayout.NORTH);
        dlg.add(new JScrollPane(form), BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    // ── Data helpers ──────────────────────────────────────────────────────────
    private void loadAll() {
        currentArticles = articleService.getAll();
        populateList(currentArticles);
    }

    private void doSearch() {
        String kw = tfSearch.getText().trim();
        if (kw.isEmpty()) { loadAll(); return; }
        currentArticles = articleService.search(kw);
        populateList(currentArticles);
        if (currentArticles.isEmpty())
            contentArea.setText("No articles matched \"" + kw + "\". Try a different keyword.");
    }

    private void filterByCategory(String cat) {
        currentArticles = articleService.getAll().stream()
            .filter(a -> cat.equals(a.getCategory())).toList();
        populateList(currentArticles);
    }

    private void populateList(List<Article> articles) {
        DefaultListModel<String> model = new DefaultListModel<>();
        for (Article a : articles) model.addElement(a.getTitle());
        articleList.setModel(model);
        contentArea.setText("");
        if (!articles.isEmpty()) { articleList.setSelectedIndex(0); showArticle(0); }
    }

    private void showArticle(int idx) {
        if (currentArticles == null || idx < 0 || idx >= currentArticles.size()) return;
        Article a = currentArticles.get(idx);
        contentArea.setText("[ " + a.getCategory().toUpperCase() + " ]   " + a.getTitle() +
            "\n" + "─".repeat(52) + "\n\n" + a.getContent());
        contentArea.setCaretPosition(0);
    }

    private void addF(JPanel p, String label, JComponent comp) {
        JLabel l = Theme.label(label, Theme.FONT_BOLD, Theme.TEXT_MUTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        comp.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Theme.vgap(5)); p.add(comp);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
