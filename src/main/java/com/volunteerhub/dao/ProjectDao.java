package com.volunteerhub.dao;

import com.volunteerhub.model.Project;
import com.volunteerhub.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectDao {

    private Project map(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setId(rs.getInt("id"));
        p.setOrganizationId(rs.getInt("organization_id"));
        try { p.setOrganizationName(rs.getString("org_name")); } catch (SQLException ignored) {}
        p.setTitle(rs.getString("title"));
        p.setShortDesc(rs.getString("short_desc"));
        p.setFullDesc(rs.getString("full_desc"));
        p.setImageUrl(rs.getString("image_url"));
        p.setCategory(rs.getString("category"));
        p.setGoalAmount(rs.getBigDecimal("goal_amount"));
        p.setCollected(rs.getBigDecimal("collected"));
        p.setLatitude(rs.getBigDecimal("latitude"));
        p.setLongitude(rs.getBigDecimal("longitude"));
        p.setLocationName(rs.getString("location_name"));
        p.setStatus(rs.getString("status"));
        Timestamp c = rs.getTimestamp("created_at");
        p.setCreatedAt(c == null ? null : c.toLocalDateTime());
        Date d = rs.getDate("deadline");
        p.setDeadline(d == null ? null : d.toLocalDate());
        return p;
    }

    private static final String SELECT_WITH_ORG = """
        SELECT p.*, o.name AS org_name
          FROM projects p
          LEFT JOIN organizations o ON o.id = p.organization_id
        """;

    public List<Project> findAll() {
        return findFiltered(null, null);
    }

    public List<Project> findFiltered(String category, String status) {
        StringBuilder sql = new StringBuilder(SELECT_WITH_ORG).append(" WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (category != null && !category.isBlank()) {
            sql.append(" AND p.category = ? ");
            args.add(category);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND p.status = ? ");
            args.add(status);
        }
        sql.append(" ORDER BY p.created_at DESC ");

        List<Project> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<Project> findById(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_WITH_ORG + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Project> findByOrganization(int orgId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_WITH_ORG + " WHERE p.organization_id = ? ORDER BY p.created_at DESC")) {
            ps.setInt(1, orgId);
            List<Project> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int create(Project p) {
        String sql = """
            INSERT INTO projects(organization_id, title, short_desc, full_desc, image_url,
                                 category, goal_amount, latitude, longitude, location_name, status, deadline)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getOrganizationId());
            ps.setString(2, p.getTitle());
            ps.setString(3, p.getShortDesc());
            ps.setString(4, p.getFullDesc());
            ps.setString(5, p.getImageUrl());
            ps.setString(6, p.getCategory());
            ps.setBigDecimal(7, p.getGoalAmount() == null ? BigDecimal.ZERO : p.getGoalAmount());
            ps.setBigDecimal(8, p.getLatitude());
            ps.setBigDecimal(9, p.getLongitude());
            ps.setString(10, p.getLocationName());
            ps.setString(11, p.getStatus() == null ? "ACTIVE" : p.getStatus());
            if (p.getDeadline() == null) ps.setNull(12, Types.DATE);
            else                         ps.setDate(12, Date.valueOf(p.getDeadline()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void update(Project p) {
        String sql = """
            UPDATE projects SET organization_id=?, title=?, short_desc=?, full_desc=?, image_url=?,
                                category=?, goal_amount=?, latitude=?, longitude=?, location_name=?,
                                status=?, deadline=?
            WHERE id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getOrganizationId());
            ps.setString(2, p.getTitle());
            ps.setString(3, p.getShortDesc());
            ps.setString(4, p.getFullDesc());
            ps.setString(5, p.getImageUrl());
            ps.setString(6, p.getCategory());
            ps.setBigDecimal(7, p.getGoalAmount());
            ps.setBigDecimal(8, p.getLatitude());
            ps.setBigDecimal(9, p.getLongitude());
            ps.setString(10, p.getLocationName());
            ps.setString(11, p.getStatus());
            if (p.getDeadline() == null) ps.setNull(12, Types.DATE);
            else                         ps.setDate(12, Date.valueOf(p.getDeadline()));
            ps.setInt(13, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM projects WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Добавление собранной суммы в рамках транзакции пожертвования. */
    public void addCollected(Connection conn, int projectId, BigDecimal delta) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE projects SET collected = collected + ? WHERE id = ?")) {
            ps.setBigDecimal(1, delta);
            ps.setInt(2, projectId);
            ps.executeUpdate();
        }
    }

    public int countAll() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM projects");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public BigDecimal sumCollected() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(collected),0) FROM projects");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
