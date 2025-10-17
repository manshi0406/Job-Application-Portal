package com.jobportal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;
    public static int currentUserId;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showLogin();
        stage.setTitle("JobPortal");
        stage.show();
    }

    public static void showLogin() throws Exception {
        loadScene("/fxml/login.fxml");
    }

    public static void showRegister() throws Exception {
        loadScene("/fxml/register.fxml");
    }

    public static void showSeekerDashboard() throws Exception {
        loadScene("/fxml/seeker_dashboard.fxml");
    }

    public static void showEmployerDashboard() throws Exception {
        loadScene("/fxml/employer_dashboard.fxml");
    }

    public static void showAdminDashboard() throws Exception {
        loadScene("/fxml/admin_dashboard.fxml");
    }

    private static void loadScene(String fxmlPath) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(MainApp.class.getResource("/css/dark-theme.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
