package controllers;

import filehandling.FileManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {
    @FXML private Label studentsCount;
    @FXML private Label facultyCount;
    @FXML private Label coursesCount;
    @FXML private Label departmentsCount;

    @FXML
    public void initialize() {
        studentsCount.setText(String.valueOf(FileManager.readAll("data/students.txt").size()));
        facultyCount.setText(String.valueOf(FileManager.readAll("data/faculty.txt").size()));
        coursesCount.setText(String.valueOf(FileManager.readAll("data/courses.txt").size()));
        departmentsCount.setText(String.valueOf(FileManager.readAll("data/departments.txt").size()));
    }
}
