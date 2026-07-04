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
import models.Student;
import security.SessionManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StudentController {
    private static final String FILE = "data/students.txt";

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> idCol;
    @FXML private TableColumn<Student, String> nameCol;
    @FXML private TableColumn<Student, String> rollCol;
    @FXML private TableColumn<Student, Double> cgpaCol;
    @FXML private TextField searchField;

    private final ObservableList<Student> students = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNo"));
        cgpaCol.setCellValueFactory(new PropertyValueFactory<>("cgpa"));
        loadStudents();
    }

    @FXML
    public void loadStudents() {
        try {
            List<Student> list = FileManager.readAll(FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(Student::fromFileString)
                    .collect(Collectors.toList());

            if (SessionManager.isStudent()) {
                String selfId = SessionManager.getLinkedEntityId();
                list = list.stream().filter(s -> s.getId().equals(selfId)).collect(Collectors.toList());
            }

            students.setAll(list);
            studentTable.setItems(students);
        } catch (Exception e) {
            showError("Failed to load students", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            studentTable.setItems(students);
            return;
        }
        ObservableList<Student> filtered = students.stream()
                .filter(s -> s.getId().toLowerCase().contains(q) || s.getName().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
        studentTable.setItems(filtered);
    }

    @FXML
    public void handleAdd() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can add student records.");
            return;
        }
        Student created = showStudentDialog(null);
        if (created == null) return;
        if (FileManager.findById(FILE, created.getId()).isPresent()) {
            showError("Duplicate ID", "This student ID already exists.");
            return;
        }
        created.save();
        loadStudents();
    }

    @FXML
    public void handleEdit() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can edit student records.");
            return;
        }
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a student to edit.");
            return;
        }
        Student updated = showStudentDialog(selected);
        if (updated == null) return;
        boolean ok = FileManager.updateRecord(FILE, selected.getId(), updated.toFileString());
        if (!ok) showError("Update failed", "Could not update selected student.");
        loadStudents();
    }

    @FXML
    public void handleDelete() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can delete student records.");
            return;
        }
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a student to delete.");
            return;
        }
        selected.delete();
        loadStudents();
    }

    private void showError(String title, String message) {
        new Alert(Alert.AlertType.ERROR, title + " " + message).showAndWait();
    }

    private Student showStudentDialog(Student seed) {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle(seed == null ? "Add Student" : "Edit Student");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField id = new TextField(seed == null ? "" : seed.getId());
        TextField name = new TextField(seed == null ? "" : seed.getName());
        TextField email = new TextField(seed == null ? "" : seed.getEmail());
        TextField phone = new TextField(seed == null ? "" : seed.getPhone());
        TextField rollNo = new TextField(seed == null ? "" : seed.getRollNo());
        TextField cgpa = new TextField(seed == null ? "" : String.valueOf(seed.getCgpa()));
        TextField semester = new TextField(seed == null ? "" : String.valueOf(seed.getSemester()));
        TextField program = new TextField(seed == null ? "Undergraduate" : seed.getProgramType());
        TextField dept = new TextField(seed == null ? "CS" : seed.getDepartment());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("ID"), id);
        grid.addRow(1, new Label("Name"), name);
        grid.addRow(2, new Label("Email"), email);
        grid.addRow(3, new Label("Phone"), phone);
        grid.addRow(4, new Label("Roll No"), rollNo);
        grid.addRow(5, new Label("CGPA"), cgpa);
        grid.addRow(6, new Label("Semester"), semester);
        grid.addRow(7, new Label("Program Type"), program);
        grid.addRow(8, new Label("Department"), dept);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                double cg = Double.parseDouble(cgpa.getText().trim());
                int sem = Integer.parseInt(semester.getText().trim());
                if (id.getText().isBlank() || name.getText().isBlank() || rollNo.getText().isBlank()) {
                    showError("Validation", "ID, Name and Roll No are required.");
                    return null;
                }
                if (cg < 0 || cg > 4 || sem < 1 || sem > 8) {
                    showError("Validation", "CGPA must be 0-4 and Semester must be 1-8.");
                    return null;
                }
                return new Student(id.getText().trim(), name.getText().trim(), email.getText().trim(), phone.getText().trim(),
                        rollNo.getText().trim(), cg, sem, program.getText().trim(), dept.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Validation", "CGPA and Semester must be numeric.");
                return null;
            }
        });

        Optional<Student> result = dialog.showAndWait();
        return result.orElse(null);
    }
}
