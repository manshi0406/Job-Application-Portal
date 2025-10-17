package com.jobportal.controllers;

import com.jobportal.MainApp;
import com.jobportal.database.DBUtil;
import com.jobportal.models.Application;
import com.jobportal.models.Job;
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

public class EmployerController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField locationField;

    @FXML
    private TextField salaryField;

    @FXML
    private TableView<Job> jobsTable;

    @FXML
    private TableView<Application> applicantsTable;

    private ObservableList<Job> jobs = FXCollections.observableArrayList();
    private ObservableList<Application> applicants = FXCollections.observableArrayList();
    private Job selectedJob;

    @FXML
    private void initialize() {
        setupJobsTable();
        setupApplicantsTable();
        loadJobs();
    }

    private void setupJobsTable() {
        TableColumn<Job, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Job, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setPrefWidth(300);

        TableColumn<Job, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(150);

        TableColumn<Job, Double> salaryCol = new TableColumn<>("Salary");
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("salary"));
        salaryCol.setPrefWidth(100);

        jobsTable.getColumns().addAll(titleCol, descriptionCol, locationCol, salaryCol);
        jobsTable.setItems(jobs);
    }

    private void setupApplicantsTable() {
        TableColumn<Application, String> seekerNameCol = new TableColumn<>("Seeker Name");
        seekerNameCol.setCellValueFactory(cellData -> {
            int seekerId = cellData.getValue().getSeekerId();
            try (Connection conn = DBUtil.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT name FROM users WHERE id = ?");
                stmt.setInt(1, seekerId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return new SimpleStringProperty(rs.getString("name"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return new SimpleStringProperty("");
        });
        seekerNameCol.setPrefWidth(150);

        TableColumn<Application, String> jobTitleCol = new TableColumn<>("Job Title");
        jobTitleCol.setCellValueFactory(cellData -> new SimpleStringProperty(selectedJob != null ? selectedJob.getTitle() : ""));
        jobTitleCol.setPrefWidth(200);

        TableColumn<Application, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<Application, String> appliedAtCol = new TableColumn<>("Applied At");
        appliedAtCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAppliedAt().toString()));
        appliedAtCol.setPrefWidth(150);

        applicantsTable.getColumns().addAll(seekerNameCol, jobTitleCol, statusCol, appliedAtCol);
        applicantsTable.setItems(applicants);
    }

    private void loadJobs() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM jobs WHERE employer_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, MainApp.currentUserId);
            ResultSet rs = stmt.executeQuery();
            jobs.clear();
            while (rs.next()) {
                Job job = new Job(rs.getInt("id"), rs.getInt("employer_id"), rs.getString("title"), rs.getString("description"), rs.getString("location"), rs.getDouble("salary"), rs.getTimestamp("posted_at").toLocalDateTime());
                jobs.add(job);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadApplicants() {
        if (selectedJob == null) return;
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM applications WHERE job_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, selectedJob.getId());
            ResultSet rs = stmt.executeQuery();
            applicants.clear();
            while (rs.next()) {
                Application app = new Application(rs.getInt("id"), rs.getInt("job_id"), rs.getInt("seeker_id"), rs.getString("resume_path"), rs.getString("status"), rs.getTimestamp("applied_at").toLocalDateTime());
                applicants.add(app);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onPostJob(ActionEvent event) {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        String salaryText = salaryField.getText().trim();

        if (title.isEmpty() || description.isEmpty() || location.isEmpty() || salaryText.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please fill all fields.");
            alert.show();
            return;
        }

        try {
            double salary = Double.parseDouble(salaryText);
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "INSERT INTO jobs (employer_id, title, description, location, salary) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, MainApp.currentUserId);
                stmt.setString(2, title);
                stmt.setString(3, description);
                stmt.setString(4, location);
                stmt.setDouble(5, salary);
                stmt.executeUpdate();
                loadJobs();
                // Clear fields
                titleField.clear();
                descriptionArea.clear();
                locationField.clear();
                salaryField.clear();
            }
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid salary.");
            alert.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error posting job.");
            alert.show();
        }
    }

    @FXML
    private void onViewApplicants(ActionEvent event) {
        selectedJob = jobsTable.getSelectionModel().getSelectedItem();
        if (selectedJob == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a job.");
            alert.show();
            return;
        }
        loadApplicants();
    }

    @FXML
    private void onAccept(ActionEvent event) {
        Application selected = applicantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select an application.");
            alert.show();
            return;
        }
        updateStatus(selected.getId(), "ACCEPTED");
        loadApplicants();
    }

    @FXML
    private void onReject(ActionEvent event) {
        Application selected = applicantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select an application.");
            alert.show();
            return;
        }
        updateStatus(selected.getId(), "REJECTED");
        loadApplicants();
    }

    private void updateStatus(int appId, String status) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE applications SET status = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, appId);
            stmt.executeUpdate();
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
