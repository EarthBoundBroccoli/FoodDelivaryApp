package com.foodapp.ui;

import com.foodapp.models.MenuItem;
import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import com.foodapp.services.AuthService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class OwnerDashboard {
    private VBox view;
    private DataStore db;
    private AuthService auth;
    private Restaurant myRes;
    private TableView<MenuItem> table;

    public OwnerDashboard(Stage stage, AuthService auth, DataStore db) {
        this.auth = auth;
        this.db = db;

        // Safer filter: check for null first
        this.myRes = db.getAllRestaurants().stream()
                .filter(r -> r.getOwnerName() != null && r.getOwnerName().equalsIgnoreCase(auth.getCurrentUser()))
                .findFirst().orElse(null);
        initUI(stage);
    }

    private void initUI(Stage stage) {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setStyle("-fx-background-color: white;");

        Label header = new Label("Owner Dashboard: " + (myRes != null ? myRes.getName() : "No Restaurant"));
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // Better UI

        TableColumn<MenuItem, String> nameCol = new TableColumn<>("Item Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<MenuItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<MenuItem, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));

        table.getColumns().addAll(nameCol, priceCol, stockCol);
        refreshTable();

        Button addBtn = new Button("Add New Item");
        addBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddItemDialog());

        Button updateStockBtn = new Button("Update Stock");
        updateStockBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        updateStockBtn.setOnAction(e -> {
            MenuItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showUpdateStockDialog(selected);
            } else {
                new Alert(Alert.AlertType.WARNING, "Please select an item from the table first!").show();
            }
        });



        Button historyBtn = new Button("Sales History");
        historyBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold;");

        historyBtn.setOnAction(e -> {
            if (myRes != null) {
                // Pass the Restaurant Name (myRes.getName()) as the identifier
                OrderHistoryView historyPage = new OrderHistoryView(stage, myRes.getName(), view, true);
                stage.getScene().setRoot(historyPage.getView());
            }
        });




        Button deleteBtn = new Button("Delete Item");
        deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold;");

        deleteBtn.setOnAction(e -> {
            MenuItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                // Confirmation Alert
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.YES) {
                        myRes.getMenu().remove(selected); // Remove from list
                        db.persist(); // Save to restaurants.txt
                        refreshTable(); // Update UI
                    }
                });
            } else {
                new Alert(Alert.AlertType.WARNING, "Select an item to delete!").show();
            }
        });

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;"); // Greyish logout
        logoutBtn.setOnAction(e -> new LoginController(stage));

        // CRITICAL: Ensure updateStockBtn is inside the HBox
        HBox actions = new HBox(10, addBtn, updateStockBtn, deleteBtn, historyBtn, logoutBtn);
        view.getChildren().addAll(header, table, actions);
    }

    private void showUpdateStockDialog(MenuItem item) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(item.getStockQuantity()));
        dialog.setTitle("Update Stock");
        dialog.setHeaderText("Updating stock for: " + item.getName());
        dialog.setContentText("Enter new quantity:");

        dialog.showAndWait().ifPresent(newQty -> {
            try {
                item.setStockQuantity(Integer.parseInt(newQty));
                db.persist(); // Saves to restaurants.txt
                refreshTable();
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Invalid number!").show();
            }
        });
    }



    private void refreshTable() {
        if (myRes != null) {
            table.setItems(FXCollections.observableArrayList(myRes.getMenu()));
        }
    }

    private void showAddItemDialog() {
        Stage dialog = new Stage();
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        TextField nameIn = new TextField(); nameIn.setPromptText("Name");
        TextField priceIn = new TextField(); priceIn.setPromptText("Price");
        TextField stockIn = new TextField(); stockIn.setPromptText("Stock");
        Button save = new Button("Save Item");

        save.setOnAction(e -> {
            MenuItem item = new MenuItem(java.util.UUID.randomUUID().toString(),
                    nameIn.getText(), Double.parseDouble(priceIn.getText()), Integer.parseInt(stockIn.getText()));
            myRes.addMenuItem(item);
            db.persist();
            refreshTable();
            dialog.close();
        });

        layout.getChildren().addAll(new Label("Add Menu Item"), nameIn, priceIn, stockIn, save);
        dialog.setScene(new Scene(layout));
        dialog.show();
    }

    public VBox getView() { return view; }
}