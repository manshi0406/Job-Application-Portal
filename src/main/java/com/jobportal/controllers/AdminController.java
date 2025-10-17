package com.jobportal.controllers;

import com.jobportal.MainApp;
import com.jobportal.database.DBUtil;
import com.jobportal.models.Job;
import com.jobportal.models.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminController {

    @FXML
    private Label totalUsersLabel;

    @FXML
    private Label totalJobsLabel;

    @FXML
    private Label totalApplicationsLabel;

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableView<Job> jobsTable;

    private ObservableList<User> users = FXCollections.observableArrayList();
    private ObservableList<Job> jobs = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupUsersTable();
        setupJobsTable();
        loadStats();
        loadUsers();
        loadJobs();
    }

    private void setupUsersTable() {
        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(100);

        TableColumn<User, String> createdAtCol = new TableColumn<>("Created At");
        createdAtCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCreatedAt().toString()));
        createdAtCol.setPrefWidth(150);

        usersTable.getColumns().addAll(nameCol, emailCol, roleCol, createdAtCol);
        usersTable.setItems(users);
    }

    private void setupJobsTable() {
        TableColumn<Job, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Job, String> employerCol = new TableColumn<>("Employer");
        employerCol.setCellValueFactory(cellData -> {
            int employerId = cellData.getValue().getEmployerId();
            try (Connection conn = DBUtil.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT name FROM users WHERE id = ?");
                stmt.setInt(1, employerId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return new SimpleStringProperty(rs.getString("name"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return new SimpleStringProperty("");
        });
        employerCol.setPrefWidth(150);

        TableColumn<Job, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(150);

        TableColumn<Job, Double> salaryCol = new TableColumn<>("Salary");
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("salary"));
        salaryCol.setPrefWidth(100);

        jobsTable.getColumns().addAll(titleCol, employerCol, locationCol, salaryCol);
        jobsTable.setItems(jobs);
    }

    private void loadStats() {
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next()) totalUsersLabel.setText(String.valueOf(rs.getInt(1)));

            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM jobs");
            if (rs.next()) totalJobsLabel.setText(String.valueOf(rs.getInt(1)));

            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM applications");
            if (rs.next()) totalApplicationsLabel.setText(String.valueOf(rs.getInt(1)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM users";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            users.clear();
            while (rs.next()) {
                User user = new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"), rs.getString("password_hash"), rs.getString("role"), rs.getTimestamp("created_at").toLocalDateTime());
                users.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadJobs() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM jobs";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            jobs.clear();
            while (rs.next()) {
                Job job = new Job(rs.getInt("id"), rs.getInt("employer_id"), rs.getString("title"), rs.getString("description"), rs.getString("location"), rs.getDouble("salary"), rs.getTimestamp("posted_at").toLocalDateTime());
                jobs.add(job);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLogout(ActionEvent event) {
        MainApp.currentUserId = 0;
        try {
            MainApp.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
