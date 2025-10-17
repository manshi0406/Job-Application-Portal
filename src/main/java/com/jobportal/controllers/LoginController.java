package com.jobportal.controllers;

import com.jobportal.MainApp;
import com.jobportal.database.DBUtil;
import com.jobportal.util.HashUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Hyperlink registerLink;

    @FXML
    private Label errorLabel;

    @FXML
    private void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void onLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter email and password.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT id, name, email, password_hash, role FROM users WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (HashUtil.verifyPassword(password, storedHash)) {
                    MainApp.currentUserId = rs.getInt("id");
                    String role = rs.getString("role");
                    switch (role) {
                        case "SEEKER" -> MainApp.showSeekerDashboard();
                        case "EMPLOYER" -> MainApp.showEmployerDashboard();
                        case "ADMIN" -> MainApp.showAdminDashboard();
                        default -> errorLabel.setText("Unknown user role.");
                    }
                } else {
                    errorLabel.setText("Invalid email or password.");
                }
            } else {
                errorLabel.setText("Invalid email or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Error during login.");
        }
    }

    @FXML
    private void onRegisterLinkClicked(MouseEvent event) {
        try {
            MainApp.showRegister();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
