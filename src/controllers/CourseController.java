package controllers;

import filehandling.FileManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import models.Course;
import models.Enrollment;
import models.Student;
import security.SessionManager;
import security.SessionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CourseController {
    private static final String FILE = "data/courses.txt";

    @FXML private TableView<Course> courseTable;
    @FXML private TableColumn<Course, String> codeCol;
    @FXML private TableColumn<Course, String> nameCol;
    @FXML private TableColumn<Course, Integer> creditCol;
    @FXML private TableColumn<Course, String> facultyCol;
    @FXML private TextField searchField;
    @FXML private Button enrollBtn;

    private final ObservableList<Course> courses = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        codeCol.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        creditCol.setCellValueFactory(new PropertyValueFactory<>("creditHours"));
        facultyCol.setCellValueFactory(new PropertyValueFactory<>("assignedFacultyId"));
        if (enrollBtn != null) {
            boolean studentView = SessionManager.isStudent();
            enrollBtn.setVisible(studentView);
            enrollBtn.setManaged(studentView);
        }
        loadCourses();
    }

    @FXML
    public void loadCourses() {
        try {
            List<Course> list = FileManager.readAll(FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(Course::fromFileString)
                    .collect(Collectors.toList());
            courses.setAll(list);
            courseTable.setItems(courses);
        } catch (Exception e) {
            showError("Load failed", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            courseTable.setItems(courses);
            return;
        }
        courseTable.setItems(courses.stream()
                .filter(c -> c.getCourseCode().toLowerCase().contains(q) || c.getCourseName().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList)));
    }

    @FXML
    public void handleAdd() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can add courses.");
            return;
        }
        Course created = showDialog(null);
        if (created == null) return;
        if (FileManager.findById(FILE, created.getCourseCode()).isPresent()) {
            showError("Duplicate", "Course code already exists.");
            return;
        }
        created.save();
        loadCourses();
    }

    @FXML
    public void handleEdit() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can edit courses.");
            return;
        }
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select course to edit.");
            return;
        }
        Course updated = showDialog(selected);
        if (updated == null) return;
        FileManager.updateRecord(FILE, selected.getCourseCode(), updated.toFileString());
        loadCourses();
    }

    @FXML
    public void handleDelete() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can delete courses.");
            return;
        }
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select course to delete.");
            return;
        }
        selected.delete();
        loadCourses();
    }

    @FXML
    public void handleEnrollSelf() {
        if (!SessionManager.isStudent()) {
            showError("Access denied", "Only student role can self-enroll.");
            return;
        }
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a course to enroll.");
            return;
        }

        String studentId = SessionManager.getLinkedEntityId();
        if (studentId == null || studentId.isBlank()) {
            showError("Session issue", "Student profile link missing.");
            return;
        }

        boolean already = FileManager.readAll("data/enrollments.txt").stream()
                .filter(line -> !line.isBlank())
                .anyMatch(line -> {
                    String[] p = line.split("\\|");
                    return p.length >= 3 && p[1].equals(studentId) && p[2].equals(selected.getCourseCode()) && !"Dropped".equalsIgnoreCase(p[6]);
                });
        if (already) {
            showError("Already enrolled", "You are already enrolled in this course.");
            return;
        }

        Student student = FileManager.readAll("data/students.txt").stream()
                .filter(line -> line.startsWith(studentId + "|"))
                .findFirst()
                .map(Student::fromFileString)
                .orElse(null);
        if (student == null) {
            showError("Data error", "Student profile not found.");
            return;
        }

        String nextId = "ENR-" + String.format("%03d", FileManager.readAll("data/enrollments.txt").size() + 1);
        Enrollment enrollment = new Enrollment(nextId, student, selected, 0.0, LocalDate.now(), "Active");
        enrollment.save();
        new Alert(Alert.AlertType.INFORMATION, "Enrollment created for " + selected.getCourseCode()).showAndWait();
    }

    private Course showDialog(Course seed) {
        Dialog<Course> dialog = new Dialog<>();
        dialog.setTitle(seed == null ? "Add Course" : "Edit Course");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField code = new TextField(seed == null ? "" : seed.getCourseCode());
        TextField name = new TextField(seed == null ? "" : seed.getCourseName());
        TextField credit = new TextField(seed == null ? "3" : String.valueOf(seed.getCreditHours()));
        TextField faculty = new TextField(seed == null ? "FAC-001" : seed.getAssignedFacultyId());
        TextField dept = new TextField(seed == null ? "CS" : seed.getDepartment());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Code"), code);
        grid.addRow(1, new Label("Name"), name);
        grid.addRow(2, new Label("Credit Hours"), credit);
        grid.addRow(3, new Label("Faculty ID"), faculty);
        grid.addRow(4, new Label("Department"), dept);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                int ch = Integer.parseInt(credit.getText().trim());
                if (code.getText().isBlank() || name.getText().isBlank() || ch < 1 || ch > 4) {
                    showError("Validation", "Code/Name required and Credit Hours must be 1-4.");
                    return null;
                }
                return new Course(code.getText().trim(), name.getText().trim(), ch, faculty.getText().trim(), dept.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Validation", "Credit Hours must be numeric.");
                return null;
            }
        });

        Optional<Course> out = dialog.showAndWait();
        return out.orElse(null);
    }

    private void showError(String title, String msg) {
        new Alert(Alert.AlertType.ERROR, title + " " + msg).showAndWait();
    }
}
