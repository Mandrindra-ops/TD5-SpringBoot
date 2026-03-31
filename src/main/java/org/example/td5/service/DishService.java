package org.example.td5.service;

import org.example.td5.entity.Dish;
import org.example.td5.entity.Ingredient;
import org.example.td5.repository.DishRepository;
import org.example.td5.repository.IngredientRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DishService {

    private final DishRepository dishRepository;
    private final IngredientRepository ingredientRepository;

    public DishService(DishRepository dishRepository, IngredientRepository ingredientRepository) {
        this.dishRepository = dishRepository;
        this.ingredientRepository = ingredientRepository;
    }

    public List<Dish> getAllDishes() {
        return dishRepository.findAll();
    }

    public Optional<Dish> getDishById(int id) {
        return dishRepository.findById(id);
    }

    public void updateDishIngredients(int dishId, List<Integer> ingredientIds) {
        List<Integer> validIds = ingredientIds.stream()
                .filter(id -> ingredientRepository.findById(id).isPresent())
                .collect(Collectors.toList());
        dishRepository.updateIngredients(dishId, validIds);
    }

    public List<Ingredient> getFilteredIngredients(int dishId, String ingredientName, Double priceAround) {
        return dishRepository.findIngredientsByDishIdWithFilters(dishId, ingredientName, priceAround);
    }
}