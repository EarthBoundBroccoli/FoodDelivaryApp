package com.foodapp.models;

public class MenuItem {
    private String id;
    private String name;
    private double price;
    private boolean isAvailable;
    private int stockQuantity;

    public MenuItem(String id, String name, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.isAvailable = stockQuantity > 0;
    }

    // Getters and Setters
    public String getName() { return name; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }

    public void setStockQuantity(int quantity) {
        this.stockQuantity = quantity;
        this.isAvailable = quantity > 0;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}