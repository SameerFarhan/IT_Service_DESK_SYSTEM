/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import java.util.List;
import sds.dao.ArticleDAO;
import sds.model.Article;

/**
 *
 * @author sameerfarhan
 */
public class ArticleService {
    private final ArticleDAO dao;
    public ArticleService()               { this.dao = new ArticleDAO(); }
    public ArticleService(ArticleDAO dao) { this.dao = dao; }

    public List<Article> getAll()             { return dao.findAll(); }
    public List<Article> search(String kw)    { return dao.search(kw); }
    public List<String>  getCategories()      { return dao.getCategories(); }

    public String createArticle(String title, String content, String category) {
        if (title == null || title.isBlank())   return "Title is required.";
        if (content == null || content.isBlank()) return "Content is required.";
        if (category == null || category.isBlank()) return "Category is required.";
        int id = dao.create(title.trim(), content.trim(), category.trim());
        return id > 0 ? null : "Failed to save article.";
    }

    public boolean deleteArticle(int id) { return dao.delete(id); }

    public String updateArticle(int id, String title, String content, String category) {
        if (title == null || title.isBlank())   return "Title is required.";
        if (content == null || content.isBlank()) return "Content is required.";
        boolean ok = dao.update(id, title.trim(), content.trim(), category.trim());
        return ok ? null : "Failed to update article.";
    }
}
}
