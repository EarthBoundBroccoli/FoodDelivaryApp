package com.foodapp.ui;

import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import com.foodapp.services.AuthService;
import com.foodapp.repository.UserRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginController {
    private VBox view;
    private AuthService authService = new AuthService();
    private DataStore db = new DataStore();
    private UserRepository userRepo = new UserRepository(); // Needed for username check
    private Stage stage;

    // UI Components we need to clear later
    private TextField userField = new TextField();
    private PasswordField passField = new PasswordField();
    private TextField resNameField = new TextField();
    private TextField resAddrField = new TextField();

    public LoginController(Stage stage) {
        this.stage = stage;
        this.view = new VBox(15); // This is the root

        showLoginPage(); // This populates the 'view' VBox

        // Check if the window already has a scene (like when logging out)
        if (stage.getScene() == null) {
            // First time starting: Create the scene with the view
            Scene scene = new Scene(view, 450, 600);
            stage.setScene(scene);
        } else {
            // Returning from dashboard: Just swap the content of the existing scene
            stage.getScene().setRoot(view);
        }

        stage.sizeToScene();
        stage.centerOnScreen();
    }

    public void showLoginPage() {
        view.getChildren().clear();
        view.setPadding(new Insets(40));
        view.setAlignment(Pos.CENTER);
        view.setStyle("-fx-background-color: #f4f4f4;");

        Label title = new Label("Welcome Back");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        userField.setPromptText("Username");
        passField.setPromptText("Password");
        clearFields(); // Start fresh

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Customer", "Owner");
        roleBox.setValue("Customer");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Hyperlink signupLink = new Hyperlink("Don't have an account? Sign up here");

        view.getChildren().addAll(title, userField, passField, roleBox, loginBtn, signupLink);

        loginBtn.setOnAction(e -> {
            String role = roleBox.getValue().toLowerCase();
            String user = userField.getText();
            String pass = passField.getText();

            if (authService.login(user, pass, role)) {
                System.out.println("Login Success! Switching to " + role + " dashboard...");

                if (role.equals("owner")) {
                    OwnerDashboard dashboard = new OwnerDashboard(stage, authService, db);
                    stage.getScene().setRoot(dashboard.getView());
                } else {
                    CustomerDashboard dashboard = new CustomerDashboard(stage, authService, db);
                    stage.getScene().setRoot(dashboard.getView());
                }

                // CRITICAL: Tell the window to resize to the new content
                stage.sizeToScene();
                stage.centerOnScreen();
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
            }
        });

        signupLink.setOnAction(e -> showSignupPage());
    }

    private void showSignupPage() {
        view.getChildren().clear();

        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        userField.setPromptText("Choose Username");
        passField.setPromptText("Choose Password");
        clearFields();

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Customer", "Owner");
        roleBox.setValue("Customer");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        VBox ownerFields = new VBox(10);
        resNameField.setPromptText("Restaurant Name");
        resAddrField.setPromptText("Location / Address");
        ownerFields.getChildren().addAll(resNameField, resAddrField);
        ownerFields.setVisible(false);
        ownerFields.setManaged(false);

        roleBox.setOnAction(e -> {
            boolean isOwner = roleBox.getValue().equals("Owner");
            ownerFields.setVisible(isOwner);
            ownerFields.setManaged(isOwner);
        });

        Button signupBtn = new Button("Sign Up");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");

        Button backBtn = new Button("Back to Login");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #777;");

        view.getChildren().addAll(title, userField, passField, roleBox, ownerFields, signupBtn, backBtn);

        signupBtn.setOnAction(e -> {
            String user = userField.getText();
            String pass = passField.getText();
            String role = roleBox.getValue().toLowerCase();

            // 1. UNIQUE USERNAME CHECK
            if (userRepo.userExists(user, role)) {
                showAlert(Alert.AlertType.ERROR, "Registration Error", "Username already exists for this role!");
                return;
            }

            if (role.equals("owner")) {
                // 2. UNIQUE RESTAURANT CHECK
                if (db.getAllRestaurants().stream().anyMatch(r -> r.getName().equalsIgnoreCase(resNameField.getText()))) {
                    showAlert(Alert.AlertType.ERROR, "Registration Error", "Restaurant name already taken!");
                    return;
                }
                authService.register(user, pass, role);
                Restaurant newRes = new Restaurant(resNameField.getText(), resAddrField.getText());
                newRes.setOwnerName(user);
                db.getAllRestaurants().add(newRes);
                db.persist();
            } else {
                authService.register(user, pass, role);
            }

            showAlert(Alert.AlertType.INFORMATION, "Success", "Account Created successfully!");
            showLoginPage();
        });

        backBtn.setOnAction(e -> showLoginPage());
    }

    private void clearFields() {
        userField.clear();
        passField.clear();
        resNameField.clear();
        resAddrField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public VBox getView() { return view; }
}