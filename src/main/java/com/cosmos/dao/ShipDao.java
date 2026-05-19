package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Crew;
import com.cosmos.model.Ship;
import com.cosmos.model.ShipCapsule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShipDao {

    private final ShipCapsuleDao shipCapsuleDao = new ShipCapsuleDao();

    public List<Ship> findAll() throws SQLException {
        String sql = "SELECT id, name, type_ship, crew_id FROM cosmos.ship ORDER BY id";
        List<Ship> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Ship> findAllWithDetails() throws SQLException {
        String sql = """
                SELECT s.id, s.name, s.type_ship, s.crew_id,
                       c.id as crew_id2, c.crew_name
                FROM cosmos.ship s
                LEFT JOIN cosmos.crew c ON s.crew_id = c.id
                ORDER BY s.id
                """;
        List<Ship> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Ship ship = mapRow(rs);
                if (rs.getObject("crew_id2") != null) {
                    Crew crew = new Crew(
                            rs.getInt("crew_id2"),
                            rs.getString("crew_name")
                    );
                    ship.setCrew(crew);
                }
                ship.setCapsules(shipCapsuleDao.findByShipId(ship.getId()));
                result.add(ship);
            }
        }
        return result;
    }

    public int insert(Ship ship) throws SQLException {
        String sql = "INSERT INTO cosmos.ship (name, type_ship, crew_id) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ship.getName());
            ps.setString(2, ship.getTypeShip());
            ps.setInt(3, ship.getCrewId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    ship.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Ship ship) throws SQLException {
        String sql = "UPDATE cosmos.ship SET name = ?, type_ship = ?, crew_id = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ship.getName());
            ps.setString(2, ship.getTypeShip());
            ps.setInt(3, ship.getCrewId());
            ps.setInt(4, ship.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        shipCapsuleDao.deleteByShipId(id);
        String sql = "DELETE FROM cosmos.ship WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Ship mapRow(ResultSet rs) throws SQLException {
        return new Ship(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("type_ship"),
                rs.getInt("crew_id")
        );
    }
}