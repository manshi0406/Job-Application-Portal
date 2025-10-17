package com.jobportal.controllers;

import com.jobportal.MainApp;
import com.jobportal.database.DBUtil;
import com.jobportal.models.Application;
import com.jobportal.models.Job;
import com.jobportal.util.FileUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SeekerController {

    @FXML
    private TableView<Job> jobsTable;

    @FXML
    private TableView<Application> applicationsTable;

    @FXML
    private Button applyButton;

    private ObservableList<Job> jobs = FXCollections.observableArrayList();
    private ObservableList<Application> applications = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupJobsTable();
        setupApplicationsTable();
        loadJobs();
        loadApplications();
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

    private void setupApplicationsTable() {
        TableColumn<Application, String> jobTitleCol = new TableColumn<>("Job Title");
        jobTitleCol.setCellValueFactory(cellData -> {
            int jobId = cellData.getValue().getJobId();
            try (Connection conn = DBUtil.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT title FROM jobs WHERE id = ?");
                stmt.setInt(1, jobId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return new SimpleStringProperty(rs.getString("title"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return new SimpleStringProperty("");
        });
        jobTitleCol.setPrefWidth(200);

        TableColumn<Application, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<Application, String> appliedAtCol = new TableColumn<>("Applied At");
        appliedAtCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAppliedAt().toString()));
        appliedAtCol.setPrefWidth(150);

        applicationsTable.getColumns().addAll(jobTitleCol, statusCol, appliedAtCol);
        applicationsTable.setItems(applications);
    }

    private void loadJobs() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM jobs";
            PreparedStatement stmt = conn.prepareStatement(sql);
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

    private void loadApplications() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM applications WHERE seeker_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, MainApp.currentUserId);
            ResultSet rs = stmt.executeQuery();
            applications.clear();
            while (rs.next()) {
                Application app = new Application(rs.getInt("id"), rs.getInt("job_id"), rs.getInt("seeker_id"), rs.getString("resume_path"), rs.getString("status"), rs.getTimestamp("applied_at").toLocalDateTime());
                applications.add(app);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onApply(ActionEvent event) {
        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a job to apply.");
            alert.show();
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume");
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            try {
                String resumePath = FileUtil.saveResume(file, "resume_" + MainApp.currentUserId + "_" + selected.getId() + ".pdf");
                try (Connection conn = DBUtil.getConnection()) {
                    String sql = "INSERT INTO applications (job_id, seeker_id, resume_path) VALUES (?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, selected.getId());
                    stmt.setInt(2, MainApp.currentUserId);
                    stmt.setString(3, resumePath);
                    stmt.executeUpdate();
                    loadApplications();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Error applying for job.");
                alert.show();
            }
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
