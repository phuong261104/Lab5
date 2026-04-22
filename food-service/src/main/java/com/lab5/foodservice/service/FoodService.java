package com.lab5.foodservice.service;

import com.lab5.foodservice.entity.Food;
import com.lab5.foodservice.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final FoodRepository foodRepository;

    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    public Food getFoodById(Long id) {
        return foodRepository.findById(id).orElseThrow(() -> new RuntimeException("Food not found"));
    }

    public Food createFood(Food food) {
        return foodRepository.save(food);
    }

    public Food updateFood(Long id, Food foodDetails) {
        Food food = getFoodById(id);
        food.setName(foodDetails.getName());
        food.setPrice(foodDetails.getPrice());
        food.setDescription(foodDetails.getDescription());
        return foodRepository.save(food);
    }

    public void deleteFood(Long id) {
        foodRepository.deleteById(id);
    }
}
