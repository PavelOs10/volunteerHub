package com.volunteerhub.dao;

import com.volunteerhub.model.Donation;
import com.volunteerhub.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonationDao {

    private final UserDao userDao = new UserDao();
    private final ProjectDao projectDao = new ProjectDao();

    private Donation map(ResultSet rs) throws SQLException {
        Donation d = new Donation();
        d.setId(rs.getInt("id"));
        d.setUserId(rs.getInt("user_id"));
        d.setProjectId(rs.getInt("project_id"));
        d.setAmount(rs.getBigDecimal("amount"));
        d.setMessage(rs.getString("message"));
        d.setAnonymous(rs.getBoolean("is_anonymous"));
        Timestamp c = rs.getTimestamp("created_at");
        d.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { d.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
        try { d.setProjectTitle(rs.getString("project_title")); } catch (SQLException ignored) {}
        return d;
    }

    /**
     * Атомарное создание пожертвования:
     *  1) списание с баланса пользователя,
     *  2) добавление к собранным проекта,
     *  3) статистика + XP пользователю,
     *  4) запись в donations.
     * Возвращает итоговую XP-дельту (для геймификации).
     */
    public int createTransactional(int userId, int projectId, BigDecimal amount,
                                   String message, boolean anonymous) {
        int xpEarned = calcXp(amount);
        String sql = """
            INSERT INTO donations(user_id, project_id, amount, message, is_anonymous)
            VALUES (?,?,?,?,?)
            """;
        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            try {
                // 1. Проверка баланса
                try (PreparedStatement chk = c.prepareStatement(
                        "SELECT balance FROM users WHERE id = ? FOR UPDATE")) {
                    chk.setInt(1, userId);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (!rs.next()) throw new RuntimeException("Пользователь не найден");
                        BigDecimal bal = rs.getBigDecimal(1);
                        if (bal.compareTo(amount) < 0) {
                            throw new IllegalStateException("Недостаточно средств");
                        }
                    }
                }
                userDao.addToBalance(c, userId, amount.negate());
                projectDao.addCollected(c, projectId, amount);
                userDao.addDonationStats(c, userId, amount, xpEarned);

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, projectId);
                    ps.setBigDecimal(3, amount);
                    ps.setString(4, message);
                    ps.setBoolean(5, anonymous);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                throw ex instanceof RuntimeException re ? re : new RuntimeException(ex);
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return xpEarned;
    }

    /** 1 XP за каждые 10 ₽. */
    public static int calcXp(BigDecimal amount) {
        return amount.divide(BigDecimal.TEN, 0, java.math.RoundingMode.DOWN).intValue();
    }

    public List<Donation> findByUser(int userId) {
        String sql = """
            SELECT d.*, p.title AS project_title
              FROM donations d
              JOIN projects p ON p.id = d.project_id
             WHERE d.user_id = ?
             ORDER BY d.created_at DESC
             LIMIT 50
            """;
        List<Donation> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Donation> findByProject(int projectId) {
        String sql = """
            SELECT d.*,
                   CASE WHEN d.is_anonymous THEN 'Аноним' ELSE u.username END AS user_name
              FROM donations d
              JOIN users u ON u.id = d.user_id
             WHERE d.project_id = ?
             ORDER BY d.created_at DESC
             LIMIT 20
            """;
        List<Donation> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int countByUser(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM donations WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public BigDecimal sumAll() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(amount),0) FROM donations");
             ResultSet rs = ps.executeQuery()) {
            rs.next(); return rs.getBigDecimal(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
