package models;

// Represents a system user (login account)
public class User {
    private String userId;
    private String fullName;
    private String username;
    private String passwordHash;
    private String salt;
    private Role role;
    private String linkedEntityId;
    private String status;

    public User(String userId, String fullName, String username, String passwordHash, String salt,
                Role role, String linkedEntityId, String status) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.linkedEntityId = linkedEntityId;
        this.status = status;
    }

    // Convert user object into file storage format
    public String toFileString() {
        return String.join("|", userId, fullName, username, passwordHash, salt,
                role.name(), linkedEntityId == null ? "" : linkedEntityId, status);
    }

    // Create User object from file record
    public static User fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 8) throw new IllegalArgumentException("Invalid user record: " + line);
        return new User(p[0], p[1], p[2], p[3], p[4], Role.valueOf(p[5]), p[6], p[7]);
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public Role getRole() { return role; }
    public String getLinkedEntityId() { return linkedEntityId; }
    public String getStatus() { return status; }

    // Create a new User object with updated password
    public User withPassword(String newHash, String newSalt) {
        return new User(userId, fullName, username, newHash, newSalt, role, linkedEntityId, status);
    }

    // Create a new User object with updated status
    public User withStatus(String newStatus) {
        return new User(userId, fullName, username, passwordHash, salt, role, linkedEntityId, newStatus);
    }
}