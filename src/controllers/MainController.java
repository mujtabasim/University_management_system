package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import models.User;
import security.SessionManager;

import java.io.IOException;

public class MainController {
    @FXML private StackPane contentPane;
    @FXML private Label titleLabel;
    @FXML private Label userInfoLabel;
    @FXML private Button studentsBtn;
    @FXML private Button facultyBtn;
    @FXML private Button coursesBtn;
    @FXML private Button enrollmentsBtn;
    @FXML private Button departmentsBtn;
    @FXML private Button usersBtn;

    @FXML
    public void initialize() {
        User user = SessionManager.getCurrentUser();
        if (user != null) {
            userInfoLabel.setText(user.getFullName() + " | " + user.getRole().name());
        }
        configureRoleView();
        loadScreen("dashboard.fxml", "Dashboard");
    }

    private void configureRoleView() {
        if (SessionManager.isAdmin()) {
            return;
        }

        if (SessionManager.isStudent()) {
            setNav(studentsBtn, false);
            setNav(facultyBtn, false);
            setNav(departmentsBtn, false);
            setNav(usersBtn, false);
        }

        if (SessionManager.isFaculty()) {
            setNav(facultyBtn, false);
            setNav(departmentsBtn, false);
            setNav(usersBtn, false);
        }
    }

    private void setNav(Button button, boolean visible) {
        if (button == null) return;
        button.setVisible(visible);
        button.setManaged(visible);
    }

    @FXML
    public void openDashboard() { loadScreen("dashboard.fxml", "Dashboard"); }

    @FXML
    public void openStudents() { loadScreen("students.fxml", "Students"); }

    @FXML
    public void openFaculty() { loadScreen("faculty.fxml", "Faculty"); }

    @FXML
    public void openCourses() { loadScreen("courses.fxml", "Courses"); }

    @FXML
    public void openEnrollments() { loadScreen("enrollments.fxml", "Enrollments"); }

    @FXML
    public void openDepartments() { loadScreen("departments.fxml", "Departments"); }

    @FXML
    public void openUsers() {
        if (!SessionManager.isAdmin()) {
            new Alert(Alert.AlertType.ERROR, "Only admin can access User Management.").showAndWait();
            return;
        }
        loadScreen("users.fxml", "User Management");
    }

    @FXML
    public void handleLogout() {
        SessionManager.clear();
        try {
            Stage stage = (Stage) contentPane.getScene().getWindow();
            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/fxml/login.fxml")), 960, 620);
            scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("UMS Login");
        } catch (IOException e) {
            titleLabel.setText("Logout failed: " + e.getMessage());
        }
    }

    private void loadScreen(String fxml, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/" + fxml));
            contentPane.getChildren().setAll(root);
            titleLabel.setText(title);
        } catch (IOException e) {
            titleLabel.setText("Error loading " + title + ": " + e.getMessage());
        }
    }
}
