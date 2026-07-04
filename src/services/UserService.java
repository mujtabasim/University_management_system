package services;

import filehandling.FileManager;
import models.User;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Provides user management operations (CRUD + search)
public class UserService {

    public static final String USER_FILE = "data/users.txt";

    // Load all users from file
    public List<User> getAllUsers() {
        return FileManager.readAll(USER_FILE).stream()
                .filter(line -> !line.isBlank())
                .map(User::fromFileString)
                .collect(Collectors.toList());
    }

    // Find user by username
    public Optional<User> findByUsername(String username) {
        String target = username == null ? "" : username.trim().toLowerCase();
        return getAllUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(target))
                .findFirst();
    }

    // Check if username already exists
    public boolean usernameExists(String username) {
        return findByUsername(username).isPresent();
    }

    // Find user linked to a specific entity (student/faculty/admin id)
    public Optional<User> findByLinkedEntityId(String linkedEntityId) {
        return getAllUsers().stream()
                .filter(u -> u.getLinkedEntityId() != null &&
                        u.getLinkedEntityId().equalsIgnoreCase(linkedEntityId))
                .findFirst();
    }

    // Save new user to file
    public void saveUser(User user) {
        FileManager.saveRecord(USER_FILE, user.toFileString());
    }

    // Update existing user record
    public boolean updateUser(String userId, User updated) {
        return FileManager.updateRecord(USER_FILE, userId, updated.toFileString());
    }

    // Delete user by ID
    public boolean deleteUser(String userId) {
        return FileManager.deleteRecord(USER_FILE, userId);
    }

    // Generate next user ID
    public String nextUserId() {
        int next = getAllUsers().size() + 1;
        return "USR-" + String.format("%03d", next);
    }

    // Write audit log entry
    public void writeAudit(String actor, String action, String details) {
        String record = String.join("|",
                String.valueOf(System.currentTimeMillis()), actor, action, details);
        FileManager.saveRecord("data/audit_log.txt", record);
    }
}