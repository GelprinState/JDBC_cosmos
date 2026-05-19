package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.ShipCapsule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShipCapsuleDao {

    public List<ShipCapsule> findByShipId(int shipId) throws SQLException {
        String sql = "SELECT ship_id, capsule_type_id, quantity FROM cosmos.ship_capsule WHERE ship_id = ? ORDER BY capsule_type_id";
        List<ShipCapsule> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<ShipCapsule> findAll() throws SQLException {
        String sql = "SELECT ship_id, capsule_type_id, quantity FROM cosmos.ship_capsule ORDER BY ship_id, capsule_type_id";
        List<ShipCapsule> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public void insert(ShipCapsule shipCapsule) throws SQLException {
        String sql = "INSERT INTO cosmos.ship_capsule (ship_id, capsule_type_id, quantity) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipCapsule.getShipId());
            ps.setInt(2, shipCapsule.getCapsuleTypeId());
            ps.setInt(3, shipCapsule.getQuantity());
            ps.executeUpdate();
        }
    }

    public void delete(int shipId, int capsuleTypeId) throws SQLException {
        String sql = "DELETE FROM cosmos.ship_capsule WHERE ship_id = ? AND capsule_type_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipId);
            ps.setInt(2, capsuleTypeId);
            ps.executeUpdate();
        }
    }

    public void deleteByShipId(int shipId) throws SQLException {
        String sql = "DELETE FROM cosmos.ship_capsule WHERE ship_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipId);
            ps.executeUpdate();
        }
    }


    private ShipCapsule mapRow(ResultSet rs) throws SQLException {
        return new ShipCapsule(
                rs.getInt("ship_id"),
                rs.getInt("capsule_type_id"),
                rs.getInt("quantity")
        );
    }
}