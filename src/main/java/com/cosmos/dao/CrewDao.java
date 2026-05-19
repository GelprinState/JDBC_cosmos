package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Crew;
import com.cosmos.model.Worker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CrewDao {

    public List<Crew> findAll() throws SQLException {
        String sql = "SELECT id, crew_name FROM cosmos.crew ORDER BY id";
        List<Crew> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Crew> findAllWithWorkers() throws SQLException {
        String sql = """
                SELECT c.id, c.crew_name,
                       w.id as w_id, w.first_name, w.last_name, w.number_phone, w.rank
                FROM cosmos.crew c
                LEFT JOIN cosmos.worker_crew wc ON c.id = wc.crew_id
                LEFT JOIN cosmos.worker w ON wc.worker_id = w.id
                ORDER BY c.id, w.id
                """;
        List<Crew> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            Crew currentCrew = null;
            while (rs.next()) {
                int crewId = rs.getInt("id");
                if (currentCrew == null || currentCrew.getId() != crewId) {
                    if (currentCrew != null) result.add(currentCrew);
                    currentCrew = mapRow(rs);
                    currentCrew.setWorkers(new ArrayList<>());
                }
                if (rs.getObject("w_id") != null) {
                    Worker worker = new Worker(
                            rs.getInt("w_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("number_phone"),
                            rs.getString("rank")
                    );
                    currentCrew.getWorkers().add(worker);
                }
            }
            if (currentCrew != null) result.add(currentCrew);
        }
        return result;
    }

    public int insert(Crew crew) throws SQLException {
        String sql = "INSERT INTO cosmos.crew (crew_name) VALUES (?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, crew.getCrewName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    crew.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Crew crew) throws SQLException {
        String sql = "UPDATE cosmos.crew SET crew_name = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, crew.getCrewName());
            ps.setInt(2, crew.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.crew WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Crew mapRow(ResultSet rs) throws SQLException {
        return new Crew(
                rs.getInt("id"),
                rs.getString("crew_name")
        );
    }
}