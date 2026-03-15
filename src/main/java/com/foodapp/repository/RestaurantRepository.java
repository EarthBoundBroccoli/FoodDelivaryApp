package com.foodapp.repository;

import com.foodapp.models.Restaurant;
import com.foodapp.models.MenuItem;
import java.io.*;
import java.util.*;

public class RestaurantRepository {
    private final String FILE_PATH = "restaurants.txt";

    public List<Restaurant> loadRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return list; // Safety check

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");

                // 1. Basic Info (Indices 0 and 1)
                String name = parts[0];
                String address = parts[1];

                // 2. Create the object FIRST so we can use 'r'
                Restaurant r = new Restaurant(name, address);

                // 3. Handle Owner (Index 2)
                String owner = (parts.length > 2) ? parts[2] : "Unknown";
                r.setOwnerName(owner);


                if (parts.length > 3 && !parts[3].trim().isEmpty()) {
                    String[] items = parts[3].split(";");
                    for (String itemStr : items) {
                        String[] itemParts = itemStr.split(",");
                        if (itemParts.length == 3) {
                            r.addMenuItem(new MenuItem(
                                    UUID.randomUUID().toString(),
                                    itemParts[0],
                                    Double.parseDouble(itemParts[1]),
                                    Integer.parseInt(itemParts[2])
                            ));
                        }
                    }
                }

                list.add(r);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading restaurants: " + e.getMessage());
        }
        return list;
    }

    public void saveAll(List<Restaurant> restaurants) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Restaurant r : restaurants) {
                StringBuilder sb = new StringBuilder();

                // 1. Basic Info + Owner (Columns 0, 1, and 2)
                sb.append(r.getName()).append("|")
                        .append(r.getAddress()).append("|")
                        .append(r.getOwnerName() != null ? r.getOwnerName() : "Unknown").append("|");

                // 2. Menu Items (Column 3)
                List<MenuItem> menu = r.getMenu();
                for (int i = 0; i < menu.size(); i++) {
                    MenuItem item = menu.get(i);
                    sb.append(item.getName()).append(",")
                            .append(item.getPrice()).append(",")
                            .append(item.getStockQuantity());

                    // semicolon only between items, not at the very end
                    if (i < menu.size() - 1) {
                        sb.append(";");
                    }
                }

                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving restaurants: " + e.getMessage());
        }
    }
}