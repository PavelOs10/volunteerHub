package com.volunteerhub.dao;

import com.volunteerhub.model.User;
import com.volunteerhub.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

    /** Маппинг ResultSet -> User. */
    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setCity(rs.getString("city"));
        u.setBio(rs.getString("bio"));
        u.setAvatarUrl(rs.getString("avatar_url"));
        u.setRole(rs.getString("role"));
        u.setBalance(rs.getBigDecimal("balance"));
        u.setTotalDonated(rs.getBigDecimal("total_donated"));
        u.setVolunteerHours(rs.getInt("volunteer_hours"));
        u.setXp(rs.getInt("xp"));
        u.setLevel(rs.getInt("level"));
        u.setBlocked(rs.getBoolean("is_blocked"));
        Timestamp c = rs.getTimestamp("created_at");
        u.setCreatedAt(c == null ? null : c.toLocalDateTime());
        Timestamp l = rs.getTimestamp("last_login");
        u.setLastLogin(l == null ? null : l.toLocalDateTime());
        return u;
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int create(User u) {
        String sql = """
            INSERT INTO users(username, email, password_hash, full_name, city, role)
            VALUES (?,?,?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getFullName());
            ps.setString(5, u.getCity());
            ps.setString(6, u.getRole() == null ? "USER" : u.getRole());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateProfile(User u) {
        String sql = """
            UPDATE users SET full_name=?, phone=?, city=?, bio=?, avatar_url=?
            WHERE id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getPhone());
            ps.setString(3, u.getCity());
            ps.setString(4, u.getBio());
            ps.setString(5, u.getAvatarUrl());
            ps.setInt   (6, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateLastLogin(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET last_login = NOW() WHERE id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Изменение баланса (может быть отрицательным — списание). */
    public void addToBalance(Connection conn, int userId, BigDecimal delta) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET balance = balance + ? WHERE id = ?")) {
            ps.setBigDecimal(1, delta);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Учёт донатов + XP. */
    public void addDonationStats(Connection conn, int userId, BigDecimal amount, int xpDelta) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET total_donated = total_donated + ?, xp = xp + ? WHERE id = ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, xpDelta);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    public void addXp(Connection conn, int userId, int xpDelta) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET xp = xp + ? WHERE id = ?")) {
            ps.setInt(1, xpDelta);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void setLevel(Connection conn, int userId, int level) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET level = ? WHERE id = ?")) {
            ps.setInt(1, level);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    /** Топ по XP — для рейтинга волонтёров. */
    public List<User> topByXp(int limit) {
        String sql = "SELECT * FROM users WHERE role = 'USER' AND is_blocked = FALSE ORDER BY xp DESC LIMIT ?";
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void setBlocked(int userId, boolean blocked) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET is_blocked = ? WHERE id = ?")) {
            ps.setBoolean(1, blocked);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void topUpBalance(int userId, BigDecimal amount) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET balance = balance + ? WHERE id = ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countAll() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
