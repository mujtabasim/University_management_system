package security;

import models.Role;
import models.User;

// Manages the currently logged-in user session
public class SessionManager {
    private static User currentUser;

    private SessionManager() {} // Prevent instantiation

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static Role getRole() {
        return currentUser == null ? null : currentUser.getRole();
    }

    public static String getLinkedEntityId() {
        return currentUser == null ? null : currentUser.getLinkedEntityId();
    }

    public static boolean isAdmin() {
        return getRole() == Role.ADMIN;
    }

    public static boolean isFaculty() {
        return getRole() == Role.FACULTY;
    }

    public static boolean isStudent() {
        return getRole() == Role.STUDENT;
    }

    public static void clear() {
        currentUser = null;
    }
}