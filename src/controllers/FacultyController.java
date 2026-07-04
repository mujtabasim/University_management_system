package controllers;

import filehandling.FileManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import models.Faculty;
import security.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FacultyController {
    private static final String FILE = "data/faculty.txt";

    @FXML private TableView<Faculty> facultyTable;
    @FXML private TableColumn<Faculty, String> idCol;
    @FXML private TableColumn<Faculty, String> nameCol;
    @FXML private TableColumn<Faculty, String> designationCol;
    @FXML private TableColumn<Faculty, String> departmentCol;
    @FXML private TextField searchField;

    private final ObservableList<Faculty> facultyList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        designationCol.setCellValueFactory(new PropertyValueFactory<>("designation"));
        departmentCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        loadFaculty();
    }

    @FXML
    public void loadFaculty() {
        try {
            List<Faculty> list = FileManager.readAll(FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(Faculty::fromFileString)
                    .collect(Collectors.toList());
            facultyList.setAll(list);
            facultyTable.setItems(facultyList);
        } catch (Exception e) {
            showError("Failed to load faculty", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            facultyTable.setItems(facultyList);
            return;
        }
        facultyTable.setItems(facultyList.stream()
                .filter(f -> f.getId().toLowerCase().contains(q) || f.getName().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList)));
    }

    @FXML
    public void handleAdd() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can add faculty records.");
            return;
        }
        Faculty created = showDialog(null);
        if (created == null) return;
        if (FileManager.findById(FILE, created.getId()).isPresent()) {
            showError("Duplicate ID", "Faculty ID already exists.");
            return;
        }
        created.save();
        loadFaculty();
    }

    @FXML
    public void handleEdit() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can edit faculty records.");
            return;
        }
        Faculty selected = facultyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select faculty to edit.");
            return;
        }
        Faculty updated = showDialog(selected);
        if (updated == null) return;
        FileManager.updateRecord(FILE, selected.getId(), updated.toFileString());
        loadFaculty();
    }

    @FXML
    public void handleDelete() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can delete faculty records.");
            return;
        }
        Faculty selected = facultyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select faculty to delete.");
            return;
        }
        selected.delete();
        loadFaculty();
    }

    private Faculty showDialog(Faculty seed) {
        Dialog<Faculty> dialog = new Dialog<>();
        dialog.setTitle(seed == null ? "Add Faculty" : "Edit Faculty");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField id = new TextField(seed == null ? "" : seed.getId());
        TextField name = new TextField(seed == null ? "" : seed.getName());
        TextField email = new TextField(seed == null ? "" : seed.getEmail());
        TextField phone = new TextField(seed == null ? "" : seed.getPhone());
        TextField designation = new TextField(seed == null ? "Lecturer" : seed.getDesignation());
        TextField specialization = new TextField(seed == null ? "General" : seed.getSpecialization());
        TextField dept = new TextField(seed == null ? "CS" : seed.getDepartment());
        TextField courses = new TextField(seed == null ? "" : String.join(",", seed.getAssignedCourses()));

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("ID"), id);
        grid.addRow(1, new Label("Name"), name);
        grid.addRow(2, new Label("Email"), email);
        grid.addRow(3, new Label("Phone"), phone);
        grid.addRow(4, new Label("Designation"), designation);
        grid.addRow(5, new Label("Specialization"), specialization);
        grid.addRow(6, new Label("Department"), dept);
        grid.addRow(7, new Label("Courses (comma)"), courses);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (id.getText().isBlank() || name.getText().isBlank()) {
                showError("Validation", "ID and Name are required.");
                return null;
            }
            List<String> assigned = courses.getText().isBlank()
                    ? new ArrayList<>()
                    : List.of(courses.getText().split(","));
            return new Faculty(id.getText().trim(), name.getText().trim(), email.getText().trim(), phone.getText().trim(),
                    designation.getText().trim(), specialization.getText().trim(), dept.getText().trim(), new ArrayList<>(assigned));
        });

        return dialog.showAndWait().orElse(null);
    }

    private void showError(String title, String msg) {
        new Alert(Alert.AlertType.ERROR, title + " " + msg).showAndWait();
    }
}
