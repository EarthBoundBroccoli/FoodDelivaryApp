package com.foodapp.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.*;
import javafx.geometry.Pos;

public class OrderHistoryView {
    private VBox view;

    public OrderHistoryView(Stage stage, String identifier, Pane backView, boolean isOwner) {
        view = new VBox(20);
        view.setPadding(new Insets(25));
        view.setStyle("-fx-background-color: #f0f2f5;");

        // 1. Title
        Label title = new Label(isOwner ? "Restaurant Sales History" : "My Order History");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        view.getChildren().add(title);

        // 2. Revenue Label (Owner Only) - Fixed the index crash by adding sequentially
        if (isOwner) {
            double revenue = calculateTotalRevenue(identifier);
            Label revenueLabel = new Label("Total Revenue: $" + String.format("%.2f", revenue));
            revenueLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
            view.getChildren().add(revenueLabel);
        }

        // 3. History Container & ScrollPane
        VBox historyContainer = new VBox(10);
        ScrollPane scroll = new ScrollPane(historyContainer);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(450);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        loadOrders(identifier, historyContainer, isOwner);
        view.getChildren().add(scroll);

        // 4. Back Button
        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 8 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> stage.getScene().setRoot(backView));
        view.getChildren().add(backBtn);
    }

    private double calculateTotalRevenue(String restaurantName) {
        double total = 0;
        File file = new File("orders.txt");
        if (!file.exists()) return 0.0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 5 && parts[1].equalsIgnoreCase(restaurantName)) {
                    total += Double.parseDouble(parts[4]);
                }
            }
        } catch (Exception e) {
            System.err.println("Error calculating revenue: " + e.getMessage());
        }
        return total;
    }

    private void loadOrders(String identifier, VBox container, boolean isOwner) {
        File file = new File("orders.txt");
        if (!file.exists()) {
            container.getChildren().add(new Label("No history found."));
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    String customer = parts[0];
                    String restaurant = parts[1];
                    String items = parts[2];
                    String original = parts[3];
                    String discounted = parts[4];

                    boolean match = isOwner ? restaurant.equalsIgnoreCase(identifier) : customer.equalsIgnoreCase(identifier);
                    if (match) {
                        container.getChildren().add(createReceiptCard(customer, restaurant, items, original, discounted, isOwner));
                    }
                }
            }
        } catch (IOException e) {
            container.getChildren().add(new Label("Error loading file."));
        }

        if (container.getChildren().isEmpty()) {
            container.getChildren().add(new Label("No orders found for: " + identifier));
        }
    }

    private VBox createReceiptCard(String user, String res, String items, String original, String discounted, boolean isOwner) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label header = new Label(isOwner ? "Customer: " + user : "From: " + res);
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2980b9;");

        VBox itemDetails = new VBox(3);
        String[] itemArray = items.split(",");
        for (String itemStr : itemArray) {
            if (itemStr.trim().isEmpty()) continue;
            // Cleans up the "Name:Qty@Price" string for the UI
            Label itemLabel = new Label(" • " + itemStr.replace(":", " x ").replace("@", " @ $"));
            itemLabel.setStyle("-fx-text-fill: #555;");
            itemDetails.getChildren().add(itemLabel);
        }

        HBox pricing = new HBox(15);
        pricing.setAlignment(Pos.CENTER_LEFT);

        Label oldPrice = new Label("Subtotal: $" + original);
        boolean hasDiscount = !original.equals(discounted);
        oldPrice.setStyle("-fx-text-fill: #7f8c8d; " + (hasDiscount ? "-fx-strikethrough: true;" : ""));

        Label finalPrice = new Label("Total: $" + discounted);
        finalPrice.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-font-size: 14px;");

        pricing.getChildren().add(oldPrice);
        pricing.getChildren().add(finalPrice);

        if (hasDiscount) {
            try {
                double diff = Double.parseDouble(original) - Double.parseDouble(discounted);
                Label savings = new Label("(Saved: $" + String.format("%.2f", diff) + ")");
                savings.setStyle("-fx-text-fill: #e67e22; -fx-font-style: italic;");
                pricing.getChildren().add(savings);
            } catch (Exception e) { /* skip savings label if parse fails */ }
        }

        card.getChildren().addAll(header, new Separator(), itemDetails, pricing);
        return card;
    }

    public VBox getView() { return view; }
}