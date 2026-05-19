package com.cosmos;

import com.cosmos.db.ConnectionManager;
import com.cosmos.db.SchemaInitializer;
import com.cosmos.service.BusinessQueryService;
import com.cosmos.service.CrudDemoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== JDBC Cosmos Demo ===");
        System.out.println("=== Космический туризм ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("База данных готова\n");
        } catch (SQLException e) {
            System.err.println("Ошибка: " + e.getMessage());
            return;
        }

        CrudDemoService crud = new CrudDemoService();
        BusinessQueryService queries = new BusinessQueryService();
        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("\nМеню:");
            System.out.println("1 - CRUD операции");
            System.out.println("2 - Бизнес-запросы");
            System.out.println("3 - Всё сразу");
            System.out.println("0 - Выход");
            System.out.print("Выберите: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        crudMenu(scanner, crud);
                        break;
                    case "2":
                        queryMenu(scanner, queries);
                        break;
                    case "3":
                        System.out.println("\n=== Запуск всех CRUD ===");
                        crud.runAllDemos();
                        System.out.println("\n=== Запуск всех запросов ===");
                        queries.runAllQueries();
                        break;
                    case "0":
                        exit = true;
                        break;
                    default:
                        System.out.println("Неверный ввод");
                }
            } catch (SQLException e) {
                System.err.println("SQL ошибка: " + e.getMessage());
            }
        }

        ConnectionManager.close();
        scanner.close();
        System.out.println("Программа завершена");
    }

    private static void crudMenu(Scanner scanner, CrudDemoService crud) throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- CRUD MENU ---");
            System.out.println("1 - CREATE (создать корабль + капсулы)");
            System.out.println("2 - READ (показать всё)");
            System.out.println("3 - UPDATE (обновить сотрудника)");
            System.out.println("4 - DELETE (удалить временного сотрудника)");
            System.out.println("5 - BATCH INSERT (корабль + капсулы)");
            System.out.println("6 - TRANSACTION (покупка билета)");
            System.out.println("7 - DELETE TICKET (показать удаление билета)");
            System.out.println("8 - ВСЁ CRUD");
            System.out.println("0 - Назад");
            System.out.print("Выберите: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    crud.demoCreate();
                    break;
                case "2":
                    crud.demoRead();
                    break;
                case "3":
                    crud.demoUpdate();
                    break;
                case "4":
                    crud.demoDelete();
                    break;
                case "5":
                    crud.demoBatchInsertForShip();
                    break;
                case "6":
                    crud.demoTransaction();
                    break;
                case "7":
                    crud.demoDeleteTicket();
                    break;
                case "8":
                    crud.runAllDemos();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Неверный ввод");
            }
        }
    }

    private static void queryMenu(Scanner scanner, BusinessQueryService queries) throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- БИЗНЕС-ЗАПРОСЫ ---");
            System.out.println("1 - Билеты по направлениям");
            System.out.println("2 - Корабли и экипажи");
            System.out.println("3 - Рейсы с количеством билетов");
            System.out.println("4 - Клиенты и результаты тестов");
            System.out.println("5 - Полная информация о рейсах");
            System.out.println("6 - Сотрудники ранга YNGA");
            System.out.println("7 - Статистика по багажу");
            System.out.println("8 - Состав капсул на кораблях");
            System.out.println("9 - ВСЁ ЗАПРОСЫ");
            System.out.println("0 - Назад");
            System.out.print("Выберите: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    queries.ticketsByDirection();
                    break;
                case "2":
                    queries.shipsWithCrew();
                    break;
                case "3":
                    queries.racesWithTicketCount();
                    break;
                case "4":
                    queries.clientsWithTestResults();
                    break;
                case "5":
                    queries.fullRaceInfo();
                    break;
                case "6":
                    queries.yngaWorkers();
                    break;
                case "7":
                    queries.luggageStatistics();
                    break;
                case "8":
                    queries.shipCapsuleSummary();
                    break;
                case "9":
                    queries.runAllQueries();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Неверный ввод");
            }
        }
    }
}