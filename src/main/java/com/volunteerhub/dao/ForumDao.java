package com.volunteerhub.dao;

import com.volunteerhub.model.ForumReply;
import com.volunteerhub.model.ForumTopic;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ForumDao {

    private ForumTopic mapTopic(ResultSet rs) throws SQLException {
        ForumTopic t = new ForumTopic();
        t.setId(rs.getInt("id"));
        t.setAuthorId(rs.getInt("author_id"));
        t.setTitle(rs.getString("title"));
        t.setContent(rs.getString("content"));
        t.setCategory(rs.getString("category"));
        t.setViews(rs.getInt("views"));
        t.setPinned(rs.getBoolean("is_pinned"));
        t.setClosed(rs.getBoolean("is_closed"));
        Timestamp c = rs.getTimestamp("created_at");
        t.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { t.setAuthorName(rs.getString("author_name")); } catch (SQLException ignored) {}
        try { t.setAuthorAvatar(rs.getString("author_avatar")); } catch (SQLException ignored) {}
        try { t.setRepliesCount(rs.getInt("replies_count")); } catch (SQLException ignored) {}
        return t;
    }

    private ForumReply mapReply(ResultSet rs) throws SQLException {
        ForumReply r = new ForumReply();
        r.setId(rs.getInt("id"));
        r.setTopicId(rs.getInt("topic_id"));
        r.setAuthorId(rs.getInt("author_id"));
        r.setContent(rs.getString("content"));
        Timestamp c = rs.getTimestamp("created_at");
        r.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { r.setAuthorName(rs.getString("author_name")); } catch (SQLException ignored) {}
        try { r.setAuthorAvatar(rs.getString("author_avatar")); } catch (SQLException ignored) {}
        return r;
    }

    public List<ForumTopic> findTopics() {
        String sql = """
            SELECT t.*, u.username AS author_name, u.avatar_url AS author_avatar,
                   (SELECT COUNT(*) FROM forum_replies r WHERE r.topic_id = t.id) AS replies_count
              FROM forum_topics t
              JOIN users u ON u.id = t.author_id
             ORDER BY t.is_pinned DESC, t.created_at DESC
            """;
        List<ForumTopic> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapTopic(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<ForumTopic> findTopic(int id) {
        String sql = """
            SELECT t.*, u.username AS author_name, u.avatar_url AS author_avatar,
                   (SELECT COUNT(*) FROM forum_replies r WHERE r.topic_id = t.id) AS replies_count
              FROM forum_topics t
              JOIN users u ON u.id = t.author_id
             WHERE t.id = ?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapTopic(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<ForumReply> findReplies(int topicId) {
        String sql = """
            SELECT r.*, u.username AS author_name, u.avatar_url AS author_avatar
              FROM forum_replies r JOIN users u ON u.id = r.author_id
             WHERE r.topic_id = ? ORDER BY r.created_at ASC
            """;
        List<ForumReply> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapReply(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int createTopic(ForumTopic t) {
        String sql = """
            INSERT INTO forum_topics(author_id, title, content, category) VALUES (?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.getAuthorId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getContent());
            ps.setString(4, t.getCategory());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int createReply(ForumReply r) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_replies(topic_id, author_id, content) VALUES (?,?,?) RETURNING id")) {
            ps.setInt(1, r.getTopicId());
            ps.setInt(2, r.getAuthorId());
            ps.setString(3, r.getContent());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void incrementViews(int topicId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE forum_topics SET views = views + 1 WHERE id = ?")) {
            ps.setInt(1, topicId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void deleteTopic(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM forum_topics WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateTopic(ForumTopic t) {
        String sql = """
            UPDATE forum_topics SET title=?, content=?, category=?, is_pinned=?, is_closed=?
            WHERE id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getTitle());
            ps.setString(2, t.getContent());
            ps.setString(3, t.getCategory());
            ps.setBoolean(4, t.isPinned());
            ps.setBoolean(5, t.isClosed());
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void togglePin(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE forum_topics SET is_pinned = NOT is_pinned WHERE id = ?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void toggleClose(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE forum_topics SET is_closed = NOT is_closed WHERE id = ?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countTopicsByUser(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_topics WHERE author_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
