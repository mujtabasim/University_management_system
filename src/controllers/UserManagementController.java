package controllers;

import filehandling.FileManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Faculty;
import models.Role;
import models.Student;
import models.User;
import security.PasswordHasher;
import security.SessionManager;
import services.UserService;

import java.util.List;
import java.util.stream.Collectors;

public class UserManagementController {
    private final UserService userService = new UserService();
    private final ObservableList<User> users = FXCollections.observableArrayList();

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, String> idCol;
    @FXML private TableColumn<User, String> nameCol;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, Role> roleCol;
    @FXML private TableColumn<User, String> linkedCol;
    @FXML private TableColumn<User, String> statusCol;

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleCombo;
    @FXML private TextField linkedIdField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private Button createUserBtn;
    @FXML private Label fullNameErrorLabel;
    @FXML private Label usernameErrorLabel;
    @FXML private Label passwordErrorLabel;
    @FXML private Label roleErrorLabel;
    @FXML private Label linkedIdErrorLabel;
    @FXML private Label selectedUserIdValue;
    @FXML private Label selectedFullNameValue;
    @FXML private Label selectedUsernameValue;
    @FXML private Label selectedRoleValue;
    @FXML private Label selectedStatusValue;
    @FXML private Label selectedLinkedIdValue;
    @FXML private Label selectedLinkedNameValue;
    @FXML private Label selectedEmailValue;
    @FXML private Label selectedPhoneValue;
    @FXML private Label selectedExtraValue;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        linkedCol.setCellValueFactory(new PropertyValueFactory<>("linkedEntityId"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        roleCombo.setItems(FXCollections.observableArrayList(Role.STUDENT, Role.FACULTY));
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "LOCKED"));
        statusCombo.setValue("ACTIVE");
        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> populateSelectedDetails(newVal));

        // Inline validation updates create button state and field errors in real time.
        fullNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm(false));
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm(false));
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> validateForm(false));
        linkedIdField.textProperty().addListener((obs, oldVal, newVal) -> validateForm(false));
        roleCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm(false));

        if (!SessionManager.isAdmin()) {
            statusLabel.setText("Access denied. Only admin can manage users.");
            userTable.setDisable(true);
            return;
        }
        loadUsers();
        validateForm(false);
    }

    @FXML
    public void loadUsers() {
        List<User> list = userService.getAllUsers();
        users.setAll(list);
        userTable.setItems(users);
        populateSelectedDetails(null);
        statusLabel.setText("Loaded " + list.size() + " user accounts.");
    }

    @FXML
    public void handleSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            userTable.setItems(users);
            return;
        }
        userTable.setItems(users.stream()
                .filter(u -> u.getUsername().toLowerCase().contains(q)
                        || u.getFullName().toLowerCase().contains(q)
                        || u.getRole().name().toLowerCase().contains(q))
                .collect(Collectors.toCollection(FXCollections::observableArrayList)));
    }

    @FXML
    public void handleCreateUser() {
        if (!SessionManager.isAdmin()) {
            showError("Access denied", "Only admin can create accounts.");
            return;
        }

        if (!validateForm(true)) {
            statusLabel.setText("Please correct highlighted fields before creating user.");
            return;
        }

        String fullName = getText(fullNameField);
        String username = getText(usernameField).toLowerCase();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        Role role = roleCombo.getValue();
        String linkedId = getText(linkedIdField);
        String status = statusCombo.getValue() == null ? "ACTIVE" : statusCombo.getValue();

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);
        User user = new User(userService.nextUserId(), fullName, username, hash, salt, role, linkedId, status);
        userService.saveUser(user);
        userService.writeAudit(SessionManager.getCurrentUser().getUsername(), "CREATE_USER", username + "|" + role.name());
        loadUsers();
        clearForm();
        statusLabel.setText("User account created for " + username + ".");
    }

    @FXML
    public void handleToggleStatus() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a user first.");
            return;
        }
        String nextStatus = "ACTIVE".equalsIgnoreCase(selected.getStatus()) ? "LOCKED" : "ACTIVE";
        User updated = selected.withStatus(nextStatus);
        userService.updateUser(selected.getUserId(), updated);
        userService.writeAudit(SessionManager.getCurrentUser().getUsername(), "TOGGLE_USER_STATUS", selected.getUsername() + "|" + nextStatus);
        loadUsers();
        statusLabel.setText("Status updated to " + nextStatus + " for " + selected.getUsername() + ".");
    }

    @FXML
    public void handleResetPassword() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a user first.");
            return;
        }
        String newPassword = passwordField.getText() == null ? "" : passwordField.getText();
        if (newPassword.isBlank()) {
            showError("Validation", "Enter new password in password field.");
            return;
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(newPassword, salt);
        User updated = selected.withPassword(hash, salt);
        userService.updateUser(selected.getUserId(), updated);
        userService.writeAudit(SessionManager.getCurrentUser().getUsername(), "RESET_PASSWORD", selected.getUsername());
        loadUsers();
        passwordField.clear();
        statusLabel.setText("Password reset for " + selected.getUsername() + ".");
    }

    @FXML
    public void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Select a user first.");
            return;
        }
        if ("admin".equalsIgnoreCase(selected.getUsername())) {
            showError("Protected", "Default admin account cannot be deleted.");
            return;
        }
        userService.deleteUser(selected.getUserId());
        userService.writeAudit(SessionManager.getCurrentUser().getUsername(), "DELETE_USER", selected.getUsername());
        loadUsers();
        statusLabel.setText("Deleted account: " + selected.getUsername());
    }

    private boolean isLinkedEntityValid(Role role, String linkedId) {
        if (role == Role.STUDENT) {
            return FileManager.findById("data/students.txt", linkedId).isPresent();
        }
        if (role == Role.FACULTY) {
            return FileManager.findById("data/faculty.txt", linkedId).isPresent();
        }
        return false;
    }

    private String getText(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void clearForm() {
        fullNameField.clear();
        usernameField.clear();
        passwordField.clear();
        linkedIdField.clear();
        roleCombo.getSelectionModel().clearSelection();
        statusCombo.setValue("ACTIVE");
        clearErrorLabels();
        validateForm(false);
    }

    private boolean validateForm(boolean showMessages) {
        String fullName = getText(fullNameField);
        String username = getText(usernameField).toLowerCase();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        Role role = roleCombo.getValue();
        String linkedId = getText(linkedIdField);

        clearErrorLabels();
        clearFieldStates();

        boolean valid = true;

        if (fullName.isBlank()) {
            markInvalid(fullNameField, fullNameErrorLabel, "Full name is required.", showMessages);
            valid = false;
        }

        if (username.isBlank()) {
            markInvalid(usernameField, usernameErrorLabel, "Username is required.", showMessages);
            valid = false;
        } else if (username.length() < 4) {
            markInvalid(usernameField, usernameErrorLabel, "Username must be at least 4 characters.", showMessages);
            valid = false;
        } else if (userService.usernameExists(username)) {
            markInvalid(usernameField, usernameErrorLabel, "Username already exists.", showMessages);
            valid = false;
        }

        if (password.isBlank()) {
            markInvalid(passwordField, passwordErrorLabel, "Password is required.", showMessages);
            valid = false;
        } else if (password.length() < 6) {
            markInvalid(passwordField, passwordErrorLabel, "Password must be at least 6 characters.", showMessages);
            valid = false;
        }

        if (role == null) {
            markInvalid(roleCombo, roleErrorLabel, "Select role.", showMessages);
            valid = false;
        }

        if (linkedId.isBlank()) {
            markInvalid(linkedIdField, linkedIdErrorLabel, "Linked ID is required.", showMessages);
            valid = false;
        } else if (role != null && !isLinkedEntityValid(role, linkedId)) {
            markInvalid(linkedIdField, linkedIdErrorLabel, "Linked ID not found.", showMessages);
            valid = false;
        } else if (userService.findByLinkedEntityId(linkedId).isPresent()) {
            markInvalid(linkedIdField, linkedIdErrorLabel, "Linked ID already mapped.", showMessages);
            valid = false;
        }

        if (createUserBtn != null) {
            createUserBtn.setDisable(!valid);
        }
        return valid;
    }

    private void markInvalid(javafx.scene.control.Control field, Label errorLabel, String message, boolean showMessages) {
        if (!field.getStyleClass().contains("invalid-field")) {
            field.getStyleClass().add("invalid-field");
        }
        if (showMessages) {
            errorLabel.setText(message);
        }
    }

    private void clearFieldStates() {
        fullNameField.getStyleClass().remove("invalid-field");
        usernameField.getStyleClass().remove("invalid-field");
        passwordField.getStyleClass().remove("invalid-field");
        linkedIdField.getStyleClass().remove("invalid-field");
        roleCombo.getStyleClass().remove("invalid-field");
    }

    private void clearErrorLabels() {
        fullNameErrorLabel.setText(" ");
        usernameErrorLabel.setText(" ");
        passwordErrorLabel.setText(" ");
        roleErrorLabel.setText(" ");
        linkedIdErrorLabel.setText(" ");
    }

    private void populateSelectedDetails(User user) {
        if (user == null) {
            selectedUserIdValue.setText("-");
            selectedFullNameValue.setText("-");
            selectedUsernameValue.setText("-");
            selectedRoleValue.setText("-");
            selectedStatusValue.setText("-");
            selectedLinkedIdValue.setText("-");
            selectedLinkedNameValue.setText("-");
            selectedEmailValue.setText("-");
            selectedPhoneValue.setText("-");
            selectedExtraValue.setText("-");
            return;
        }

        selectedUserIdValue.setText(user.getUserId());
        selectedFullNameValue.setText(user.getFullName());
        selectedUsernameValue.setText(user.getUsername());
        selectedRoleValue.setText(user.getRole().name());
        selectedStatusValue.setText(user.getStatus());
        selectedLinkedIdValue.setText(user.getLinkedEntityId());

        if (user.getRole() == Role.STUDENT) {
            Student s = FileManager.findById("data/students.txt", user.getLinkedEntityId())
                    .map(Student::fromFileString)
                    .orElse(null);
            if (s != null) {
                selectedLinkedNameValue.setText(s.getName());
                selectedEmailValue.setText(s.getEmail());
                selectedPhoneValue.setText(s.getPhone());
                selectedExtraValue.setText("Roll: " + s.getRollNo() + " | Dept: " + s.getDepartment());
                return;
            }
        }

        if (user.getRole() == Role.FACULTY) {
            Faculty f = FileManager.findById("data/faculty.txt", user.getLinkedEntityId())
                    .map(Faculty::fromFileString)
                    .orElse(null);
            if (f != null) {
                selectedLinkedNameValue.setText(f.getName());
                selectedEmailValue.setText(f.getEmail());
                selectedPhoneValue.setText(f.getPhone());
                selectedExtraValue.setText("Designation: " + f.getDesignation() + " | Dept: " + f.getDepartment());
                return;
            }
        }

        selectedLinkedNameValue.setText("Not found");
        selectedEmailValue.setText("Not found");
        selectedPhoneValue.setText("Not found");
        selectedExtraValue.setText("Linked profile missing");
    }

    private void showError(String title, String message) {
        new Alert(Alert.AlertType.ERROR, title + " " + message).showAndWait();
    }
}
