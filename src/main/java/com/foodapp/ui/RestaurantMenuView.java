package com.foodapp.ui;

import com.foodapp.models.MenuItem;
import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RestaurantMenuView {
    private VBox view;
    private Restaurant restaurant;
    private DataStore db;
    private Map<MenuItem, Integer> cart = new HashMap<>();
    private String customerName;

    // UI Elements that need updating
    private VBox cartDisplay = new VBox(5);
    private Label totalLabel = new Label("Total: $0.00");
    private TextField couponField = new TextField();
    private double finalTotal = 0.0;

    public RestaurantMenuView(Stage stage, Restaurant r, DataStore db, CustomerDashboard backView, String customerName) {
        this.restaurant = r;
        this.db = db;
        this.customerName = customerName;
        initUI(stage, backView);
    }

    private void initUI(Stage stage, CustomerDashboard backView) {
        view = new VBox(15);
        view.setPadding(new Insets(20));

        Button backBtn = new Button("← Back to Restaurants");
        backBtn.setOnAction(e -> stage.getScene().setRoot(backView.getView()));

        Label title = new Label(restaurant.getName() + " Menu");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        // 1. Menu Items List
        VBox itemsBox = new VBox(10);
        for (MenuItem item : restaurant.getMenu()) {
            HBox row = new HBox(10);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #fff; -fx-border-color: #eee; -fx-border-radius: 5;");

            Label itemInfo = new Label(item.getName() + " - $" + item.getPrice() + " (" + item.getStockQuantity() + " left)");
            Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);

            Button addBtn = new Button("+ Add");
            addBtn.setOnAction(e -> {
                if (item.getStockQuantity() > cart.getOrDefault(item, 0)) {
                    cart.put(item, cart.getOrDefault(item, 0) + 1);
                    updateCartDisplay();
                } else {
                    new Alert(Alert.AlertType.WARNING, "Out of stock!").show();
                }
            });

            row.getChildren().addAll(itemInfo, s, addBtn);
            itemsBox.getChildren().add(row);
        }

        // 2. The Cart Summary Section
        VBox summaryBox = new VBox(10);
        summaryBox.setPadding(new Insets(15));
        summaryBox.setStyle("-fx-background-color: #f1f1f1; -fx-border-radius: 10;");

        Label cartTitle = new Label("Your Selection:");
        cartTitle.setStyle("-fx-font-weight: bold;");

        cartDisplay.getChildren().add(new Label("Empty Cart"));

        couponField.setPromptText("Enter Coupon Code (e.g. SAVE10)");
        Button applyCoupon = new Button("Apply Discount");

        applyCoupon.setOnAction(e -> updateCartDisplay()); // Recalculates total

        Button checkoutBtn = new Button("Confirm & Place Order");
        checkoutBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);

        checkoutBtn.setOnAction(e -> handleCheckout(stage, backView));

        summaryBox.getChildren().addAll(cartTitle, cartDisplay, new Separator(), couponField, applyCoupon, totalLabel, checkoutBtn);

        view.getChildren().addAll(backBtn, title, new ScrollPane(itemsBox), summaryBox);
    }

    private void updateCartDisplay() {
        cartDisplay.getChildren().clear();
        double subtotal = 0;

        for (Map.Entry<MenuItem, Integer> entry : cart.entrySet()) {
            MenuItem item = entry.getKey();
            int qty = entry.getValue();
            subtotal += item.getPrice() * qty;

            Label l = new Label(item.getName() + " x" + qty + " ($" + (item.getPrice() * qty) + ")");
            cartDisplay.getChildren().add(l);
        }

        // Coupon Logic (10% discount for "SAVE10")
        finalTotal = subtotal;
        if (couponField.getText().equals("SAVE10")) {
            finalTotal = subtotal * 0.9;
            totalLabel.setText(String.format("Total (10%% OFF): $%.2f", finalTotal));
            totalLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            totalLabel.setText(String.format("Total: $%.2f", finalTotal));
            totalLabel.setStyle("-fx-text-fill: black;");
        }
    }

    private void handleCheckout(Stage stage, CustomerDashboard backView) {
        if (cart.isEmpty()) return;

        // 1. Calculate the subtotal (original price before any coupons)
        double subtotal = 0;
        for (Map.Entry<MenuItem, Integer> entry : cart.entrySet()) {
            subtotal += entry.getKey().getPrice() * entry.getValue();
        }

        // 2. Decrease Stock
        for (Map.Entry<MenuItem, Integer> entry : cart.entrySet()) {
            MenuItem item = entry.getKey();
            item.setStockQuantity(item.getStockQuantity() - entry.getValue());
        }

        // 3. Save updated stock to restaurants.txt
        db.persist();

        // 4. Write to orders.txt with the calculated subtotal
        saveOrderToFile(subtotal); // FIX: Now passes the subtotal!

        new Alert(Alert.AlertType.INFORMATION, "Order Placed! Stock updated.").showAndWait();
        stage.getScene().setRoot(backView.getView());
    }

    private void saveOrderToFile(double subtotal) {
        // Note: using 'true' for append mode is correct
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("orders.txt", true))) {
            StringBuilder sb = new StringBuilder();

            // 1. Build the base info
            sb.append(customerName).append("|")
                    .append(restaurant.getName()).append("|");

            // 2. Build items list (Fixing the trailing comma)
            List<String> itemStrings = new ArrayList<>();
            for (Map.Entry<MenuItem, Integer> entry : cart.entrySet()) {
                itemStrings.add(entry.getKey().getName() + ":" +
                        entry.getValue() + "@" +
                        entry.getKey().getPrice());
            }
            sb.append(String.join(",", itemStrings)); // No extra comma at the end!

            // 3. Append totals
            sb.append("|").append(String.format("%.2f", subtotal))
                    .append("|").append(String.format("%.2f", finalTotal));

            // 4. THE FIX: Always use write + newLine OR use a PrintWriter for println
            writer.write(sb.toString());
            writer.newLine(); // This ensures the FILE is ready for the NEXT order
            writer.flush();   // Forces the data to be written immediately

        } catch (IOException e) {
            System.err.println("Error saving order: " + e.getMessage());
        }
    }

    public VBox getView() { return view; }
}