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
import models.Department;
import security.SessionManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DepartmentController {
    private static final String FILE = "data/departments.txt";

    @FXML private TableView<Department> departmentTable;
    @FXML private TableColumn<Department, String> idCol;
    @FXML private TableColumn<Department, String> nameCol;
    @FXML private TableColumn<Department, String> hodCol;
    @FXML private TableColumn<Department, Integer> studentsCol;
    @FXML private TextField searchField;

    private final ObservableList<Department> departments = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("deptId"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("deptName"));
        hodCol.setCellValueFactory(new PropertyValueFactory<>("hodId"));
        studentsCol.setCellValueFactory(new PropertyValueFactory<>("totalStudents"));
        loadDepartments();
    }

    @FXML
    public void loadDepartments() {
        try {
            List<Department> list = FileManager.readAll(FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(Department::fromFileString)
                    .collect(Collectors.toList());
            departments.setAll(list);
            departmentTable.setItems(departments);
        } catch (Exception e) {
            showError("Load failed", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            departmentTable.setItems(departments);
            return;
        }
        departmentTable.setItems(departments.stream()
                .filter(d -> d.getDeptId().toLowerCase().contains(q) || d.getDeptName().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList)));
    }

    @FXML
    public void handleAdd() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can add departments.");
            return;
        }
        Department created = showDialog(null);
        if (created == null) return;
        if (FileManager.findById(FILE, created.getDeptId()).isPresent()) {
            showError("Duplicate", "Department ID already exists.");
            return;
        }
        created.save();
        loadDepartments();
    }

    @FXML
    public void handleEdit() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can edit departments.");
            return;
        }
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select department to edit.");
            return;
        }
        String oldId = selected.getDeptId() == null ? "" : selected.getDeptId().trim();
        Department updated = showDialog(selected);
        if (updated == null) return;

        boolean ok = FileManager.updateRecord(FILE, oldId, updated.toFileString());
        if (!ok) {
            showError("Update failed", "Could not update selected department record.");
            return;
        }
        loadDepartments();
    }

    @FXML
    public void handleDelete() {
        if (!(SessionManager.isAdmin() || SessionManager.isStudent() || SessionManager.isFaculty())) {
            showError("Access denied", "Invalid role.");
            return;
        }
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can delete departments.");
            return;
        }
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select department to delete.");
            return;
        }
        selected.delete();
        loadDepartments();
    }

    private Department showDialog(Department seed) {
        Dialog<Department> dialog = new Dialog<>();
        dialog.setTitle(seed == null ? "Add Department" : "Edit Department");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField id = new TextField(seed == null ? "" : seed.getDeptId());
        TextField name = new TextField(seed == null ? "" : seed.getDeptName());
        TextField hod = new TextField(seed == null ? "FAC-001" : seed.getHodId());
        TextField total = new TextField(seed == null ? "0" : String.valueOf(seed.getTotalStudents()));

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Department ID"), id);
        grid.addRow(1, new Label("Department Name"), name);
        grid.addRow(2, new Label("HOD Faculty ID"), hod);
        grid.addRow(3, new Label("Total Students"), total);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                int t = Integer.parseInt(total.getText().trim());
                if (id.getText().isBlank() || name.getText().isBlank() || t < 0) {
                    showError("Validation", "Valid ID, name and non-negative student count required.");
                    return null;
                }
                return new Department(id.getText().trim(), name.getText().trim(), hod.getText().trim(), t);
            } catch (NumberFormatException ex) {
                showError("Validation", "Total students must be numeric.");
                return null;
            }
        });

        Optional<Department> out = dialog.showAndWait();
        return out.orElse(null);
    }

    private void showError(String title, String msg) {
        new Alert(Alert.AlertType.ERROR, title + " " + msg).showAndWait();
    }
}
