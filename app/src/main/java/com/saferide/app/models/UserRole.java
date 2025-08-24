package com.saferide.app.models;

/**
 * Enum representing the different user roles in the SafeRide system
 * Used for role-based authentication and dashboard routing
 */
public enum UserRole {
    PARENT("Parent", "Track children's location, receive alerts and notifications"),
    DRIVER("Driver", "Mark attendance, update journey status, report incidents"),
    ADMIN("School Administrator", "Manage routes, assign drivers, communicate with parents"),
    TRANSPORT_MANAGER("Transport Manager", "Oversee scheduling, monitor trips, ensure safety operations");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get UserRole from string value (for Firestore integration)
     */
    public static UserRole fromString(String role) {
        if (role == null) return null;
        
        try {
            return UserRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
