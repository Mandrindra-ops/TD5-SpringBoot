package org.example.td5.repository;

import org.example.td5.entity.Ingredient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class IngredientRepository {

    private final JdbcTemplate jdbcTemplate;

    public IngredientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Ingredient> findAll() {
        String sql = "SELECT id, name, category, price FROM ingredient";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Ingredient ing = new Ingredient();
            ing.setId(rs.getInt("id"));
            ing.setName(rs.getString("name"));
            ing.setCategory(rs.getString("category"));
            ing.setPrice(rs.getDouble("price"));
            return ing;
        });
    }

    public Optional<Ingredient> findById(int id) {
        String sql = "SELECT id, name, category, price FROM ingredient WHERE id = ?";
        List<Ingredient> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Ingredient ing = new Ingredient();
            ing.setId(rs.getInt("id"));
            ing.setName(rs.getString("name"));
            ing.setCategory(rs.getString("category"));
            ing.setPrice(rs.getDouble("price"));
            return ing;
        }, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
}