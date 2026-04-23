package com.volunteerhub.util;

import com.volunteerhub.dao.*;
import com.volunteerhub.model.Achievement;
import com.volunteerhub.model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Пересчёт достижений и уровня после любого «полезного» действия
 * (пожертвование, вступление в событие, создание темы, отзыв).
 */
public class GamificationService {

    private final AchievementDao achDao = new AchievementDao();

    /** Формула: уровень = floor(xp / 500) + 1. */
    public int computeLevel(int xp) {
        return Math.max(1, xp / 500 + 1);
    }

    /** Пересчёт уровня и разблокировка достижений. Возвращает список новых достижений. */
    public List<Achievement> recalculate(Connection conn, User user) throws SQLException {
        List<Achievement> unlocked = new ArrayList<>();

        // 1. Пересчёт уровня
        int lvl = computeLevel(user.getXp());
        if (lvl != user.getLevel()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET level = ? WHERE id = ?")) {
                ps.setInt(1, lvl); ps.setInt(2, user.getId());
                ps.executeUpdate();
            }
            user.setLevel(lvl);
        }

        // 2. Сбор метрик пользователя
        int donationsCount = countScalar(conn, "SELECT COUNT(*) FROM donations WHERE user_id=?", user.getId());
        BigDecimal totalDonated = user.getTotalDonated() == null ? BigDecimal.ZERO : user.getTotalDonated();
        int eventsJoined  = countScalar(conn, "SELECT COUNT(*) FROM event_participants WHERE user_id=?", user.getId());
        int forumTopics   = countScalar(conn, "SELECT COUNT(*) FROM forum_topics WHERE author_id=?", user.getId());
        int reviewsCount  = countScalar(conn, "SELECT COUNT(*) FROM reviews WHERE user_id=?", user.getId());
        int levelVal      = user.getLevel();

        // 3. Получение всех достижений и разблокировка новых
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM achievements");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String metric = rs.getString("metric");
                int threshold = rs.getInt("threshold");
                int xpReward  = rs.getInt("xp_reward");

                int value = switch (metric) {
                    case "donations_count" -> donationsCount;
                    case "total_donated"   -> totalDonated.intValue();
                    case "events_joined"   -> eventsJoined;
                    case "forum_topics"    -> forumTopics;
                    case "reviews_count"   -> reviewsCount;
                    case "level"           -> levelVal;
                    default -> 0;
                };

                if (value >= threshold) {
                    boolean isNew = achDao.unlock(conn, user.getId(), id);
                    if (isNew) {
                        Achievement a = new Achievement();
                        a.setId(id);
                        a.setCode(rs.getString("code"));
                        a.setTitle(rs.getString("title"));
                        a.setDescription(rs.getString("description"));
                        a.setIcon(rs.getString("icon"));
                        a.setXpReward(xpReward);
                        unlocked.add(a);

                        // Бонусный XP за достижение
                        try (PreparedStatement upd = conn.prepareStatement(
                                "UPDATE users SET xp = xp + ? WHERE id = ?")) {
                            upd.setInt(1, xpReward); upd.setInt(2, user.getId());
                            upd.executeUpdate();
                        }
                        user.setXp(user.getXp() + xpReward);
                    }
                }
            }
        }

        // Повторный пересчёт уровня (на случай если бонусный XP перекинул на новый уровень)
        int lvl2 = computeLevel(user.getXp());
        if (lvl2 != user.getLevel()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET level = ? WHERE id = ?")) {
                ps.setInt(1, lvl2); ps.setInt(2, user.getId());
                ps.executeUpdate();
            }
            user.setLevel(lvl2);
        }

        return unlocked;
    }

    private int countScalar(Connection conn, String sql, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    /** Upfront-вызов после любого действия, обновляет сессионного пользователя. */
    public List<Achievement> recalculate(User user) {
        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<Achievement> res = recalculate(c, user);
                c.commit();
                return res;
            } catch (SQLException ex) {
                c.rollback();
                throw new RuntimeException(ex);
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
