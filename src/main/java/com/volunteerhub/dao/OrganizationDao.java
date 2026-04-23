package com.volunteerhub.dao;

import com.volunteerhub.model.Organization;
import com.volunteerhub.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganizationDao {

    private Organization map(ResultSet rs) throws SQLException {
        Organization o = new Organization();
        o.setId(rs.getInt("id"));
        o.setName(rs.getString("name"));
        o.setDescription(rs.getString("description"));
        o.setLogoUrl(rs.getString("logo_url"));
        o.setWebsite(rs.getString("website"));
        o.setEmail(rs.getString("email"));
        o.setPhone(rs.getString("phone"));
        o.setAddress(rs.getString("address"));
        o.setCategory(rs.getString("category"));
        o.setVerified(rs.getBoolean("is_verified"));
        Timestamp c = rs.getTimestamp("created_at");
        o.setCreatedAt(c == null ? null : c.toLocalDateTime());
        try { o.setProjectsCount(rs.getInt("projects_count")); } catch (SQLException ignored) {}
        return o;
    }

    public List<Organization> findAll() {
        String sql = """
            SELECT o.*, (SELECT COUNT(*) FROM projects p WHERE p.organization_id = o.id) AS projects_count
            FROM organizations o
            ORDER BY o.is_verified DESC, o.name
            """;
        List<Organization> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<Organization> findById(int id) {
        String sql = """
            SELECT o.*, (SELECT COUNT(*) FROM projects p WHERE p.organization_id = o.id) AS projects_count
            FROM organizations o WHERE o.id = ?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int create(Organization o) {
        String sql = """
            INSERT INTO organizations(name, description, logo_url, website, email, phone, address, category, is_verified)
            VALUES (?,?,?,?,?,?,?,?,?) RETURNING id
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getName());
            ps.setString(2, o.getDescription());
            ps.setString(3, o.getLogoUrl());
            ps.setString(4, o.getWebsite());
            ps.setString(5, o.getEmail());
            ps.setString(6, o.getPhone());
            ps.setString(7, o.getAddress());
            ps.setString(8, o.getCategory());
            ps.setBoolean(9, o.isVerified());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void update(Organization o) {
        String sql = """
            UPDATE organizations SET name=?, description=?, logo_url=?, website=?,
                   email=?, phone=?, address=?, category=?, is_verified=?
            WHERE id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getName());
            ps.setString(2, o.getDescription());
            ps.setString(3, o.getLogoUrl());
            ps.setString(4, o.getWebsite());
            ps.setString(5, o.getEmail());
            ps.setString(6, o.getPhone());
            ps.setString(7, o.getAddress());
            ps.setString(8, o.getCategory());
            ps.setBoolean(9, o.isVerified());
            ps.setInt(10, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM organizations WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countAll() {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM organizations");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
