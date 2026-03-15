package com.foodapp.api;

import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;
import java.util.stream.Collectors;

@WebService(name = "RestaurantAPI")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public class RestaurantService {

    // This is the "API Endpoint" your requirements ask for
    @WebMethod
    public String getRestaurantsByArea(String area) {
        // We call your existing DataStore to get the live data
        DataStore db = new DataStore();
        List<Restaurant> all = db.getAllRestaurants();

        // Filter by the area name passed in the URL/Request
        List<Restaurant> filtered = all.stream()
                .filter(r -> r.getAddress().equalsIgnoreCase(area))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            return "No restaurants found in " + area;
        }

        // Return the info as a simple string (or XML/JSON)
        return filtered.stream()
                .map(r -> r.getName() + " (Delivery: " + r.getAddress() + ")")
                .collect(Collectors.joining(" | "));
    }

    @WebMethod
    public double getRestaurantRevenue(String restaurantName) {
        double total = 0;
        try (BufferedReader br = new BufferedReader(new FileReader("orders.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5 && parts[1].equalsIgnoreCase(restaurantName)) {
                    total += Double.parseDouble(parts[4]); // The Paid Total
                }
            }
        } catch (Exception e) {
            return -1.0; // Indicates an error reading the file
        }
        return total;
    }

    @WebMethod
    public String getRestaurantMenu(String restaurantName) {
        DataStore db = new DataStore();
        return db.getAllRestaurants().stream()
                .filter(r -> r.getName().equalsIgnoreCase(restaurantName))
                .findFirst()
                .map(r -> r.getMenu().stream()
                        .map(item -> item.getName() + ": $" + item.getPrice())
                        .collect(Collectors.joining(", ")))
                .orElse("Restaurant not found.");
    }

    @WebMethod
    public String getGlobalStats() {
        DataStore db = new DataStore();
        int totalRes = db.getAllRestaurants().size();

        // Count total orders in file
        long orderCount = 0;
        try {
            orderCount = java.nio.file.Files.lines(java.nio.file.Paths.get("orders.txt")).count();
        } catch (Exception e) { }

        return "Total Registered Restaurants: " + totalRes + " | Total Orders Processed: " + orderCount;
    }
}