package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Result;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResultDao {

    public List<Result> findAll() throws SQLException {
        String sql = "SELECT id, stage, result FROM cosmos.results ORDER BY id";
        List<Result> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int insert(Result result) throws SQLException {
        String sql = "INSERT INTO cosmos.results (stage, result) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, result.getStage());
            ps.setString(2, result.getResult());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    result.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Result result) throws SQLException {
        String sql = "UPDATE cosmos.results SET stage = ?, result = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, result.getStage());
            ps.setString(2, result.getResult());
            ps.setInt(3, result.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.results WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Result mapRow(ResultSet rs) throws SQLException {
        return new Result(
                rs.getInt("id"),
                rs.getString("stage"),
                rs.getString("result")
        );
    }
}