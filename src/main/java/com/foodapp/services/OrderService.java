package com.foodapp.services;

import com.foodapp.models.MenuItem;
import com.foodapp.models.Order;
import java.util.UUID;

public class OrderService {

    // Functionality: Place order
    public Order createNewOrder(String restaurantName) {
        String orderId = UUID.randomUUID().toString().substring(0, 8);
        return new Order(orderId, restaurantName);
    }

    public void addItemToOrder(Order order, MenuItem item, int quantity) {
        if (item.isAvailable()) {
            order.addItem(item, quantity);
            System.out.println("Added " + quantity + "x " + item.getName() + " to your order.");
        } else {
            System.out.println("Sorry, " + item.getName() + " is currently unavailable.");
        }
    }
}