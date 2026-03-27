package org.example.td5.service;

import org.example.td5.entity.StockMovement;
import org.example.td5.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StockService {

    private final StockMovementRepository stockMovementRepository;

    public StockService(StockMovementRepository stockMovementRepository) {
        this.stockMovementRepository = stockMovementRepository;
    }

    public Map<String, Object> getStockAt(int ingredientId, Instant at, String unit) {
        List<StockMovement> movements = stockMovementRepository.findByIngredientIdAndDate(ingredientId, at);
        double total = 0.0;
        for (StockMovement m : movements) {
            if (m.getUnit().equalsIgnoreCase(unit)) {
                if ("IN".equalsIgnoreCase(m.getMovementType())) {
                    total += m.getQuantity();
                } else if ("OUT".equalsIgnoreCase(m.getMovementType())) {
                    total -= m.getQuantity();
                }
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("unit", unit);
        result.put("value", total);
        return result;
    }
}