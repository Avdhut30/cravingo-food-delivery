package com.ait.app.controller;

import com.ait.app.entity.*;
import com.ait.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/owner/menu")
@RequiredArgsConstructor
public class OwnerMenuController {
    private final RestaurantRepository restaurants;
    private final FooditemRepo foods;
    public record DishRequest(String foodname, String description, BigDecimal price, String foodtype, String cuisine, Boolean available) {}
    public record RestaurantStatus(Boolean open) {}
    public record Dish(int foodid, String foodname, String description, double price, String foodtype, String cuisine, boolean available) {}
    private Restaurant restaurant(Principal principal) {
        var matches = restaurants.findAll().stream().filter(r -> principal.getName().equalsIgnoreCase(r.getEmail())).toList();
        if (matches.size() != 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "Your account must be linked to one restaurant before managing its menu. Contact an administrator.");
        return matches.get(0);
    }
    private Dish row(FoodItem food) { return new Dish(food.getFoodid(), food.getFoodname(), food.getDescription(), food.getPrice(), food.getFoodtype(), food.getCuisine(), food.isAvailable()); }
    private String text(String value, String label, int max) {
        if (value == null || value.isBlank() || value.trim().length() > max) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " is required and must be at most " + max + " characters");
        return value.trim();
    }
    private Dish save(Restaurant restaurant, FoodItem food, DishRequest request) {
        if (request == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dish details are required");
        String name = text(request.foodname(), "Dish name", 120);
        String description = text(request.description(), "Description", 255);
        String cuisine = text(request.cuisine(), "Cuisine", 80);
        if (!Set.of("VEG", "NON_VEG").contains(request.foodtype() == null ? "" : request.foodtype())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose vegetarian or non-vegetarian");
        if (request.price() == null || request.price().signum() <= 0 || request.price().compareTo(new BigDecimal("100000")) > 0 || request.price().stripTrailingZeros().scale() > 2) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be between INR 0.01 and 100000, with at most two decimal places");
        if (request.available() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose dish availability");
        if (foods.findByRestaurantIdOrderByFoodidAsc(restaurant.getId()).stream().anyMatch(item -> item.getFoodid() != food.getFoodid() && name.equalsIgnoreCase(item.getFoodname()))) throw new ResponseStatusException(HttpStatus.CONFLICT, "A dish with this name already exists in your menu. Edit that dish instead.");
        food.setRestaurant(restaurant); food.setFoodname(name); food.setDescription(description); food.setPrice(request.price().doubleValue());
        food.setFoodtype(request.foodtype()); food.setCuisine(cuisine); food.setAvailable(request.available());
        return row(foods.save(food));
    }
    @GetMapping
    @Transactional(readOnly = true)
    public Map<String,Object> list(Principal principal) {
        Restaurant restaurant = restaurant(principal);
        return Map.of("restaurantId",restaurant.getId(),"restaurantName",restaurant.getName(),"open",restaurant.isOpen(),"items",foods.findByRestaurantIdOrderByFoodidAsc(restaurant.getId()).stream().map(this::row).toList());
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Dish create(@RequestBody DishRequest request, Principal principal) { return save(restaurant(principal),new FoodItem(),request); }
    @PutMapping("/status")
    @Transactional
    public Map<String,Object> status(@RequestBody RestaurantStatus request, Principal principal) {
        Restaurant restaurant = restaurant(principal);
        if (request == null || request.open() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose whether your restaurant is open");
        if (request.open() && foods.findByRestaurantIdOrderByFoodidAsc(restaurant.getId()).stream().noneMatch(FoodItem::isAvailable)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Add at least one available dish before opening your restaurant");
        restaurant.setOpen(request.open()); restaurants.save(restaurant);
        return Map.of("open",restaurant.isOpen());
    }
    @PutMapping("/{id}")
    @Transactional
    public Dish update(@PathVariable int id, @RequestBody DishRequest request, Principal principal) {
        Restaurant restaurant = restaurant(principal);
        FoodItem food = foods.findById(id).filter(item -> item.getRestaurant().getId().equals(restaurant.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Dish not found in your restaurant"));
        return save(restaurant,food,request);
    }
}
