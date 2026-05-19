package com.cosmos.service;

import com.cosmos.dao.*;
import com.cosmos.db.ConnectionManager;
import com.cosmos.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class CrudDemoService {

    private final WorkerDao workerDao = new WorkerDao();
    private final CrewDao crewDao = new CrewDao();
    private final CapsuleTypeDao capsuleTypeDao = new CapsuleTypeDao();
    private final ShipDao shipDao = new ShipDao();
    private final ShipCapsuleDao shipCapsuleDao = new ShipCapsuleDao();
    private final RaceDao raceDao = new RaceDao();
    private final ResultDao resultDao = new ResultDao();
    private final LuggageDao luggageDao = new LuggageDao();
    private final ClientDao clientDao = new ClientDao();
    private final TicketDao ticketDao = new TicketDao();

    public void demoCreate() throws SQLException {
        System.out.println("\n=== CREATE — Создание корабля с капсулами ===");

        CapsuleType economy = capsuleTypeDao.findByClass("economy")
                .orElseThrow(() -> new SQLException("Тип economy не найден"));
        CapsuleType luxe = capsuleTypeDao.findByClass("luxe")
                .orElseThrow(() -> new SQLException("Тип luxe не найден"));

        Crew newCrew = new Crew("crew_" + System.currentTimeMillis());
        int crewId = crewDao.insert(newCrew);
        System.out.printf("Создана команда: id=%d, название='%s'%n", crewId, newCrew.getCrewName());

        Ship newShip = new Ship("Ship_" + System.currentTimeMillis(), "Frigate", crewId);
        int shipId = shipDao.insert(newShip);
        System.out.printf("Создан корабль: id=%d, name='%s'%n", shipId, newShip.getName());

        ShipCapsule scEconomy = new ShipCapsule(shipId, economy.getId(), 10);
        ShipCapsule scLuxe = new ShipCapsule(shipId, luxe.getId(), 5);
        shipCapsuleDao.insert(scEconomy);
        shipCapsuleDao.insert(scLuxe);
        System.out.printf("Добавлено капсул: economy=10, luxe=5%n");

        System.out.println("=== CREATE завершён ===\n");
    }

    public void demoRead() throws SQLException {
        System.out.println("\n=== READ — Чтение данных ===");

        System.out.println("\n--- Все сотрудники ---");
        System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Имя", "Телефон", "Ранг");
        for (Worker w : workerDao.findAll()) {
            System.out.printf("%-5d %-20s %-15s %-10s%n",
                    w.getId(), w.getFullName(), w.getPhone(), w.getRank());
        }

        System.out.println("\n--- Все команды с сотрудниками ---");
        for (Crew c : crewDao.findAllWithWorkers()) {
            System.out.printf("Команда: %s (id=%d)%n", c.getCrewName(), c.getId());
            if (c.getWorkers() != null && !c.getWorkers().isEmpty()) {
                for (Worker w : c.getWorkers()) {
                    System.out.printf("  - %s %s%n", w.getFirstName(), w.getLastName());
                }
            } else {
                System.out.printf("  - (нет сотрудников)%n");
            }
        }

        System.out.println("\n--- Все корабли с капсулами ---");
        for (Ship s : shipDao.findAllWithDetails()) {
            System.out.printf("Корабль: %s (тип: %s)%n", s.getName(), s.getTypeShip());
            if (s.getCapsules() != null && !s.getCapsules().isEmpty()) {
                for (ShipCapsule sc : s.getCapsules()) {
                    capsuleTypeDao.findById(sc.getCapsuleTypeId()).ifPresent(ct -> {
                        System.out.printf("  - %s: %d шт.%n", ct.getCapsuleClass(), sc.getQuantity());
                    });
                }
            } else {
                System.out.printf("  - (нет капсул)%n");
            }
        }

        System.out.println("\n--- Все рейсы ---");
        System.out.printf("%-5s %-15s %-20s%n", "ID", "Направление", "Корабль");
        for (Race r : raceDao.findAllWithShip()) {
            String shipName = (r.getShip() != null) ? r.getShip().getName() : "—";
            System.out.printf("%-5d %-15s %-20s%n", r.getId(), r.getDirection(), shipName);
        }

        System.out.println("\n--- Все клиенты ---");
        System.out.printf("%-5s %-15s %-10s%n", "ID", "Имя", "Багаж ID");
        for (Client c : clientDao.findAll()) {
            System.out.printf("%-5d %-15s %-10d%n", c.getId(), c.getName(), c.getLuggageId());
        }

        System.out.println("\n--- Все билеты ---");
        System.out.printf("%-5s %-10s %-10s %-10s %-10s%n", "ID", "Клиент", "Рейс", "Тип капсулы", "Цена");
        for (Ticket t : ticketDao.findAll()) {
            System.out.printf("%-5d %-10d %-10d %-10s %-10.2f%n",
                    t.getId(), t.getClientId(), t.getRaceId(),
                    t.getCapsuleTypeId() != null ? t.getCapsuleTypeId() : "—",
                    t.getFinalPrice() != null ? t.getFinalPrice() : 0);
        }

        System.out.println("\n=== READ завершён ===\n");
    }

    public void demoUpdate() throws SQLException {
        System.out.println("\n=== UPDATE — Обновление данных ===");

        workerDao.findById(1).ifPresent(worker -> {
            String oldName = worker.getFirstName();
            worker.setFirstName("Обновлённый");
            try {
                boolean updated = workerDao.update(worker);
                System.out.printf("Обновлён сотрудник id=1: '%s' → '%s' (успех=%b)%n",
                        oldName, worker.getFirstName(), updated);
                worker.setFirstName(oldName);
                workerDao.update(worker);
            } catch (SQLException e) {
                System.out.println("Ошибка обновления: " + e.getMessage());
            }
        });

        System.out.println("=== UPDATE завершён ===\n");
    }

    public void demoDelete() throws SQLException {
        System.out.println("\n=== DELETE — Удаление данных ===");

        Worker tempWorker = new Worker("Временный", "Удаляемый", "+70000000000", "YNGA");
        int tempId = workerDao.insert(tempWorker);
        System.out.printf("Создан временный сотрудник id=%d%n", tempId);

        boolean deleted = workerDao.delete(tempId);
        System.out.printf("Удалён сотрудник id=%d (успех=%b)%n", tempId, deleted);

        System.out.println("=== DELETE завершён ===\n");
    }

    public void demoBatchInsertForShip() throws SQLException {
        System.out.println("\n=== BATCH INSERT — Создание корабля с капсулами ===");

        CapsuleType economy = capsuleTypeDao.findByClass("economy")
                .orElseThrow(() -> new SQLException("Тип economy не найден"));
        CapsuleType luxe = capsuleTypeDao.findByClass("luxe")
                .orElseThrow(() -> new SQLException("Тип luxe не найден"));

        Crew newCrew = new Crew("batch_crew_" + System.currentTimeMillis());
        int crewId = crewDao.insert(newCrew);
        System.out.printf("Создана команда: id=%d%n", crewId);

        Ship newShip = new Ship("BatchShip_" + System.currentTimeMillis(), "Frigate", crewId);
        int shipId = shipDao.insert(newShip);
        System.out.printf("Создан корабль: id=%d, name='%s'%n", shipId, newShip.getName());

        String sql = "INSERT INTO cosmos.ship_capsule (ship_id, capsule_type_id, quantity) VALUES (?, ?, ?)";

        long start = System.nanoTime();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            ps.setInt(1, shipId);
            ps.setInt(2, economy.getId());
            ps.setInt(3, 10);
            ps.addBatch();

            ps.setInt(1, shipId);
            ps.setInt(2, luxe.getId());
            ps.setInt(3, 5);
            ps.addBatch();

            int[] counts = ps.executeBatch();
            conn.commit();

            long elapsed = (System.nanoTime() - start) / 1_000_000;

            System.out.printf("Batch insert: вставлено %d записей за %d мс%n", counts.length, elapsed);

            List<ShipCapsule> capsules = shipCapsuleDao.findByShipId(shipId);
            System.out.println("\nКапсулы на корабле:");
            for (ShipCapsule sc : capsules) {
                capsuleTypeDao.findById(sc.getCapsuleTypeId()).ifPresent(ct -> {
                    System.out.printf("  - %s: %d шт.%n", ct.getCapsuleClass(), sc.getQuantity());
                });
            }
        }

        System.out.println("=== BATCH INSERT завершён ===\n");
    }

    public void demoTransaction() throws SQLException {
        System.out.println("\n=== TRANSACTION — Покупка билета с выбором капсулы ===");

        List<Client> clients = clientDao.findAll();
        List<Race> races = raceDao.findAll();

        if (clients.isEmpty() || races.isEmpty()) {
            System.out.println("Нет клиентов или рейсов");
            return;
        }

        int clientId = clients.get(0).getId();
        int raceId = races.get(0).getId();
        int economyTypeId = capsuleTypeDao.findByClass("economy").get().getId();

        int deleted = ticketDao.deleteByClientAndRace(clientId, raceId);
        if (deleted > 0) {
            System.out.printf("Удалено %d старых билетов%n", deleted);
        }

        System.out.printf("Клиент: %s (id=%d)%n", clients.get(0).getName(), clientId);
        System.out.printf("Рейс: %s (id=%d)%n", races.get(0).getDirection(), raceId);
        System.out.printf("Тип капсулы: economy (id=%d)%n", economyTypeId);

        try {
            int ticketId = ticketDao.purchaseTicket(clientId, raceId, economyTypeId);
            System.out.printf("Билет успешно создан! id=%d%n", ticketId);

            List<Ticket> tickets = ticketDao.findByClientId(clientId);
            System.out.printf("Всего билетов у клиента: %d%n", tickets.size());

        } catch (SQLException e) {
            System.out.printf("Ошибка: %s%n", e.getMessage());
        }

        System.out.println("=== TRANSACTION завершён ===\n");
    }

    public void demoDeleteTicket() throws SQLException {
        System.out.println("\n=== ДЕМОНСТРАЦИЯ УДАЛЕНИЯ БИЛЕТА ===\n");

        System.out.println("--- ТЕКУЩИЕ БИЛЕТЫ ---");
        List<Ticket> allTickets = ticketDao.findAll();
        if (allTickets.isEmpty()) {
            System.out.println("Нет билетов. Сначала выполните TRANSACTION");
            return;
        }

        for (Ticket t : allTickets) {
            System.out.printf("Билет id=%d, клиент=%d, рейс=%d, цена=%.2f%n",
                    t.getId(), t.getClientId(), t.getRaceId(), t.getFinalPrice());
        }

        Ticket ticketToDelete = allTickets.get(0);
        int ticketId = ticketToDelete.getId();

        System.out.printf("\n--- УДАЛЯЕМ БИЛЕТ id=%d ---%n", ticketId);

        boolean deleted = ticketDao.delete(ticketId);

        if (deleted) {
            System.out.printf("Билет id=%d УДАЛЁН!%n", ticketId);
        } else {
            System.out.printf("Ошибка при удалении%n");
        }

        System.out.println("\n--- БИЛЕТЫ ПОСЛЕ УДАЛЕНИЯ ---");
        List<Ticket> remainingTickets = ticketDao.findAll();
        if (remainingTickets.isEmpty()) {
            System.out.println("Билетов не осталось");
        } else {
            for (Ticket t : remainingTickets) {
                System.out.printf("  Билет id=%d, клиент=%d, рейс=%d%n",
                        t.getId(), t.getClientId(), t.getRaceId());
            }
        }

        System.out.println("\n=== УДАЛЕНИЕ ЗАВЕРШЕНО ===\n");
    }

    public void runAllDemos() throws SQLException {
        demoCreate();
        demoRead();
        demoUpdate();
        demoDelete();
        demoBatchInsertForShip();
        demoTransaction();
        demoDeleteTicket();
    }
}