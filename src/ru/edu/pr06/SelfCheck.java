package ru.edu.pr06;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import java.util.Map;

public class SelfCheck {
    private static final String[] CHECK_NAMES = {
        "Конструктор: корректный остаток",
        "Конструктор: отрицательный остаток",
        "Приход в карточку",
        "Приход нулевого количества",
        "Уменьшение остатка",
        "Прямое уменьшение сверх остатка",
        "Добавление позиции",
        "Дубликат кода",
        "Добавление null",
        "Приход на склад",
        "Приход по неизвестному коду",
        "Полная выдача со склада",
        "Выдача сверх остатка с учётом варианта",
        "Выдача по неизвестному коду",
        "Поиск по категории",
        "Категория без позиций",
        "Изменение списка результатов",
        "Сводка по трём категориям",
        "26А: частичная выдача",
        "26А: выдача при нулевом остатке",
        "26Б: сумма недостач двух операций",
        "26Б: приход и полная выдача без недостачи",
    };

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        if (args.length != 0 && !(args.length == 1 && args[0].equals("--data"))) {
            throw new IllegalArgumentException("Usage: SelfCheck [--data | --interactive]");
        }

        int failed = 0;
        if (args.length == 0) {
            for (int i = 0; i < CHECK_NAMES.length; i++) {
                final int id = i + 1;
                try {
                    runCheck(id);
                    System.out.printf("PASS %02d %s%n", id, CHECK_NAMES[i]);
                } catch (RuntimeException | AssertionError e) {
                    System.out.printf("FAIL %02d %s: %s%n", id, CHECK_NAMES[i], e.getMessage());
                    failed++;
                }
            }
            System.out.printf("Unit: %d/%d PASS%n", CHECK_NAMES.length - failed, CHECK_NAMES.length);
        }
        failed += runData();
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runCheck(int id) {
        Warehouse wh = new Warehouse();
        StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
        wh.addItem(item);
        switch (id) {
            // Конструктор: корректный остаток
            case 1 -> {
                check(item.getQuantity() == 12);
            }
            // Конструктор: отрицательный остаток
            case 2 -> {
                try {
                    new StockItem("X", "Y", Category.COMPUTER, -1);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("quantity must be >= 0".equals(e.getMessage()));
                }
            }
            // Приход в карточку
            case 3 -> {
                item.increase(5);
                check(item.getQuantity() == 17);
            }
            // Приход нулевого количества
            case 4 -> {
                try {
                    item.increase(0);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("q must be > 0".equals(e.getMessage()));
                }
            }
            // Уменьшение остатка
            case 5 -> {
                item.decrease(5);
                check(item.getQuantity() == 7);
            }
            // Прямое уменьшение сверх остатка
            case 6 -> {
                try {
                    item.decrease(13);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("quantity cannot become negative".equals(e.getMessage()));
                }
            }
            // Добавление позиции
            case 7 -> {
                check(wh.itemsCount() == 1);
            }
            // Дубликат кода
            case 8 -> {
                try {
                    wh.addItem(item);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("code already exists".equals(e.getMessage()));
                }
            }
            // Добавление null
            case 9 -> {
                try {
                    wh.addItem(null);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("item is null".equals(e.getMessage()));
                }
            }
            // Приход на склад
            case 10 -> {
                wh.receive("NB-01", 5);
                check(item.getQuantity() == 17 && wh.getMovements().equals(List.of(new StockMovement("NB-01", MovementType.RECEIVE, 5))));
            }
            // Приход по неизвестному коду
            case 11 -> {
                try {
                    wh.receive("XX-99", 5);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("code not found".equals(e.getMessage()));
                }
            }
            // Полная выдача со склада
            case 12 -> {
                wh.issue("NB-01", 3);
                check(item.getQuantity() == 9 && wh.getMovements().equals(List.of(new StockMovement("NB-01", MovementType.ISSUE, 3))));
            }
            // Выдача сверх остатка с учётом варианта
            case 13 -> {
                wh.issue("NB-01", 100);
                check(item.getQuantity() == 0 && wh.getMovements().equals(List.of(new StockMovement("NB-01", MovementType.ISSUE, 12, 88))));
            }
            // Выдача по неизвестному коду
            case 14 -> {
                try {
                    wh.issue("XX-99", 3);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("code not found".equals(e.getMessage()));
                }
            }
            // Поиск по категории
            case 15 -> {
                wh.addItem(new StockItem("NB-02", "Laptop", Category.COMPUTER, 3));
                check(wh.findByCategory(Category.COMPUTER).size() == 2);
            }
            // Категория без позиций
            case 16 -> {
                check(wh.findByCategory(Category.NETWORK).isEmpty());
            }
            // Изменение списка результатов
            case 17 -> {
                wh.findByCategory(Category.COMPUTER).clear();
                check(wh.itemsCount() == 1);
            }
            // Сводка по трём категориям
            case 18 -> {
                wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
                wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));
                check(wh.totalsByCategory().equals(Map.of(Category.COMPUTER, 12, Category.DISPLAY, 7, Category.PERIPHERAL, 20)));
            }
            // 26А: частичная выдача
            case 19 -> {
                wh.issue("NB-01", 15);
                check(item.getQuantity() == 0 && wh.getMovements().getFirst().equals(new StockMovement("NB-01", MovementType.ISSUE, 12, 3)));
            }
            // 26А: выдача при нулевом остатке
            case 20 -> {
                wh.issue("NB-01", 12);
                wh.issue("NB-01", 4);
                check(item.getQuantity() == 0 && wh.getMovements().getLast().equals(new StockMovement("NB-01", MovementType.ISSUE, 0, 4)));
            }
            // 26Б: сумма недостач двух операций
            case 21 -> {
                wh.issue("NB-01", 15);
                wh.issue("NB-01", 4);
                check(Warehouse.addShortfallAmount(wh) == 7);
            }
            // 26Б: приход и полная выдача без недостачи
            case 22 -> {
                wh.receive("NB-01", 5);
                wh.issue("NB-01", 17);
                check(Warehouse.addShortfallAmount(wh) == 0);
            }
            default -> throw new AssertionError("unknown check " + id);
        }
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("unexpected result");
        }
    }


    private static int runData() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("data", "sample.csv"), StandardCharsets.UTF_8);
        Warehouse wh = new Warehouse();
        int cases = 0;
        int failed = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.stripLeading().startsWith("#")) {
                continue;
            }
            cases++;
            String[] fields = line.split(";", -1);
            try {
                checkData(wh, fields);
                System.out.println("PASS data/" + cases);
            } catch (RuntimeException | AssertionError e) {
                failed++;
                System.out.printf("FAIL data/%d (line %d): %s%n", cases, i + 1, e.getMessage());
            }
        }
        System.out.printf("CSV: %d/%d PASS%n", cases - failed, cases);
        return failed;
    }

    private static void checkData(Warehouse wh, String[] fields) {
        if (fields.length < 4 || fields.length > 6) {
            throw new IllegalArgumentException("expected 4 to 6 columns");
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                throw new IllegalArgumentException("surrounding whitespace");
            }
        }
        String expected = fields.length >= 5 && !fields[4].isEmpty()
                ? fields[4] : "OK:qty=" + fields[3];
        String actual;
        try {
            StockItem item = new StockItem(fields[0], fields[1], category(fields[2]), quantity(fields[3]));
            wh.addItem(item);
            actual = "OK:qty=" + item.getQuantity();
            if (fields.length == 6 && !fields[5].isEmpty()) {
                wh.issue(item.getCode(), quantity(fields[5]));
                StockMovement issued = wh.getMovements().getLast();
                actual = "OK:qty=%d,issued=%d,shortfall=%d".formatted(
                        item.getQuantity(), issued.quantity(), issued.shortfall());
            }
        } catch (IllegalArgumentException e) {
            actual = "SKIP:" + e.getMessage();
        }
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + ", got " + actual);
        }
    }

    private static Category category(String value) {
        try {
            return Category.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("category not found");
        }
    }

    private static int quantity(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("quantity not a number");
        }
    }

    private static void interactive() {
        Warehouse wh = new Warehouse();
        Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("Команды: add <код> <имя> <категория> <кол-во>, receive <код> <кол-во>,");
        System.out.println("issue <код> <кол-во>, find <категория>, totals, shortfall, exit");
        while (input.hasNextLine()) {
            String line = input.nextLine().strip();
            if (line.equals("exit")) {
                return;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] fields = line.split("\\s+");
            try {
                switch (fields[0]) {
                    case "add" -> {
                        requireArgs(fields, 5);
                        wh.addItem(new StockItem(fields[1], fields[2], category(fields[3]), quantity(fields[4])));
                        System.out.println("Позиция добавлена");
                    }
                    case "receive" -> {
                        requireArgs(fields, 3);
                        wh.receive(fields[1], quantity(fields[2]));
                        System.out.println("Приход записан");
                    }
                    case "issue" -> {
                        requireArgs(fields, 3);
                        wh.issue(fields[1], quantity(fields[2]));
                        StockMovement movement = wh.getMovements().getLast();
                        System.out.printf("Выдано %d, недостача %d%n", movement.quantity(), movement.shortfall());
                    }
                    case "find" -> {
                        requireArgs(fields, 2);
                        System.out.println(wh.findByCategory(category(fields[1])));
                    }
                    case "totals" -> {
                        requireArgs(fields, 1);
                        System.out.println(wh.totalsByCategory());
                    }
                    case "shortfall" -> {
                        requireArgs(fields, 1);
                        System.out.println("Общая недостача: " + Warehouse.addShortfallAmount(wh));
                    }
                    default -> System.out.println("Неизвестная команда");
                }
            } catch (IllegalArgumentException | ArithmeticException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void requireArgs(String[] fields, int size) {
        if (fields.length != size) {
            throw new IllegalArgumentException("неверное число аргументов");
        }
    }
}
