package ru.edu.pr06;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("category is null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be >= 0");
        }
        this.code = code;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    public void increase(int q) {
        requirePositive(q);
        if (q > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("quantity overflow");
        }
        quantity += q;
    }

    public void decrease(int q) {
        requirePositive(q);
        if (q > quantity) {
            throw new IllegalArgumentException("quantity cannot become negative");
        }
        quantity -= q;
    }

    private static void requirePositive(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public int getQuantity() { return quantity; }

    @Override
    public boolean equals(Object other) {
        return other instanceof StockItem item && code.equals(item.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "%s %s %s qty=%d".formatted(code, name, category, quantity);
    }
}
