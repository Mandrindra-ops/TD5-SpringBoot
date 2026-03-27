package org.example.td5.entity;

public class DishIngredient {
    private int dishId;
    private int ingredientId;

    public DishIngredient() {}
    public DishIngredient(int dishId, int ingredientId) {
        this.dishId = dishId;
        this.ingredientId = ingredientId;
    }

    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
}