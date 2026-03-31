package org.example.td5.repository;

import org.example.td5.entity.Dish;
import org.example.td5.entity.Ingredient;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DishRepository {

    private final DataSource dataSource;

    public DishRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Dish> findAll() {
        String sql = "SELECT id, name, selling_price FROM dish";
        List<Dish> dishes = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Dish dish = new Dish();
                dish.setId(rs.getInt("id"));
                dish.setName(rs.getString("name"));
                dish.setSellingPrice(rs.getDouble("selling_price"));
                dishes.add(dish);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des plats", e);
        }
        for (Dish dish : dishes) {
            dish.setIngredients(findIngredientsByDishId(dish.getId()));
        }
        return dishes;
    }

    public Optional<Dish> findById(int id) {
        String sql = "SELECT id, name, selling_price FROM dish WHERE id = ?";
        Dish dish = null;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    dish = new Dish();
                    dish.setId(rs.getInt("id"));
                    dish.setName(rs.getString("name"));
                    dish.setSellingPrice(rs.getDouble("selling_price"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du plat id=" + id, e);
        }
        if (dish != null) {
            dish.setIngredients(findIngredientsByDishId(dish.getId()));
            return Optional.of(dish);
        }
        return Optional.empty();
    }

    private List<Ingredient> findIngredientsByDishId(int dishId) {
        String sql = """
            SELECT i.id, i.name, i.category, i.price
            FROM ingredient i
            JOIN dish_ingredient di ON i.id = di.ingredient_id
            WHERE di.dish_id = ?
            """;
        List<Ingredient> ingredients = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, dishId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ingredient ing = new Ingredient();
                    ing.setId(rs.getInt("id"));
                    ing.setName(rs.getString("name"));
                    ing.setCategory(rs.getString("category"));
                    ing.setPrice(rs.getDouble("price"));
                    ingredients.add(ing);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ingrédients du plat id=" + dishId, e);
        }
        return ingredients;
    }

    public List<Ingredient> findIngredientsByDishIdWithFilters(int dishId, String ingredientName, Double priceAround) {
        StringBuilder sql = new StringBuilder("""
            SELECT i.id, i.name, i.category, i.price
            FROM ingredient i
            JOIN dish_ingredient di ON i.id = di.ingredient_id
            WHERE di.dish_id = ?
        """);

        List<Object> params = new ArrayList<>();
        params.add(dishId);

        if (ingredientName != null && !ingredientName.isBlank()) {
            sql.append(" AND LOWER(i.name) LIKE LOWER(?)");
            params.add("%" + ingredientName + "%");
        }
        if (priceAround != null) {
            sql.append(" AND i.price BETWEEN ? AND ?");
            params.add(priceAround - 50);
            params.add(priceAround + 50);
        }

        List<Ingredient> ingredients = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ingredient ing = new Ingredient();
                    ing.setId(rs.getInt("id"));
                    ing.setName(rs.getString("name"));
                    ing.setCategory(rs.getString("category"));
                    ing.setPrice(rs.getDouble("price"));
                    ingredients.add(ing);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche des ingrédients avec filtres", e);
        }
        return ingredients;
    }

    public void updateIngredients(int dishId, List<Integer> ingredientIds) {
        String deleteSql = "DELETE FROM dish_ingredient WHERE dish_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
            deleteStmt.setInt(1, dishId);
            deleteStmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression des anciens ingrédients du plat id=" + dishId, e);
        }

        String insertSql = "INSERT INTO dish_ingredient (dish_id, ingredient_id) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            for (Integer ingId : ingredientIds) {
                insertStmt.setInt(1, dishId);
                insertStmt.setInt(2, ingId);
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion des nouveaux ingrédients du plat id=" + dishId, e);
        }
    }
}