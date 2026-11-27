package ru.edu.pr06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is null");
        }
        if (items.putIfAbsent(item.getCode(), item) != null) {
            throw new IllegalArgumentException("code already exists");
        }
    }

    public void receive(String code, int q) {
        StockItem item = requireItem(code);
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    public void issue(String code, int q) {
        StockItem item = requireItem(code);
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        int issued = Math.min(q, item.getQuantity());
        if (issued > 0) {
            item.decrease(issued);
        }
        movements.add(new StockMovement(code, MovementType.ISSUE, issued, q - issued));
    }

    private StockItem requireItem(String code) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found");
        }
        return item;
    }

    public List<StockItem> findByCategory(Category category) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return result;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category category = item.getCategory();
            totals.put(category, Math.addExact(totals.getOrDefault(category, 0), item.getQuantity()));
        }
        return totals;
    }

    public int itemsCount() { return items.size(); }
    public int movementsCount() { return movements.size(); }
    public List<StockMovement> getMovements() { return List.copyOf(movements); }

    public static int addShortfallAmount(Warehouse wh) {
        int total = 0;
        for (StockMovement movement : wh.movements) {
            total = Math.addExact(total, movement.shortfall());
        }
        return total;
    }
}
