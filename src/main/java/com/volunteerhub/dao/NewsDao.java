package com.volunteerhub.dao;

import com.volunteerhub.model.News;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NewsDao {

    private News map(ResultSet rs) throws SQLException {
        News n = new News();
        n.setId(rs.getInt("id"));
        n.setAuthorId(rs.getInt("author_id"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setImageUrl(rs.getString("image_url"));
        n.setViews(rs.getInt("views"));
        n.setLikesCount(rs.getInt("likes_count"));
        Timestamp c = rs.getTimestamp("created_at");
        n.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { n.setAuthorName(rs.getString("author_name")); } catch (SQLException ignored) {}
        try { n.setAuthorAvatar(rs.getString("author_avatar")); } catch (SQLException ignored) {}
        try { n.setLikedByCurrentUser(rs.getInt("liked_by_me") == 1); } catch (SQLException ignored) {}
        return n;
    }

    public List<News> findAll(Integer currentUserId) {
        String sql = """
            SELECT n.*, u.username AS author_name, u.avatar_url AS author_avatar,
                   CASE WHEN ? IS NULL THEN 0
                        ELSE (SELECT COUNT(*) FROM news_likes l
                               WHERE l.news_id = n.id AND l.user_id = ?) END AS liked_by_me
              FROM news n
              JOIN users u ON u.id = n.author_id
             ORDER BY n.created_at DESC
            """;
        List<News> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (currentUserId == null) { ps.setNull(1, Types.INTEGER); ps.setNull(2, Types.INTEGER); }
            else                       { ps.setInt(1, currentUserId);   ps.setInt(2, currentUserId); }
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<News> findById(int id, Integer currentUserId) {
        String sql = """
            SELECT n.*, u.username AS author_name, u.avatar_url AS author_avatar,
                   CASE WHEN ? IS NULL THEN 0
                        ELSE (SELECT COUNT(*) FROM news_likes l
                               WHERE l.news_id = n.id AND l.user_id = ?) END AS liked_by_me
              FROM news n JOIN users u ON u.id = n.author_id
             WHERE n.id = ?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (currentUserId == null) { ps.setNull(1, Types.INTEGER); ps.setNull(2, Types.INTEGER); }
            else                       { ps.setInt(1, currentUserId);   ps.setInt(2, currentUserId); }
            ps.setInt(3, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int create(News n) {
        String sql = """
            INSERT INTO news(author_id, title, content, image_url)
            VALUES (?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, n.getAuthorId());
            ps.setString(2, n.getTitle());
            ps.setString(3, n.getContent());
            ps.setString(4, n.getImageUrl());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM news WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void update(News n) {
        String sql = "UPDATE news SET title = ?, content = ?, image_url = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getTitle());
            ps.setString(2, n.getContent());
            ps.setString(3, n.getImageUrl());
            ps.setInt(4, n.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void incrementViews(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE news SET views = views + 1 WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int[] toggleLike(int newsId, int userId) {
        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            boolean liked;
            try (PreparedStatement chk = c.prepareStatement(
                    "SELECT 1 FROM news_likes WHERE news_id=? AND user_id=?")) {
                chk.setInt(1, newsId);
                chk.setInt(2, userId);
                try (ResultSet rs = chk.executeQuery()) { liked = rs.next(); }
            }
            if (liked) {
                try (PreparedStatement del = c.prepareStatement(
                        "DELETE FROM news_likes WHERE news_id=? AND user_id=?")) {
                    del.setInt(1, newsId); del.setInt(2, userId); del.executeUpdate();
                }
                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE news SET likes_count = GREATEST(likes_count-1, 0) WHERE id=?")) {
                    upd.setInt(1, newsId); upd.executeUpdate();
                }
            } else {
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO news_likes(news_id, user_id) VALUES (?,?)")) {
                    ins.setInt(1, newsId); ins.setInt(2, userId); ins.executeUpdate();
                }
                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE news SET likes_count = likes_count + 1 WHERE id=?")) {
                    upd.setInt(1, newsId); upd.executeUpdate();
                }
            }
            int total;
            try (PreparedStatement q = c.prepareStatement("SELECT likes_count FROM news WHERE id=?")) {
                q.setInt(1, newsId);
                try (ResultSet rs = q.executeQuery()) { rs.next(); total = rs.getInt(1); }
            }
            c.commit();
            return new int[]{ liked ? 0 : 1, total };
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
