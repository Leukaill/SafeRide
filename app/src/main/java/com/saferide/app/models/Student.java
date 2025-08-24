package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Student model representing a student in the SafeRide system
 * Contains student information, parent links, and transport assignments
 */
public class Student {
    private String studentId;
    private String fullName;
    private String className;
    private String studentNumber; // School student ID
    private String parentId; // Primary parent/guardian
    private List<String> additionalParentIds; // Secondary parents/guardians
    private String routeId; // Assigned bus route
    private String busId; // Assigned bus
    private Location pickupLocation;
    private Location dropoffLocation;
    private String pickupTime; // Expected pickup time
    private String dropoffTime; // Expected dropoff time
    private StudentStatus status;
    private String schoolId;
    private String emergencyContact;
    private String emergencyPhone;
    private String medicalNotes;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp lastUpdated;

    // Default constructor for Firebase
    public Student() {}

    public Student(String studentId, String fullName, String className, String studentNumber, 
                   String parentId, String schoolId) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.className = className;
        this.studentNumber = studentNumber;
        this.parentId = parentId;
        this.schoolId = schoolId;
        this.status = StudentStatus.WAITING_FOR_PICKUP;
        this.isActive = true;
        this.createdAt = Timestamp.now();
        this.lastUpdated = Timestamp.now();
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getParentId() { return parentId; }
    public void setParentId(String parentId) { this.parentId = parentId; }

    public List<String> getAdditionalParentIds() { return additionalParentIds; }
    public void setAdditionalParentIds(List<String> additionalParentIds) { 
        this.additionalParentIds = additionalParentIds; 
    }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public String getBusId() { return busId; }
    public void setBusId(String busId) { this.busId = busId; }

    public Location getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(Location pickupLocation) { this.pickupLocation = pickupLocation; }

    public Location getDropoffLocation() { return dropoffLocation; }
    public void setDropoffLocation(Location dropoffLocation) { this.dropoffLocation = dropoffLocation; }

    public String getPickupTime() { return pickupTime; }
    public void setPickupTime(String pickupTime) { this.pickupTime = pickupTime; }

    public String getDropoffTime() { return dropoffTime; }
    public void setDropoffTime(String dropoffTime) { this.dropoffTime = dropoffTime; }

    public StudentStatus getStatus() { return status; }
    public void setStatus(StudentStatus status) { 
        this.status = status;
        this.lastUpdated = Timestamp.now();
    }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }

    public String getMedicalNotes() { return medicalNotes; }
    public void setMedicalNotes(String medicalNotes) { this.medicalNotes = medicalNotes; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    /**
     * Convert Student object to Map for Firestore
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("studentId", studentId);
        result.put("fullName", fullName);
        result.put("className", className);
        result.put("studentNumber", studentNumber);
        result.put("parentId", parentId);
        result.put("additionalParentIds", additionalParentIds);
        result.put("routeId", routeId);
        result.put("busId", busId);
        result.put("pickupLocation", pickupLocation != null ? pickupLocation.toMap() : null);
        result.put("dropoffLocation", dropoffLocation != null ? dropoffLocation.toMap() : null);
        result.put("pickupTime", pickupTime);
        result.put("dropoffTime", dropoffTime);
        result.put("status", status != null ? status.name() : null);
        result.put("schoolId", schoolId);
        result.put("emergencyContact", emergencyContact);
        result.put("emergencyPhone", emergencyPhone);
        result.put("medicalNotes", medicalNotes);
        result.put("isActive", isActive);
        result.put("createdAt", createdAt);
        result.put("lastUpdated", lastUpdated);
        return result;
    }

    /**
     * Create Student object from Firestore Map
     */
    @SuppressWarnings("unchecked")
    public static Student fromMap(Map<String, Object> map) {
        Student student = new Student();
        student.setStudentId((String) map.get("studentId"));
        student.setFullName((String) map.get("fullName"));
        student.setClassName((String) map.get("className"));
        student.setStudentNumber((String) map.get("studentNumber"));
        student.setParentId((String) map.get("parentId"));
        student.setAdditionalParentIds((List<String>) map.get("additionalParentIds"));
        student.setRouteId((String) map.get("routeId"));
        student.setBusId((String) map.get("busId"));
        
        // Handle pickup location
        Map<String, Object> pickupLocationMap = (Map<String, Object>) map.get("pickupLocation");
        if (pickupLocationMap != null) {
            student.setPickupLocation(Location.fromMap(pickupLocationMap));
        }
        
        // Handle dropoff location
        Map<String, Object> dropoffLocationMap = (Map<String, Object>) map.get("dropoffLocation");
        if (dropoffLocationMap != null) {
            student.setDropoffLocation(Location.fromMap(dropoffLocationMap));
        }
        
        student.setPickupTime((String) map.get("pickupTime"));
        student.setDropoffTime((String) map.get("dropoffTime"));
        student.setStatus(StudentStatus.fromString((String) map.get("status")));
        student.setSchoolId((String) map.get("schoolId"));
        student.setEmergencyContact((String) map.get("emergencyContact"));
        student.setEmergencyPhone((String) map.get("emergencyPhone"));
        student.setMedicalNotes((String) map.get("medicalNotes"));
        student.setActive((Boolean) map.getOrDefault("isActive", true));
        student.setCreatedAt((Timestamp) map.get("createdAt"));
        student.setLastUpdated((Timestamp) map.get("lastUpdated"));
        
        return student;
    }

    public enum StudentStatus {
        WAITING_FOR_PICKUP("Waiting for Pickup"),
        ON_BUS("On Bus"),
        AT_SCHOOL("At School"),
        WAITING_FOR_DROPOFF("Waiting for Dropoff"),
        DROPPED_OFF("Dropped Off"),
        ABSENT("Absent"),
        EMERGENCY("Emergency");

        private final String displayName;

        StudentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static StudentStatus fromString(String status) {
            if (status == null) return WAITING_FOR_PICKUP;
            
            try {
                return StudentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return WAITING_FOR_PICKUP;
            }
        }
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", className='" + className + '\'' +
                ", status=" + status +
                '}';
    }
}
