package com.cosmos.service;

import com.cosmos.db.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusinessQueryService {

    public void ticketsByDirection() throws SQLException {
        System.out.println("\n=== Количество билетов по направлениям ===");
        String sql = """
                SELECT r.direction, COUNT(t.id) as ticket_count
                FROM cosmos.race r
                LEFT JOIN cosmos.tickets t ON r.id = t.race_id
                GROUP BY r.direction
                ORDER BY ticket_count DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s %-10s%n", "Направление", "Билетов");
            while (rs.next()) {
                System.out.printf("%-20s %-10d%n",
                        rs.getString("direction"),
                        rs.getInt("ticket_count"));
            }
        }
    }

    public void shipsWithCrew() throws SQLException {
        System.out.println("\n=== Корабли и их экипажи ===");
        String sql = """
                SELECT s.id, s.name, s.type_ship, c.crew_name,
                       STRING_AGG(w.first_name || ' ' || w.last_name, ', ') as crew_members
                FROM cosmos.ship s
                JOIN cosmos.crew c ON s.crew_id = c.id
                LEFT JOIN cosmos.worker_crew wc ON c.id = wc.crew_id
                LEFT JOIN cosmos.worker w ON wc.worker_id = w.id
                GROUP BY s.id, s.name, s.type_ship, c.crew_name
                ORDER BY s.id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-15s %-15s %-15s %-25s%n",
                    "ID", "Название", "Тип", "Команда", "Состав команды");
            while (rs.next()) {
                String members = rs.getString("crew_members");
                System.out.printf("%-5d %-15s %-15s %-15s %-25s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type_ship"),
                        rs.getString("crew_name"),
                        members != null ? (members.length() > 25 ? members.substring(0, 22) + "..." : members) : "—");
            }
        }
    }

    public void racesWithTicketCount() throws SQLException {
        System.out.println("\n=== Рейсы и количество билетов ===");
        String sql = """
                SELECT r.id, r.direction, s.name as ship_name, COUNT(t.id) as tickets_sold
                FROM cosmos.race r
                JOIN cosmos.ship s ON r.ship_id = s.id
                LEFT JOIN cosmos.tickets t ON r.id = t.race_id
                GROUP BY r.id, r.direction, s.name
                ORDER BY tickets_sold DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-15s %-20s %-10s%n", "ID", "Направление", "Корабль", "Билетов");
            while (rs.next()) {
                System.out.printf("%-5d %-15s %-20s %-10d%n",
                        rs.getInt("id"),
                        rs.getString("direction"),
                        rs.getString("ship_name"),
                        rs.getInt("tickets_sold"));
            }
        }
    }

    public void clientsWithTestResults() throws SQLException {
        System.out.println("\n=== Клиенты и результаты тестов ===");
        String sql = """
                SELECT c.id, c.name,
                       rc.result as centrifuge,
                       rn.result as nevesomost,
                       rp.result as psychology
                FROM cosmos.clients c
                LEFT JOIN cosmos.results rc ON c.result_centrifuge = rc.id
                LEFT JOIN cosmos.results rn ON c.result_nevesomost = rn.id
                LEFT JOIN cosmos.results rp ON c.result_psychology = rp.id
                ORDER BY c.id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-15s %-12s %-12s %-12s%n",
                    "ID", "Клиент", "Центрифуга", "Невесомость", "Психология");
            while (rs.next()) {
                System.out.printf("%-5d %-15s %-12s %-12s %-12s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("centrifuge") != null ? rs.getString("centrifuge") : "—",
                        rs.getString("nevesomost") != null ? rs.getString("nevesomost") : "—",
                        rs.getString("psychology") != null ? rs.getString("psychology") : "—");
            }
        }
    }

    public void fullRaceInfo() throws SQLException {
        System.out.println("\n=== Полная информация о рейсах ===");
        String sql = """
                SELECT r.id, r.direction, s.name as ship_name, s.type_ship, c.crew_name,
                       ct.class as capsule_class, sc.quantity as capsule_quantity
                FROM cosmos.race r
                JOIN cosmos.ship s ON r.ship_id = s.id
                JOIN cosmos.crew c ON s.crew_id = c.id
                JOIN cosmos.ship_capsule sc ON s.id = sc.ship_id
                JOIN cosmos.capsule_type ct ON sc.capsule_type_id = ct.id
                ORDER BY r.id, ct.class
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-15s %-15s %-15s %-15s %-10s %-8s%n",
                    "ID", "Направление", "Корабль", "Тип", "Команда", "Капсула", "Кол-во");
            while (rs.next()) {
                System.out.printf("%-5d %-15s %-15s %-15s %-15s %-10s %-8d%n",
                        rs.getInt("id"),
                        rs.getString("direction"),
                        rs.getString("ship_name"),
                        rs.getString("type_ship"),
                        rs.getString("crew_name"),
                        rs.getString("capsule_class"),
                        rs.getInt("capsule_quantity"));
            }
        }
    }

    public void yngaWorkers() throws SQLException {
        System.out.println("\n=== Сотрудники ранга YNGA ===");
        String sql = """
                SELECT id, first_name, last_name, number_phone, rank
                FROM cosmos.worker
                WHERE rank = 'YNGA'
                ORDER BY id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Имя", "Телефон", "Ранг");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-15s %-10s%n",
                        rs.getInt("id"),
                        rs.getString("first_name") + " " + rs.getString("last_name"),
                        rs.getString("number_phone"),
                        rs.getString("rank"));
            }
        }
    }

    public void luggageStatistics() throws SQLException {
        System.out.println("\n=== Статистика по багажу ===");
        String sql = """
                SELECT 
                    COUNT(*) as total_bags,
                    ROUND(AVG(mass), 2) as avg_mass,
                    MIN(mass) as min_mass,
                    MAX(mass) as max_mass,
                    COUNT(food) as has_food
                FROM cosmos.luggage
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Всего багажа: %d%n", rs.getInt("total_bags"));
                System.out.printf("Средняя масса: %.2f кг%n", rs.getDouble("avg_mass"));
                System.out.printf("Мин. масса: %.2f кг%n", rs.getDouble("min_mass"));
                System.out.printf("Макс. масса: %.2f кг%n", rs.getDouble("max_mass"));
                System.out.printf("С указанием еды: %d%n", rs.getInt("has_food"));
            }
        }
    }

    public void shipCapsuleSummary() throws SQLException {
        System.out.println("\n=== Состав капсул на кораблях ===");
        String sql = """
                SELECT s.name, ct.class, sc.quantity
                FROM cosmos.ship s
                JOIN cosmos.ship_capsule sc ON s.id = sc.ship_id
                JOIN cosmos.capsule_type ct ON sc.capsule_type_id = ct.id
                ORDER BY s.name, ct.class
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s %-12s %-8s%n", "Корабль", "Тип капсулы", "Кол-во");
            while (rs.next()) {
                System.out.printf("%-20s %-12s %-8d%n",
                        rs.getString("name"),
                        rs.getString("class"),
                        rs.getInt("quantity"));
            }
        }
    }

    public void runAllQueries() throws SQLException {
        ticketsByDirection();
        shipsWithCrew();
        racesWithTicketCount();
        clientsWithTestResults();
        fullRaceInfo();
        yngaWorkers();
        luggageStatistics();
        shipCapsuleSummary();
    }
}