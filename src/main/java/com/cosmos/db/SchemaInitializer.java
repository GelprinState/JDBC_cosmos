package com.cosmos.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Инициализация схемы БД...");
        executeSqlFile("schema.sql");
        seedTestData();
        log.info("Схема БД создана и заполнена тестовыми данными");
    }

    private static void executeSqlFile(String fileName) throws SQLException {
        String sql;
        try (InputStream is = SchemaInitializer.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new RuntimeException("SQL-файл не найден: " + fileName);
            }
            sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения SQL-файла: " + fileName, e);
        }

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Выполнен SQL-файл: {}", fileName);
        }
    }

    private static void seedTestData() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                seedWorkers(conn);
                seedCrews(conn);
                seedWorkerCrew(conn);
                seedCapsuleTypes(conn);
                seedShips(conn);
                seedShipCapsules(conn);
                seedResults(conn);
                seedLuggage(conn);
                seedRaces(conn);
                seedClients(conn);
                seedTickets(conn);
                conn.commit();
                log.info("Тестовые данные загружены");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void seedWorkers(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.worker (first_name, last_name, number_phone, rank) VALUES (?, ?, ?, ?)";
        Object[][] workers = {
                {"Вадим", "Катастрофа", "+79532842313", "YNGA"},
                {"Максим", "Чернобыль", "+79532842313", "YNGA"},
                {"Игорь", "Котов", "+79002842313", "MICROBOSS"},
                {"Санал", "Владов", "+79532807413", "MEGABOSS"},
                {"Магомед", "Лебедь", "+79532807413", "YNGA"},
                {"Никита", "Корсар", "+79532857512", "YNGA"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] w : workers) {
                ps.setString(1, (String) w[0]);
                ps.setString(2, (String) w[1]);
                ps.setString(3, (String) w[2]);
                ps.setString(4, (String) w[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedCrews(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.crew (crew_name) VALUES (?)";
        String[] crews = {"sigma1", "sigma2", "sigma3", "sigma4", "sigma5"};
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String c : crews) {
                ps.setString(1, c);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedWorkerCrew(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.worker_crew (worker_id, crew_id) VALUES (?, ?)";
        int[][] links = {
                {1, 1}, {2, 1}, {3, 1},
                {4, 2},
                {5, 3}, {6, 3}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] l : links) {
                ps.setInt(1, l[0]);
                ps.setInt(2, l[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedCapsuleTypes(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.capsule_type (class, price) VALUES (?, ?)";
        Object[][] types = {
                {"economy", 200},
                {"luxe", 500}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : types) {
                ps.setString(1, (String) t[0]);
                ps.setBigDecimal(2, BigDecimal.valueOf((Integer) t[1]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedShips(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.ship (name, type_ship, crew_id) VALUES (?, ?, ?)";
        Object[][] ships = {
                {"Berkut", "Frigate", 1},
                {"Salut", "Cruiser", 2},
                {"Harti", "Destroyer", 3},
                {"Opium", "Battleship", 4},
                {"Cartsi", "Carrier", 5}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] s : ships) {
                ps.setString(1, (String) s[0]);
                ps.setString(2, (String) s[1]);
                ps.setInt(3, (Integer) s[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedShipCapsules(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.ship_capsule (ship_id, capsule_type_id, quantity) VALUES (?, ?, ?)";
        Object[][] capsules = {
                {1, 1, 10}, {1, 2, 5},
                {2, 1, 15}, {2, 2, 3},
                {3, 1, 8}, {3, 2, 2},
                {4, 1, 20}, {4, 2, 4},
                {5, 1, 12}, {5, 2, 6}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] c : capsules) {
                ps.setInt(1, (Integer) c[0]);
                ps.setInt(2, (Integer) c[1]);
                ps.setInt(3, (Integer) c[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedResults(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.results (stage, result) VALUES (?, ?)";
        Object[][] results = {
                {"centrifuge", "отлично"},
                {"nevesomost", "отлично"},
                {"psychology", "отлично"},
                {"centrifuge", "хорошо"},
                {"nevesomost", "хорошо"},
                {"psychology", "хорошо"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : results) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedLuggage(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.luggage (mass, food) VALUES (?, ?)";
        Object[][] luggage = {
                {43.2, "Суп"},
                {55.2, "Каша"},
                {10.7, "Геркулес"},
                {62.5, "Соевое мясо"},
                {77.7, "Кусочек торта"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] l : luggage) {
                ps.setBigDecimal(1, BigDecimal.valueOf((Double) l[0]));
                ps.setString(2, (String) l[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedRaces(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.race (ship_id, direction) VALUES (?, ?)";
        Object[][] races = {
                {1, "Mars"},
                {2, "Moon"},
                {3, "Earth Orbit"},
                {4, "Moon"},
                {5, "Mars"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : races) {
                ps.setInt(1, (Integer) r[0]);
                ps.setString(2, (String) r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedClients(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.clients (name, luggage_id, result_centrifuge, result_nevesomost, result_psychology) VALUES (?, ?, ?, ?, ?)";
        Object[][] clients = {
                {"Лиза", 1, 1, 2, 3},
                {"Лера", 2, 1, 2, 6},
                {"Семён", 3, 4, 5, 3},
                {"Егор", 4, 4, 2, 6},
                {"Степан", 5, 1, 5, 6}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] c : clients) {
                ps.setString(1, (String) c[0]);
                ps.setInt(2, (Integer) c[1]);
                ps.setInt(3, (Integer) c[2]);
                ps.setInt(4, (Integer) c[3]);
                ps.setInt(5, (Integer) c[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        String updateSql = "UPDATE cosmos.luggage SET client_id = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setInt(1, i);
                ps.setInt(2, i);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTickets(Connection conn) throws SQLException {
        String sql = "INSERT INTO cosmos.tickets (client_id, race_id, capsule_type_id, final_price) VALUES (?, ?, ?, ?)";

        int economyId = 1;
        int luxeId = 2;

        Object[][] tickets = {
                {1, 1, economyId, 200},
                {2, 2, economyId, 200},
                {3, 3, luxeId, 500},
                {4, 4, luxeId, 500},
                {5, 5, economyId, 200}
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : tickets) {
                ps.setInt(1, (Integer) t[0]);
                ps.setInt(2, (Integer) t[1]);
                ps.setInt(3, (Integer) t[2]);
                ps.setBigDecimal(4, BigDecimal.valueOf((Integer) t[3]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}