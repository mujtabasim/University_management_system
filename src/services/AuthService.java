package services;

import filehandling.FileManager;
import models.Role;
import models.User;
import security.PasswordHasher;

import java.util.Optional;

// Handles authentication logic (login + default users setup)
public class AuthService {

    private final UserService userService = new UserService();

    public AuthService() {
        seedDefaultUsers();
    }

    // Authenticates user using username and password
    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) return Optional.empty();

        User user = userOpt.get();
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) return Optional.empty();

        boolean ok = PasswordHasher.verify(password, user.getSalt(), user.getPasswordHash());
        return ok ? Optional.of(user) : Optional.empty();
    }

    // Creates default users if file is empty
    private void seedDefaultUsers() {
        FileManager.fileExists(UserService.USER_FILE);
        if (!FileManager.readAll(UserService.USER_FILE).isEmpty()) {
            return;
        }

        userService.saveUser(build("USR-001", "System Admin", "admin", "admin123", Role.ADMIN, "ADMIN"));
        userService.saveUser(build("USR-002", "Faculty User", "faculty", "faculty123", Role.FACULTY, "FAC-001"));
        userService.saveUser(build("USR-003", "Student User", "student", "student123", Role.STUDENT, "STU-001"));
    }

    // Builds a User object with hashed password
    private User build(String id, String name, String username, String rawPassword, Role role, String linkedEntityId) {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(rawPassword, salt);
        return new User(id, name, username, hash, salt, role, linkedEntityId, "ACTIVE");
    }
}