package com.foodapp;

import com.foodapp.ui.LoginController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Just create the controller; let IT handle the scene setup
        new LoginController(primaryStage);
        primaryStage.setTitle("Foodie App");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}