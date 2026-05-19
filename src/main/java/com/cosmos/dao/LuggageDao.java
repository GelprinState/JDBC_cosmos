package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Luggage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LuggageDao {

    public List<Luggage> findAll() throws SQLException {
        String sql = "SELECT id, mass, food, client_id FROM cosmos.luggage ORDER BY id";
        List<Luggage> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }


    public int insert(Luggage luggage) throws SQLException {
        String sql = "INSERT INTO cosmos.luggage (mass, food, client_id) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBigDecimal(1, luggage.getMass());
            ps.setString(2, luggage.getFood());
            if (luggage.getClientId() != null) {
                ps.setInt(3, luggage.getClientId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    luggage.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Luggage luggage) throws SQLException {
        String sql = "UPDATE cosmos.luggage SET mass = ?, food = ?, client_id = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, luggage.getMass());
            ps.setString(2, luggage.getFood());
            if (luggage.getClientId() != null) {
                ps.setInt(3, luggage.getClientId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, luggage.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.luggage WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int batchInsert(List<Luggage> luggageList) throws SQLException {
        String sql = "INSERT INTO cosmos.luggage (mass, food, client_id) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (Luggage l : luggageList) {
                ps.setBigDecimal(1, l.getMass());
                ps.setString(2, l.getFood());
                if (l.getClientId() != null) {
                    ps.setInt(3, l.getClientId());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            conn.commit();
            return counts.length;
        }
    }

    private Luggage mapRow(ResultSet rs) throws SQLException {
        int clientId = rs.getInt("client_id");
        return new Luggage(
                rs.getInt("id"),
                rs.getBigDecimal("mass"),
                rs.getString("food"),
                rs.wasNull() ? null : clientId
        );
    }
}