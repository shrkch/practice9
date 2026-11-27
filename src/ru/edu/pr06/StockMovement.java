package ru.edu.pr06;

public record StockMovement(String itemCode, MovementType type, int quantity, int shortfall) {
    public StockMovement(String itemCode, MovementType type, int quantity) {
        this(itemCode, type, quantity, 0);
    }
}
