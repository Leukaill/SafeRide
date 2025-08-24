package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * User model class representing a user in the SafeRide system
 * Contains all user information and role-based properties
 */
public class User {
    private String uid;
    private String email;
    private String fullName;
    private String phoneNumber;
    private UserRole role;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp lastLoginAt;
    
    // Role-specific fields
    private String schoolId; // For all users associated with Ecole Les Hirondelles
    private String driverId; // For drivers, also used by parents to link to their driver
    private String routeId; // For drivers and parents
    
    // Default constructor for Firebase
    public User() {}

    public User(String uid, String email, String fullName, String phoneNumber, UserRole role) {
        this.uid = uid;
        this.email = email;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.isActive = true;
        this.createdAt = Timestamp.now();
        this.schoolId = "ecole_les_hirondelles_don_bosco"; // Default school ID
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Timestamp lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    /**
     * Convert User object to Map for Firestore
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("uid", uid);
        result.put("email", email);
        result.put("fullName", fullName);
        result.put("phoneNumber", phoneNumber);
        result.put("role", role != null ? role.name() : null);
        result.put("isActive", isActive);
        result.put("createdAt", createdAt);
        result.put("lastLoginAt", lastLoginAt);
        result.put("schoolId", schoolId);
        result.put("driverId", driverId);
        result.put("routeId", routeId);
        return result;
    }

    /**
     * Create User object from Firestore Map
     */
    public static User fromMap(Map<String, Object> map) {
        User user = new User();
        user.setUid((String) map.get("uid"));
        user.setEmail((String) map.get("email"));
        user.setFullName((String) map.get("fullName"));
        user.setPhoneNumber((String) map.get("phoneNumber"));
        user.setRole(UserRole.fromString((String) map.get("role")));
        user.setActive((Boolean) map.getOrDefault("isActive", true));
        user.setCreatedAt((Timestamp) map.get("createdAt"));
        user.setLastLoginAt((Timestamp) map.get("lastLoginAt"));
        user.setSchoolId((String) map.get("schoolId"));
        user.setDriverId((String) map.get("driverId"));
        user.setRouteId((String) map.get("routeId"));
        return user;
    }

    @Override
    public String toString() {
        return "User{" +
                "uid='" + uid + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}
