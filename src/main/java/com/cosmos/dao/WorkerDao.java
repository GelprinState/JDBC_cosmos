package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Worker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WorkerDao {

    public List<Worker> findAll() throws SQLException {
        String sql = "SELECT id, first_name, last_name, number_phone, rank FROM cosmos.worker ORDER BY id";
        List<Worker> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Worker> findById(int id) throws SQLException {
        String sql = "SELECT id, first_name, last_name, number_phone, rank FROM cosmos.worker WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Worker worker) throws SQLException {
        String sql = "INSERT INTO cosmos.worker (first_name, last_name, number_phone, rank) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, worker.getFirstName());
            ps.setString(2, worker.getLastName());
            ps.setString(3, worker.getPhone());
            ps.setString(4, worker.getRank());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    worker.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Worker worker) throws SQLException {
        String sql = "UPDATE cosmos.worker SET first_name = ?, last_name = ?, number_phone = ?, rank = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, worker.getFirstName());
            ps.setString(2, worker.getLastName());
            ps.setString(3, worker.getPhone());
            ps.setString(4, worker.getRank());
            ps.setInt(5, worker.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.worker WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Worker mapRow(ResultSet rs) throws SQLException {
        return new Worker(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("number_phone"),
                rs.getString("rank")
        );
    }
}