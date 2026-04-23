package com.volunteerhub.dao;

import com.volunteerhub.model.Review;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao {

    private Review map(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setRating(rs.getInt("rating"));
        r.setContent(rs.getString("content"));
        r.setApproved(rs.getBoolean("is_approved"));
        Timestamp c = rs.getTimestamp("created_at");
        r.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { r.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
        try { r.setUserAvatar(rs.getString("user_avatar")); } catch (SQLException ignored) {}
        return r;
    }

    public List<Review> findAllApproved() {
        String sql = """
            SELECT r.*, u.username AS user_name, u.avatar_url AS user_avatar
              FROM reviews r JOIN users u ON u.id = r.user_id
             WHERE r.is_approved = TRUE
             ORDER BY r.created_at DESC
            """;
        List<Review> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Review> findAll() {
        String sql = """
            SELECT r.*, u.username AS user_name, u.avatar_url AS user_avatar
              FROM reviews r JOIN users u ON u.id = r.user_id
             ORDER BY r.is_approved ASC, r.created_at DESC
            """;
        List<Review> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int create(Review r) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO reviews(user_id, rating, content) VALUES (?,?,?) RETURNING id")) {
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getRating());
            ps.setString(3, r.getContent());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void setApproved(int id, boolean approved) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE reviews SET is_approved=? WHERE id=?")) {
            ps.setBoolean(1, approved); ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reviews WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countByUser(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM reviews WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public double averageRating() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE is_approved = TRUE");
             ResultSet rs = ps.executeQuery()) {
            rs.next(); return rs.getDouble(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
