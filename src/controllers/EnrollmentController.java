package controllers;

import filehandling.FileManager;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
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
import javafx.scene.layout.GridPane;
import models.Course;
import models.Enrollment;
import models.Student;
import security.SessionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EnrollmentController {
    private static final String FILE = "data/enrollments.txt";

    @FXML private TableView<Enrollment> enrollmentTable;
    @FXML private TableColumn<Enrollment, String> idCol;
    @FXML private TableColumn<Enrollment, String> studentCol;
    @FXML private TableColumn<Enrollment, String> courseCol;
    @FXML private TableColumn<Enrollment, Double> gradeCol;
    @FXML private TableColumn<Enrollment, String> statusCol;
    @FXML private TextField searchField;

    private final ObservableList<Enrollment> enrollments = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEnrollmentId()));
        studentCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStudent().getId()));
        courseCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourse().getCourseCode()));
        gradeCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGrade()));
        statusCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus()));
        loadEnrollments();
    }

    @FXML
    public void loadEnrollments() {
        try {
            List<Student> students = FileManager.readAll("data/students.txt").stream()
                    .filter(line -> !line.isBlank())
                    .map(Student::fromFileString)
                    .collect(Collectors.toList());
            List<Course> courses = FileManager.readAll("data/courses.txt").stream()
                    .filter(line -> !line.isBlank())
                    .map(Course::fromFileString)
                    .collect(Collectors.toList());

            List<Enrollment> list = FileManager.readAll(FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(line -> parseEnrollment(line, students, courses))
                    .collect(Collectors.toList());

            if (SessionManager.isStudent()) {
                String selfId = SessionManager.getLinkedEntityId();
                list = list.stream().filter(e -> e.getStudent().getId().equals(selfId)).collect(Collectors.toList());
            } else if (SessionManager.isFaculty()) {
                String facultyId = SessionManager.getLinkedEntityId();
                list = list.stream().filter(e -> e.getCourse().getAssignedFacultyId().equals(facultyId)).collect(Collectors.toList());
            }

            enrollments.setAll(list);
            enrollmentTable.setItems(enrollments);
        } catch (Exception e) {
            showError("Load failed", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            enrollmentTable.setItems(enrollments);
            return;
        }
        enrollmentTable.setItems(enrollments.stream()
                .filter(e -> e.getEnrollmentId().toLowerCase().contains(q)
                        || e.getStudent().getId().toLowerCase().contains(q)
                        || e.getCourse().getCourseCode().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList)));
    }

    @FXML
    public void handleAdd() {
        if (!(SessionManager.isAdmin() || SessionManager.isFaculty())) {
            showError("Access denied", "Only admin/faculty can add enrollments from this screen.");
            return;
        }
        Enrollment created = showDialog(null);
        if (created == null) return;
        if (SessionManager.isFaculty() && !created.getCourse().getAssignedFacultyId().equals(SessionManager.getLinkedEntityId())) {
            showError("Access denied", "Faculty can only manage enrollments for assigned courses.");
            return;
        }
        if (FileManager.findById(FILE, created.getEnrollmentId()).isPresent()) {
            showError("Duplicate", "Enrollment ID already exists.");
            return;
        }
        created.save();
        loadEnrollments();
    }

    @FXML
    public void handleEdit() {
        if (!(SessionManager.isAdmin() || SessionManager.isFaculty())) {
            showError("Access denied", "Only admin/faculty can edit enrollments.");
            return;
        }
        Enrollment selected = enrollmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select enrollment to edit.");
            return;
        }
        Enrollment updated = showDialog(selected);
        if (updated == null) return;
        if (SessionManager.isFaculty() && !selected.getCourse().getAssignedFacultyId().equals(SessionManager.getLinkedEntityId())) {
            showError("Access denied", "Faculty can only edit enrollments in assigned courses.");
            return;
        }
        FileManager.updateRecord(FILE, selected.getEnrollmentId(), updated.toFileString());
        loadEnrollments();
    }

    @FXML
    public void handleDelete() {
        Enrollment selected = enrollmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select enrollment to delete.");
            return;
        }

        if (SessionManager.isStudent() && !selected.getStudent().getId().equals(SessionManager.getLinkedEntityId())) {
            showError("Access denied", "You can withdraw only your own enrollment.");
            return;
        }
        if (SessionManager.isFaculty() && !selected.getCourse().getAssignedFacultyId().equals(SessionManager.getLinkedEntityId())) {
            showError("Access denied", "Faculty can only remove enrollments in assigned courses.");
            return;
        }

        selected.delete();
        loadEnrollments();
    }

    private Enrollment showDialog(Enrollment seed) {
        Dialog<Enrollment> dialog = new Dialog<>();
        dialog.setTitle(seed == null ? "Add Enrollment" : "Edit Enrollment");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField id = new TextField(seed == null ? "" : seed.getEnrollmentId());
        TextField studentId = new TextField(seed == null ? "STU-001" : seed.getStudent().getId());
        TextField courseCode = new TextField(seed == null ? "CS-301" : seed.getCourse().getCourseCode());
        TextField grade = new TextField(seed == null ? "3.0" : String.valueOf(seed.getGrade()));
        TextField status = new TextField(seed == null ? "Active" : seed.getStatus());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Enrollment ID"), id);
        grid.addRow(1, new Label("Student ID"), studentId);
        grid.addRow(2, new Label("Course Code"), courseCode);
        grid.addRow(3, new Label("Grade (0-4)"), grade);
        grid.addRow(4, new Label("Status"), status);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                Student s = findStudent(studentId.getText().trim());
                Course c = findCourse(courseCode.getText().trim());
                double g = Double.parseDouble(grade.getText().trim());
                if (s == null || c == null || id.getText().isBlank() || g < 0 || g > 4) {
                    showError("Validation", "Use valid Student/Course IDs and grade between 0 and 4.");
                    return null;
                }
                return new Enrollment(id.getText().trim(), s, c, g, LocalDate.now(), status.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Validation", "Grade must be numeric.");
                return null;
            }
        });
        Optional<Enrollment> out = dialog.showAndWait();
        return out.orElse(null);
    }

    private Enrollment parseEnrollment(String line, List<Student> students, List<Course> courses) {
        String[] p = line.split("\\|");
        Student student = students.stream().filter(s -> s.getId().equals(p[1])).findFirst().orElse(findStudent(p[1]));
        Course course = courses.stream().filter(c -> c.getCourseCode().equals(p[2])).findFirst().orElse(findCourse(p[2]));
        return Enrollment.fromFileString(line, student, course);
    }

    private Student findStudent(String id) {
        return FileManager.readAll("data/students.txt").stream()
                .filter(line -> line.startsWith(id + "|"))
                .findFirst()
                .map(Student::fromFileString)
                .orElse(null);
    }

    private Course findCourse(String code) {
        return FileManager.readAll("data/courses.txt").stream()
                .filter(line -> line.startsWith(code + "|"))
                .findFirst()
                .map(Course::fromFileString)
                .orElse(null);
    }

    private void showError(String title, String msg) {
        new Alert(Alert.AlertType.ERROR, title + " " + msg).showAndWait();
    }
}
