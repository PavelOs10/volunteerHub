package com.volunteerhub.dao;

import com.volunteerhub.model.Event;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventDao {

    private Event map(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("id"));
        int oid = rs.getInt("organization_id");
        e.setOrganizationId(rs.wasNull() ? null : oid);
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setLocation(rs.getString("location"));
        e.setLatitude(rs.getBigDecimal("latitude"));
        e.setLongitude(rs.getBigDecimal("longitude"));
        Timestamp t = rs.getTimestamp("event_date");
        e.setEventDate(t == null ? null : t.toLocalDateTime());
        int mp = rs.getInt("max_participants");
        e.setMaxParticipants(rs.wasNull() ? null : mp);
        e.setXpReward(rs.getInt("xp_reward"));
        Timestamp c = rs.getTimestamp("created_at");
        e.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { e.setOrganizationName(rs.getString("org_name")); } catch (SQLException ignored) {}
        try { e.setParticipantsCount(rs.getInt("participants_count")); } catch (SQLException ignored) {}
        try { e.setCurrentUserJoined(rs.getInt("joined_by_me") == 1); } catch (SQLException ignored) {}
        return e;
    }

    private static final String SELECT_AGG = """
        SELECT e.*, o.name AS org_name,
               (SELECT COUNT(*) FROM event_participants ep WHERE ep.event_id = e.id) AS participants_count,
               CASE WHEN ? IS NULL THEN 0
                    ELSE (SELECT COUNT(*) FROM event_participants ep
                          WHERE ep.event_id = e.id AND ep.user_id = ?) END AS joined_by_me
          FROM events e
          LEFT JOIN organizations o ON o.id = e.organization_id
        """;

    public List<Event> findUpcoming(Integer userId) {
        String sql = SELECT_AGG + " WHERE e.event_date >= NOW() ORDER BY e.event_date ASC";
        return list(sql, userId);
    }

    public List<Event> findAll(Integer userId) {
        String sql = SELECT_AGG + " ORDER BY e.event_date ASC";
        return list(sql, userId);
    }

    private List<Event> list(String sql, Integer userId) {
        List<Event> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) { ps.setNull(1, Types.INTEGER); ps.setNull(2, Types.INTEGER); }
            else                { ps.setInt(1, userId);         ps.setInt(2, userId); }
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<Event> findById(int id, Integer userId) {
        String sql = SELECT_AGG + " WHERE e.id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) { ps.setNull(1, Types.INTEGER); ps.setNull(2, Types.INTEGER); }
            else                { ps.setInt(1, userId);         ps.setInt(2, userId); }
            ps.setInt(3, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int create(Event e) {
        String sql = """
            INSERT INTO events(organization_id, title, description, location, latitude, longitude,
                               event_date, max_participants, xp_reward)
            VALUES (?,?,?,?,?,?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (e.getOrganizationId() == null) ps.setNull(1, Types.INTEGER);
            else                               ps.setInt(1, e.getOrganizationId());
            ps.setString(2, e.getTitle());
            ps.setString(3, e.getDescription());
            ps.setString(4, e.getLocation());
            ps.setBigDecimal(5, e.getLatitude());
            ps.setBigDecimal(6, e.getLongitude());
            ps.setTimestamp(7, Timestamp.valueOf(e.getEventDate()));
            if (e.getMaxParticipants() == null) ps.setNull(8, Types.INTEGER);
            else                                ps.setInt(8, e.getMaxParticipants());
            ps.setInt(9, e.getXpReward() == 0 ? 50 : e.getXpReward());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException ex) { throw new RuntimeException(ex); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void update(Event e) {
        String sql = """
            UPDATE events SET organization_id=?, title=?, description=?, location=?, latitude=?, longitude=?,
                              event_date=?, max_participants=?, xp_reward=?
            WHERE id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (e.getOrganizationId() == null) ps.setNull(1, Types.INTEGER);
            else                               ps.setInt(1, e.getOrganizationId());
            ps.setString(2, e.getTitle());
            ps.setString(3, e.getDescription());
            ps.setString(4, e.getLocation());
            ps.setBigDecimal(5, e.getLatitude());
            ps.setBigDecimal(6, e.getLongitude());
            ps.setTimestamp(7, Timestamp.valueOf(e.getEventDate()));
            if (e.getMaxParticipants() == null) ps.setNull(8, Types.INTEGER);
            else                                ps.setInt(8, e.getMaxParticipants());
            ps.setInt(9, e.getXpReward() == 0 ? 50 : e.getXpReward());
            ps.setInt(10, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new RuntimeException(ex); }
    }

    public boolean join(int eventId, int userId) {
        String sql = "INSERT INTO event_participants(event_id, user_id) VALUES (?,?) ON CONFLICT DO NOTHING";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, eventId); ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void leave(int eventId, int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM event_participants WHERE event_id=? AND user_id=?")) {
            ps.setInt(1, eventId); ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countJoinedByUser(int userId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM event_participants WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
