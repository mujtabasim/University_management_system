package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.User;
import security.SessionManager;
import services.AuthService;

import java.io.IOException;
import java.util.Optional;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        Optional<User> user = authService.authenticate(username, password);
        if (user.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Invalid credentials or inactive account.").showAndWait();
            return;
        }

        SessionManager.setCurrentUser(user.get());

        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/fxml/main.fxml")), 1200, 720);
            scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("University Management System");
            stage.show();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open main screen: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleExit() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }
}
