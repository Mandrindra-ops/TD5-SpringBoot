package org.example.td5.controller;

import org.example.td5.entity.Dish;
import org.example.td5.entity.Ingredient;
import org.example.td5.service.DishService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping
    public ResponseEntity<List<Dish>> getAllDishes() {
        return ResponseEntity.ok(dishService.getAllDishes());
    }

    @PutMapping("/{id}/ingredients")
    public ResponseEntity<?> updateDishIngredients(
            @PathVariable int id,
            @RequestBody(required = false) List<Integer> ingredientIds) {

        if (ingredientIds == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Le corps de la requête est obligatoire");
        }

        Optional<Dish> dish = dishService.getDishById(id);
        if (dish.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Dish.id=" + id + " is not found");
        }

        dishService.updateDishIngredients(id, ingredientIds);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/ingredients")
    public ResponseEntity<?> getDishIngredients(
            @PathVariable int id,
            @RequestParam(required = false) String ingredientName,
            @RequestParam(required = false) Double ingredientPriceAround) {

        Optional<Dish> dish = dishService.getDishById(id);
        if (dish.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Dish.id=" + id + " is not found");
        }

        List<Ingredient> ingredients = dishService.getFilteredIngredients(id, ingredientName, ingredientPriceAround);
        return ResponseEntity.ok(ingredients);
    }
}