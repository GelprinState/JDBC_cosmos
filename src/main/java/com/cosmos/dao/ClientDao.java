package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Client;
import com.cosmos.model.Luggage;
import com.cosmos.model.Result;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT id, name, luggage_id, result_centrifuge, result_nevesomost, result_psychology FROM cosmos.clients ORDER BY id";
        List<Client> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int insert(Client client) throws SQLException {
        String sql = "INSERT INTO cosmos.clients (name, luggage_id, result_centrifuge, result_nevesomost, result_psychology) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getName());
            setIntegerOrNull(ps, 2, client.getLuggageId());
            setIntegerOrNull(ps, 3, client.getResultCentrifuge());
            setIntegerOrNull(ps, 4, client.getResultNevesomost());
            setIntegerOrNull(ps, 5, client.getResultPsychology());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    client.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Client client) throws SQLException {
        String sql = "UPDATE cosmos.clients SET name = ?, luggage_id = ?, result_centrifuge = ?, result_nevesomost = ?, result_psychology = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getName());
            setIntegerOrNull(ps, 2, client.getLuggageId());
            setIntegerOrNull(ps, 3, client.getResultCentrifuge());
            setIntegerOrNull(ps, 4, client.getResultNevesomost());
            setIntegerOrNull(ps, 5, client.getResultPsychology());
            ps.setInt(6, client.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.clients WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void setIntegerOrNull(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value != null) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        int luggageId = rs.getInt("luggage_id");
        int centrifuge = rs.getInt("result_centrifuge");
        int nevesomost = rs.getInt("result_nevesomost");
        int psychology = rs.getInt("result_psychology");

        return new Client(
                rs.getInt("id"),
                rs.getString("name"),
                rs.wasNull() ? null : luggageId,
                rs.wasNull() ? null : centrifuge,
                rs.wasNull() ? null : nevesomost,
                rs.wasNull() ? null : psychology
        );
    }
}