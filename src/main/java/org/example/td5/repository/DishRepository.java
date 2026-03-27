package org.example.td5.repository;

import org.example.td5.entity.Dish;
import org.example.td5.entity.Ingredient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DishRepository {

    private final JdbcTemplate jdbcTemplate;

    public DishRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Dish> findAll() {
        String sql = "SELECT id, name, selling_price FROM dish";
        List<Dish> dishes = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Dish dish = new Dish();
            dish.setId(rs.getInt("id"));
            dish.setName(rs.getString("name"));
            dish.setSellingPrice(rs.getDouble("selling_price"));
            return dish;
        });
        for (Dish dish : dishes) {
            dish.setIngredients(findIngredientsByDishId(dish.getId()));
        }
        return dishes;
    }

    public Optional<Dish> findById(int id) {
        String sql = "SELECT id, name, selling_price FROM dish WHERE id = ?";
        List<Dish> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Dish dish = new Dish();
            dish.setId(rs.getInt("id"));
            dish.setName(rs.getString("name"));
            dish.setSellingPrice(rs.getDouble("selling_price"));
            return dish;
        }, id);
        if (results.isEmpty()) return Optional.empty();
        Dish dish = results.get(0);
        dish.setIngredients(findIngredientsByDishId(dish.getId()));
        return Optional.of(dish);
    }

    private List<Ingredient> findIngredientsByDishId(int dishId) {
        String sql = """
            SELECT i.id, i.name, i.category, i.price
            FROM ingredient i
            JOIN dish_ingredient di ON i.id = di.ingredient_id
            WHERE di.dish_id = ?
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Ingredient ing = new Ingredient();
            ing.setId(rs.getInt("id"));
            ing.setName(rs.getString("name"));
            ing.setCategory(rs.getString("category"));
            ing.setPrice(rs.getDouble("price"));
            return ing;
        }, dishId);
    }

    public void updateIngredients(int dishId, List<Integer> ingredientIds) {
        jdbcTemplate.update("DELETE FROM dish_ingredient WHERE dish_id = ?", dishId);
        for (Integer ingId : ingredientIds) {
            jdbcTemplate.update("INSERT INTO dish_ingredient (dish_id, ingredient_id) VALUES (?, ?)", dishId, ingId);
        }
    }
}