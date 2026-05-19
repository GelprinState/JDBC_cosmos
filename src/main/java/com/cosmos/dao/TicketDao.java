package com.cosmos.dao;

import com.cosmos.db.ConnectionManager;
import com.cosmos.model.Ticket;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketDao {

    public List<Ticket> findAll() throws SQLException {
        String sql = "SELECT id, client_id, race_id, capsule_type_id, final_price FROM cosmos.tickets ORDER BY id";
        List<Ticket> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Ticket> findByClientId(int clientId) throws SQLException {
        String sql = "SELECT id, client_id, race_id, capsule_type_id, final_price FROM cosmos.tickets WHERE client_id = ? ORDER BY id";
        List<Ticket> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int purchaseTicket(int clientId, int raceId, int capsuleTypeId) throws SQLException {
        String checkResultsSql = """
            SELECT 
                rc.result AS centrifuge,
                rn.result AS nevesomost,
                rp.result AS psychology
            FROM cosmos.clients c
            LEFT JOIN cosmos.results rc ON c.result_centrifuge = rc.id
            LEFT JOIN cosmos.results rn ON c.result_nevesomost = rn.id
            LEFT JOIN cosmos.results rp ON c.result_psychology = rp.id
            WHERE c.id = ?
            """;

        String checkStockSql = """
            SELECT sc.quantity 
            FROM cosmos.ship_capsule sc
            JOIN cosmos.race r ON r.ship_id = sc.ship_id
            WHERE r.id = ? AND sc.capsule_type_id = ?
            """;

        String checkDuplicateSql = "SELECT COUNT(*) FROM cosmos.tickets WHERE client_id = ? AND race_id = ?";
        String getPriceSql = "SELECT price FROM cosmos.capsule_type WHERE id = ?";
        String insertSql = "INSERT INTO cosmos.tickets (client_id, race_id, capsule_type_id, final_price) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE cosmos.ship_capsule SET quantity = quantity - 1 WHERE ship_id = (SELECT ship_id FROM cosmos.race WHERE id = ?) AND capsule_type_id = ?";

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(checkResultsSql)) {
                    ps.setInt(1, clientId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        String centrifuge = rs.getString("centrifuge");
                        String nevesomost = rs.getString("nevesomost");
                        String psychology = rs.getString("psychology");

                        if (centrifuge == null || nevesomost == null || psychology == null) {
                            conn.rollback();
                            throw new SQLException("ДОСТУП ЗАПРЕЩЁН! У клиента отсутствуют результаты тестов");
                        }

                        if (!"отлично".equals(centrifuge) || !"отлично".equals(nevesomost) || !"отлично".equals(psychology)) {
                            conn.rollback();
                            throw new SQLException("ДОСТУП ЗАПРЕЩЁН! Клиент не прошёл все тесты на 'отлично'");
                        }
                    } else {
                        conn.rollback();
                        throw new SQLException("Клиент не найден");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(checkStockSql)) {
                    ps.setInt(1, raceId);
                    ps.setInt(2, capsuleTypeId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next() || rs.getInt(1) <= 0) {
                        conn.rollback();
                        throw new SQLException("Нет свободных капсул данного типа на этот рейс");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(checkDuplicateSql)) {
                    ps.setInt(1, clientId);
                    ps.setInt(2, raceId);
                    ResultSet rs = ps.executeQuery();
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        conn.rollback();
                        throw new SQLException("Клиент уже купил билет на этот рейс");
                    }
                }

                BigDecimal price;
                try (PreparedStatement ps = conn.prepareStatement(getPriceSql)) {
                    ps.setInt(1, capsuleTypeId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        conn.rollback();
                        throw new SQLException("Тип капсулы не найден");
                    }
                    price = rs.getBigDecimal("price");
                }

                int ticketId;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, clientId);
                    ps.setInt(2, raceId);
                    ps.setInt(3, capsuleTypeId);
                    ps.setBigDecimal(4, price);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            ticketId = keys.getInt(1);
                        } else {
                            throw new SQLException("Не удалось получить ID билета");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                    ps.setInt(1, raceId);
                    ps.setInt(2, capsuleTypeId);
                    int updated = ps.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        throw new SQLException("Не удалось обновить количество капсул");
                    }
                }

                conn.commit();
                System.out.printf("Билет куплен! id=%d, клиент=%d, рейс=%d, цена=%.2f%n", ticketId, clientId, raceId, price);
                return ticketId;

            } catch (SQLException e) {
                conn.rollback();
                System.out.printf("Ошибк: %s%n", e.getMessage());
                throw e;
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cosmos.tickets WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int deleteByClientAndRace(int clientId, int raceId) throws SQLException {
        String sql = "DELETE FROM cosmos.tickets WHERE client_id = ? AND race_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ps.setInt(2, raceId);
            return ps.executeUpdate();
        }
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setId(rs.getInt("id"));
        ticket.setClientId(rs.getInt("client_id"));
        ticket.setRaceId(rs.getInt("race_id"));
        int capsuleTypeId = rs.getInt("capsule_type_id");
        if (!rs.wasNull()) {
            ticket.setCapsuleTypeId(capsuleTypeId);
        }
        ticket.setFinalPrice(rs.getBigDecimal("final_price"));
        return ticket;
    }
}