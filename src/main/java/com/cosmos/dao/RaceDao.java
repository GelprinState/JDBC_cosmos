package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Race;
import com.cosmos.model.Ship;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RaceDao {

    public List<Race> findAll() throws SQLException {
        String sql = "SELECT id, ship_id, direction FROM cosmos.race ORDER BY id";
        List<Race> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Race> findAllWithShip() throws SQLException {
        String sql = """
                SELECT r.id, r.ship_id, r.direction,
                       s.id as s_id, s.name, s.type_ship, s.crew_id
                FROM cosmos.race r
                JOIN cosmos.ship s ON r.ship_id = s.id
                ORDER BY r.id
                """;
        List<Race> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Race race = mapRow(rs);
                Ship ship = new Ship();
                ship.setId(rs.getInt("s_id"));
                ship.setName(rs.getString("name"));
                ship.setTypeShip(rs.getString("type_ship"));
                ship.setCrewId(rs.getInt("crew_id"));
                race.setShip(ship);
                result.add(race);
            }
        }
        return result;
    }

    public int insert(Race race) throws SQLException {
        String sql = "INSERT INTO cosmos.race (ship_id, direction) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, race.getShipId());
            ps.setString(2, race.getDirection());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    race.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Race race) throws SQLException {
        String sql = "UPDATE cosmos.race SET ship_id = ?, direction = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, race.getShipId());
            ps.setString(2, race.getDirection());
            ps.setInt(3, race.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.race WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Race mapRow(ResultSet rs) throws SQLException {
        Race race = new Race();
        race.setId(rs.getInt("id"));
        race.setShipId(rs.getInt("ship_id"));
        race.setDirection(rs.getString("direction"));
        return race;
    }
}