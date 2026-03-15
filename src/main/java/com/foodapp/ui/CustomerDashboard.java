package com.foodapp.ui;

import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import com.foodapp.services.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerDashboard {
    private VBox view;
    private DataStore db;
    private AuthService auth;
    private VBox restaurantListContainer;
    private Stage stage;

    public CustomerDashboard(Stage stage, AuthService auth, DataStore db) {
        this.stage = stage;
        this.auth = auth;
        this.db = db;
        initUI();
    }

    private void initUI() {
        view = new VBox(15);
        view.setPadding(new Insets(20));
        view.setStyle("-fx-background-color: #f9f9f9;");

        // 1. Header and Search Bar
        Label title = new Label("Browse Restaurants");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField searchBar = new TextField();
        searchBar.setPromptText("Search by restaurant name or address...");
        searchBar.setPrefHeight(40);
        searchBar.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 0 15 0 15;");

        // 2. The List Container (Scrollable)
        restaurantListContainer = new VBox(10);
        ScrollPane scroll = new ScrollPane(restaurantListContainer);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(400);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        // 3. Search Listener
        searchBar.textProperty().addListener((obs, oldVal, newVal) -> {
            updateRestaurantList(newVal);
        });

        // Initial Load of all restaurants
        updateRestaurantList("");

        // 4. Navigation Buttons (Bottom Bar)
        HBox bottomBar = new HBox(15);
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        // Order History Button
        Button historyBtn = new Button("View History");
        historyBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        historyBtn.setOnAction(e -> {
            // Pass username and 'false' for isOwner
            OrderHistoryView historyPage = new OrderHistoryView(stage, auth.getCurrentUser(), view, false);
            stage.getScene().setRoot(historyPage.getView());
        });

        // Logout Button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> {
            // Reset the scene to a fresh Login view
            new LoginController(stage);
        });

        // Add buttons to the bottom bar
        bottomBar.getChildren().addAll(historyBtn, logoutBtn);

        // Add everything to the main view
        view.getChildren().addAll(title, searchBar, scroll, bottomBar);
    }


    private void updateRestaurantList(String filter) {
        restaurantListContainer.getChildren().clear();

        List<Restaurant> filtered = db.getAllRestaurants().stream()
                .filter(r -> r.getName().toLowerCase().contains(filter.toLowerCase()) ||
                        r.getAddress().toLowerCase().contains(filter.toLowerCase()))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            restaurantListContainer.getChildren().add(new Label("No restaurants found."));
            return;
        }

        for (Restaurant r : filtered) {
            restaurantListContainer.getChildren().add(createRestaurantCard(r));
        }
    }

    private HBox createRestaurantCard(Restaurant r) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 10; -fx-background-radius: 10;");

        VBox info = new VBox(5);
        // Explicitly set the text and a dark color to ensure it shows up
        Label nameLabel = new Label(r.getName().toUpperCase());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #2c3e50;");

        Label addrLabel = new Label(r.getAddress());
        addrLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        info.getChildren().addAll(nameLabel, addrLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button orderBtn = new Button("Order Now");
        orderBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        // FIX: Order Now Action
        orderBtn.setOnAction(e -> {
            // Pass auth.getCurrentUser() as the last argument
            RestaurantMenuView menuView = new RestaurantMenuView(stage, r, db, this, auth.getCurrentUser());
            stage.getScene().setRoot(menuView.getView());
        });

        card.getChildren().addAll(info, spacer, orderBtn);
        return card;
    }

    public VBox getView() { return view; }
}