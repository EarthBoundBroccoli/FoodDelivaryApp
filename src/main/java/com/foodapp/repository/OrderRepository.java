package com.foodapp.repository;

import com.foodapp.models.Order;
import java.io.*;

public class OrderRepository {
    // Add DataStore db as a parameter here
    public void saveOrderToFile(Order order, String username, DataStore db) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("orders.txt", true))) {
            bw.write("User: " + username + " | Restaurant: " + order.getRestaurantName() +
                    " | Total: $" + order.getTotalPrice() + " | Status: " + order.getStatus());
            bw.newLine();
            db.persist();
        } catch (IOException e) {
            System.out.println("Error writing to orders.txt");
        }
    }
}