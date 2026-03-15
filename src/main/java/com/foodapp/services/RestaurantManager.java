package com.foodapp.services;

import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import java.util.UUID;

public class RestaurantManager {
    private DataStore db;

    public RestaurantManager(DataStore db) {
        this.db = db;
    }

    public void registerNewRestaurant(String name, String address) {
        Restaurant r = new Restaurant(name, address);
        db.getAllRestaurants().add(r);
        db.persist(); // Save to restaurants.txt immediately
        System.out.println("Restaurant '" + name + "' registered successfully!");
    }
}