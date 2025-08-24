package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Trip model representing a bus trip in the SafeRide system
 * Contains trip information, status, and student attendance
 */
public class Trip {
    private String tripId;
    private String routeId;
    private String busId;
    private String driverId;
    private TripType type; // PICKUP or DROPOFF
    private TripStatus status;
    private Timestamp scheduledStartTime;
    private Timestamp actualStartTime;
    private Timestamp scheduledEndTime;
    private Timestamp actualEndTime;
    private List<String> studentIds; // Students assigned to this trip
    private List<String> attendedStudentIds; // Students who actually attended
    private Location startLocation;
    private Location endLocation;
    private Location currentLocation;
    private String schoolId;
    private String notes;
    private List<String> incidents; // Incident IDs related to this trip
    private double totalDistance; // Trip distance in meters
    private long duration; // Trip duration in milliseconds
    private Timestamp createdAt;
    private Timestamp lastUpdated;

    // Default constructor for Firebase
    public Trip() {}

    public Trip(String tripId, String routeId, String busId, String driverId, 
                TripType type, String schoolId) {
        this.tripId = tripId;
        this.routeId = routeId;
        this.busId = busId;
        this.driverId = driverId;
        this.type = type;
        this.schoolId = schoolId;
        this.status = TripStatus.SCHEDULED;
        this.createdAt = Timestamp.now();
        this.lastUpdated = Timestamp.now();
    }

    // Getters and Setters
    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public String getBusId() { return busId; }
    public void setBusId(String busId) { this.busId = busId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public TripType getType() { return type; }
    public void setType(TripType type) { this.type = type; }

    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { 
        this.status = status;
        this.lastUpdated = Timestamp.now();
    }

    public Timestamp getScheduledStartTime() { return scheduledStartTime; }
    public void setScheduledStartTime(Timestamp scheduledStartTime) { 
        this.scheduledStartTime = scheduledStartTime; 
    }

    public Timestamp getActualStartTime() { return actualStartTime; }
    public void setActualStartTime(Timestamp actualStartTime) { 
        this.actualStartTime = actualStartTime; 
    }

    public Timestamp getScheduledEndTime() { return scheduledEndTime; }
    public void setScheduledEndTime(Timestamp scheduledEndTime) { 
        this.scheduledEndTime = scheduledEndTime; 
    }

    public Timestamp getActualEndTime() { return actualEndTime; }
    public void setActualEndTime(Timestamp actualEndTime) { 
        this.actualEndTime = actualEndTime; 
    }

    public List<String> getStudentIds() { return studentIds; }
    public void setStudentIds(List<String> studentIds) { this.studentIds = studentIds; }

    public List<String> getAttendedStudentIds() { return attendedStudentIds; }
    public void setAttendedStudentIds(List<String> attendedStudentIds) { 
        this.attendedStudentIds = attendedStudentIds; 
    }

    public Location getStartLocation() { return startLocation; }
    public void setStartLocation(Location startLocation) { this.startLocation = startLocation; }

    public Location getEndLocation() { return endLocation; }
    public void setEndLocation(Location endLocation) { this.endLocation = endLocation; }

    public Location getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Location currentLocation) { this.currentLocation = currentLocation; }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<String> getIncidents() { return incidents; }
    public void setIncidents(List<String> incidents) { this.incidents = incidents; }

    public double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(double totalDistance) { this.totalDistance = totalDistance; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    /**
     * Start the trip - sets actual start time and changes status
     */
    public void startTrip(Location startLocation) {
        this.actualStartTime = Timestamp.now();
        this.startLocation = startLocation;
        this.currentLocation = startLocation;
        this.status = TripStatus.IN_PROGRESS;
        this.lastUpdated = Timestamp.now();
    }

    /**
     * End the trip - sets actual end time, calculates duration and changes status
     */
    public void endTrip(Location endLocation) {
        this.actualEndTime = Timestamp.now();
        this.endLocation = endLocation;
        this.currentLocation = endLocation;
        this.status = TripStatus.COMPLETED;
        
        // Calculate duration
        if (actualStartTime != null && actualEndTime != null) {
            this.duration = actualEndTime.toDate().getTime() - actualStartTime.toDate().getTime();
        }
        
        // Calculate total distance
        if (startLocation != null && endLocation != null) {
            this.totalDistance = startLocation.distanceTo(endLocation);
        }
        
        this.lastUpdated = Timestamp.now();
    }

    /**
     * Check if the trip is delayed (actual time vs scheduled time)
     */
    public boolean isDelayed() {
        if (scheduledStartTime == null) return false;
        
        Timestamp compareTime = actualStartTime != null ? actualStartTime : Timestamp.now();
        return compareTime.toDate().getTime() > scheduledStartTime.toDate().getTime();
    }

    /**
     * Get delay in minutes
     */
    public long getDelayInMinutes() {
        if (!isDelayed()) return 0;
        
        Timestamp compareTime = actualStartTime != null ? actualStartTime : Timestamp.now();
        long delayMs = compareTime.toDate().getTime() - scheduledStartTime.toDate().getTime();
        return delayMs / (1000 * 60); // Convert to minutes
    }

    /**
     * Convert Trip object to Map for Firestore
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("tripId", tripId);
        result.put("routeId", routeId);
        result.put("busId", busId);
        result.put("driverId", driverId);
        result.put("type", type != null ? type.name() : null);
        result.put("status", status != null ? status.name() : null);
        result.put("scheduledStartTime", scheduledStartTime);
        result.put("actualStartTime", actualStartTime);
        result.put("scheduledEndTime", scheduledEndTime);
        result.put("actualEndTime", actualEndTime);
        result.put("studentIds", studentIds);
        result.put("attendedStudentIds", attendedStudentIds);
        result.put("startLocation", startLocation != null ? startLocation.toMap() : null);
        result.put("endLocation", endLocation != null ? endLocation.toMap() : null);
        result.put("currentLocation", currentLocation != null ? currentLocation.toMap() : null);
        result.put("schoolId", schoolId);
        result.put("notes", notes);
        result.put("incidents", incidents);
        result.put("totalDistance", totalDistance);
        result.put("duration", duration);
        result.put("createdAt", createdAt);
        result.put("lastUpdated", lastUpdated);
        return result;
    }

    /**
     * Create Trip object from Firestore Map
     */
    @SuppressWarnings("unchecked")
    public static Trip fromMap(Map<String, Object> map) {
        Trip trip = new Trip();
        trip.setTripId((String) map.get("tripId"));
        trip.setRouteId((String) map.get("routeId"));
        trip.setBusId((String) map.get("busId"));
        trip.setDriverId((String) map.get("driverId"));
        trip.setType(TripType.fromString((String) map.get("type")));
        trip.setStatus(TripStatus.fromString((String) map.get("status")));
        trip.setScheduledStartTime((Timestamp) map.get("scheduledStartTime"));
        trip.setActualStartTime((Timestamp) map.get("actualStartTime"));
        trip.setScheduledEndTime((Timestamp) map.get("scheduledEndTime"));
        trip.setActualEndTime((Timestamp) map.get("actualEndTime"));
        trip.setStudentIds((List<String>) map.get("studentIds"));
        trip.setAttendedStudentIds((List<String>) map.get("attendedStudentIds"));
        
        // Handle locations
        Map<String, Object> startLocationMap = (Map<String, Object>) map.get("startLocation");
        if (startLocationMap != null) {
            trip.setStartLocation(Location.fromMap(startLocationMap));
        }
        
        Map<String, Object> endLocationMap = (Map<String, Object>) map.get("endLocation");
        if (endLocationMap != null) {
            trip.setEndLocation(Location.fromMap(endLocationMap));
        }
        
        Map<String, Object> currentLocationMap = (Map<String, Object>) map.get("currentLocation");
        if (currentLocationMap != null) {
            trip.setCurrentLocation(Location.fromMap(currentLocationMap));
        }
        
        trip.setSchoolId((String) map.get("schoolId"));
        trip.setNotes((String) map.get("notes"));
        trip.setIncidents((List<String>) map.get("incidents"));
        trip.setTotalDistance((Double) map.getOrDefault("totalDistance", 0.0));
        trip.setDuration((Long) map.getOrDefault("duration", 0L));
        trip.setCreatedAt((Timestamp) map.get("createdAt"));
        trip.setLastUpdated((Timestamp) map.get("lastUpdated"));
        
        return trip;
    }

    public enum TripType {
        PICKUP("Pickup"),
        DROPOFF("Drop-off");

        private final String displayName;

        TripType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static TripType fromString(String type) {
            if (type == null) return PICKUP;
            
            try {
                return TripType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                return PICKUP;
            }
        }
    }

    public enum TripStatus {
        SCHEDULED("Scheduled"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed"),
        CANCELLED("Cancelled"),
        DELAYED("Delayed"),
        EMERGENCY("Emergency");

        private final String displayName;

        TripStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static TripStatus fromString(String status) {
            if (status == null) return SCHEDULED;
            
            try {
                return TripStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return SCHEDULED;
            }
        }
    }

    @Override
    public String toString() {
        return "Trip{" +
                "tripId='" + tripId + '\'' +
                ", type=" + type +
                ", status=" + status +
                ", busId='" + busId + '\'' +
                ", driverId='" + driverId + '\'' +
                '}';
    }
}
