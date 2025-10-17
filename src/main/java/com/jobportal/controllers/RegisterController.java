package com.jobportal.controllers;

import com.jobportal.MainApp;
import com.jobportal.database.DBUtil;
import com.jobportal.util.HashUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ChoiceBox<String> roleChoiceBox;

    @FXML
    private Button registerButton;

    @FXML
    private Hyperlink loginLink;

    @FXML
    private Label errorLabel;

    @FXML
    private void initialize() {
        ObservableList<String> roles = FXCollections.observableArrayList("SEEKER", "EMPLOYER");
        roleChoiceBox.setItems(roles);
        roleChoiceBox.setValue("SEEKER");
        errorLabel.setText("");
    }

    @FXML
    private void onRegister(ActionEvent event) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String role = roleChoiceBox.getValue();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || role.isEmpty()) {
            errorLabel.setText("Please fill all fields.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, HashUtil.hashPassword(password));
            stmt.setString(4, role);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                errorLabel.setText("Registration successful. Please login.");
                MainApp.showLogin();
            } else {
                errorLabel.setText("Registration failed.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Error during registration.");
        }
    }

    @FXML
    private void onLoginLinkClicked(MouseEvent event) {
        try {
            MainApp.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
