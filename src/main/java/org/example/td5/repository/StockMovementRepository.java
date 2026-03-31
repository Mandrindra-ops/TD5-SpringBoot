package org.example.td5.repository;

import org.example.td5.entity.StockMovement;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class StockMovementRepository {

    private final DataSource dataSource;

    public StockMovementRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<StockMovement> findByIngredientIdAndDate(int ingredientId, Instant upToDate) {
        String sql = """
            SELECT id, ingredient_id, quantity, unit, movement_date, movement_type
            FROM stock_movement
            WHERE ingredient_id = ? AND movement_date <= ?
            ORDER BY movement_date
            """;

        List<StockMovement> movements = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ingredientId);
            ps.setTimestamp(2, Timestamp.from(upToDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StockMovement sm = new StockMovement();
                    sm.setId(rs.getInt("id"));
                    sm.setIngredientId(rs.getInt("ingredient_id"));
                    sm.setQuantity(rs.getDouble("quantity"));
                    sm.setUnit(rs.getString("unit"));
                    sm.setMovementDate(rs.getTimestamp("movement_date").toInstant());
                    sm.setMovementType(rs.getString("movement_type"));
                    movements.add(sm);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des mouvements de stock", e);
        }

        return movements;
    }
}