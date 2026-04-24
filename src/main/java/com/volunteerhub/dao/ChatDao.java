package com.volunteerhub.dao;

import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.ArrayList;

public class ChatDao {

    public static class ChatRecord {
        public final int id;
        public final int userId;
        public final String username;
        public final String avatar;
        public final String content;
        public final LocalDateTime createdAt;

        public ChatRecord(int id, int userId, String username, String avatar, String content, LocalDateTime createdAt) {
            this.id = id; this.userId = userId; this.username = username;
            this.avatar = avatar; this.content = content; this.createdAt = createdAt;
        }

        public int getId()                 { return id; }
        public int getUserId()             { return userId; }
        public String getUsername()        { return username; }
        public String getAvatar()          { return avatar; }
        public String getContent()         { return content; }
        public LocalDateTime getCreatedAt(){ return createdAt; }

        public String getTimeLabel() {
            if (createdAt == null) return "";
            return String.format("%02d:%02d", createdAt.getHour(), createdAt.getMinute());
        }
    }

    public int save(int userId, String content) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO chat_messages(user_id, content) VALUES (?,?) RETURNING id")) {
            ps.setInt(1, userId); ps.setString(2, content);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<ChatRecord> loadRecent(int limit) {
        String sql = """
            SELECT m.id, m.user_id, m.content, m.created_at, u.username, u.avatar_url
              FROM chat_messages m JOIN users u ON u.id = m.user_id
             ORDER BY m.created_at DESC
             LIMIT ?
            """;
        Deque<ChatRecord> stack = new ArrayDeque<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stack.push(new ChatRecord(
                            rs.getInt(1), rs.getInt(2), rs.getString(5),
                            rs.getString(6), rs.getString(3),
                            rs.getTimestamp(4).toLocalDateTime()));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return new ArrayList<>(stack);
    }
}
