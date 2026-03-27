package org.example.td5.repository;

import org.example.td5.entity.StockMovement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository
public class StockMovementRepository {

    private final JdbcTemplate jdbcTemplate;

    public StockMovementRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<StockMovement> findByIngredientIdAndDate(int ingredientId, Instant upToDate) {
        String sql = """
            SELECT id, ingredient_id, quantity, unit, movement_date, movement_type
            FROM stock_movement
            WHERE ingredient_id = ? AND movement_date <= ?
            ORDER BY movement_date
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StockMovement sm = new StockMovement();
            sm.setId(rs.getInt("id"));
            sm.setIngredientId(rs.getInt("ingredient_id"));
            sm.setQuantity(rs.getDouble("quantity"));
            sm.setUnit(rs.getString("unit"));
            sm.setMovementDate(rs.getTimestamp("movement_date").toInstant());
            sm.setMovementType(rs.getString("movement_type"));
            return sm;
        }, ingredientId, upToDate);
    }
}