/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import sds.model.Article;

/**
 *
 * @author sameerfarhan
 */
public class ArticleDAO {

    private final Connection conn;

    public ArticleDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }
    
    public ArticleDAO(DatabaseManager db) {
        this.conn = db.getConnection();
    }

    public List<Article> findAll() {
        List<Article> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT * FROM KNOWLEDGE_BASE ORDER BY category, title")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Article> search(String keyword) {
        String kw = "%" + keyword.toLowerCase() + "%";
        List<Article> list = new ArrayList<>();
        String sql = "SELECT * FROM KNOWLEDGE_BASE WHERE LOWER(title) LIKE ? OR LOWER(content) LIKE ? ORDER BY title";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<String> getCategories() {
        List<String> cats = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT DISTINCT category FROM KNOWLEDGE_BASE ORDER BY category")) {
            while (rs.next()) cats.add(rs.getString(1));
        } catch (SQLException e) { e.printStackTrace(); }
        return cats;
    }

    /** Admin: add a new article. Returns generated id or -1. */
    public int create(String title, String content, String category) {
        String sql = "INSERT INTO KNOWLEDGE_BASE(title, content, category) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title); ps.setString(2, content); ps.setString(3, category);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /** Admin: delete an article by id. */
    public boolean delete(int id) {
        try (PreparedStatement ps = conn.prepareStatement(
            "DELETE FROM KNOWLEDGE_BASE WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Admin: update an existing article. */
    public boolean update(int id, String title, String content, String category) {
        try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE KNOWLEDGE_BASE SET title=?, content=?, category=? WHERE id=?")) {
            ps.setString(1, title); ps.setString(2, content);
            ps.setString(3, category); ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Article map(ResultSet rs) throws SQLException {
        return new Article(rs.getInt("id"), rs.getString("title"),
            rs.getString("content"), rs.getString("category"));
    }
}
