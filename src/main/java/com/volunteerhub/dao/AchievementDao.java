package com.volunteerhub.dao;

import com.volunteerhub.model.Achievement;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AchievementDao {

    private Achievement map(ResultSet rs) throws SQLException {
        Achievement a = new Achievement();
        a.setId(rs.getInt("id"));
        a.setCode(rs.getString("code"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        a.setIcon(rs.getString("icon"));
        a.setXpReward(rs.getInt("xp_reward"));
        a.setThreshold(rs.getInt("threshold"));
        a.setMetric(rs.getString("metric"));
        try {
            Timestamp t = rs.getTimestamp("unlocked_at");
            if (t != null) { a.setUnlocked(true); a.setUnlockedAt(t.toLocalDateTime()); }
        } catch (SQLException ignored) {}
        return a;
    }

    public List<Achievement> findAll() {
        String sql = "SELECT * FROM achievements ORDER BY threshold";
        List<Achievement> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    /** Достижения пользователя с пометкой unlocked (или нет). */
    public List<Achievement> findForUser(int userId) {
        String sql = """
            SELECT a.*, ua.unlocked_at
              FROM achievements a
              LEFT JOIN user_achievements ua ON ua.achievement_id = a.id AND ua.user_id = ?
             ORDER BY a.threshold
            """;
        List<Achievement> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    /** Регистрация разблокировки. Возвращает true если новая. */
    public boolean unlock(Connection conn, int userId, int achId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO user_achievements(user_id, achievement_id) VALUES (?,?) ON CONFLICT DO NOTHING")) {
            ps.setInt(1, userId); ps.setInt(2, achId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countUnlocked(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM user_achievements WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
