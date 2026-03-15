package com.foodapp.models;

import java.util.HashMap;
import java.util.Map;

public class Order {
    private String orderId;
    private String restaurantName;
    private Map<MenuItem, Integer> itemsOrdered; // Item and its quantity
    private double totalPrice;
    private String status; // e.g., "Pending", "Preparing", "Delivered"

    public Order(String orderId, String restaurantName) {
        this.orderId = orderId;
        this.restaurantName = restaurantName;
        this.itemsOrdered = new HashMap<>();
        this.status = "Pending";
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void addItem(MenuItem item, int quantity) {
        int currentQty = itemsOrdered.getOrDefault(item, 0);
        itemsOrdered.put(item, currentQty + quantity);
        calculateTotal();
    }

    private void calculateTotal() {
        this.totalPrice = itemsOrdered.entrySet().stream()
                .mapToDouble(entry -> entry.getKey().getPrice() * entry.getValue())
                .sum();
    }



    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRestaurantName() {
        return restaurantName;
    }
}