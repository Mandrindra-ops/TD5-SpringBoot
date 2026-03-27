package org.example.td5.entity;

import java.time.Instant;

public class StockMovement {
    private int id;
    private int ingredientId;
    private double quantity;
    private String unit;
    private Instant movementDate;
    private String movementType;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Instant getMovementDate() { return movementDate; }
    public void setMovementDate(Instant movementDate) { this.movementDate = movementDate; }
    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }
}