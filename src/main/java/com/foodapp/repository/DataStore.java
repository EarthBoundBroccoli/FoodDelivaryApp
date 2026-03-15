package com.foodapp.repository;

import com.foodapp.models.Restaurant;
import java.util.List;

public class DataStore {
    private RestaurantRepository repo = new RestaurantRepository();
    private List<Restaurant> restaurants;

    public DataStore() {
        this.restaurants = repo.loadRestaurants();
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurants;
    }

    // Call this whenever a restaurant admin updates stock!
    public void persist() {
        repo.saveAll(restaurants);
    }
}