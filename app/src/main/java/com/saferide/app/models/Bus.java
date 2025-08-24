package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * Bus model representing a bus in the SafeRide system
 * Contains bus information, capacity, and current status
 */
public class Bus {
    private String busId;
    private String licensePlate;
    private String model;
    private int capacity;
    private String driverId; // Currently assigned driver
    private String routeId; // Currently assigned route
    private BusStatus status;
    private Location currentLocation;
    private Timestamp lastUpdated;
    private String schoolId;
    private boolean isActive;
    private Timestamp createdAt;

    // Default constructor for Firebase
    public Bus() {}

    public Bus(String busId, String licensePlate, String model, int capacity, String schoolId) {
        this.busId = busId;
        this.licensePlate = licensePlate;
        this.model = model;
        this.capacity = capacity;
        this.schoolId = schoolId;
        this.status = BusStatus.PARKED;
        this.isActive = true;
        this.createdAt = Timestamp.now();
        this.lastUpdated = Timestamp.now();
    }

    // Getters and Setters
    public String getBusId() { return busId; }
    public void setBusId(String busId) { this.busId = busId; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public BusStatus getStatus() { return status; }
    public void setStatus(BusStatus status) { this.status = status; }

    public Location getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Location currentLocation) { this.currentLocation = currentLocation; }

    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /**
     * Convert Bus object to Map for Firestore
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("busId", busId);
        result.put("licensePlate", licensePlate);
        result.put("model", model);
        result.put("capacity", capacity);
        result.put("driverId", driverId);
        result.put("routeId", routeId);
        result.put("status", status != null ? status.name() : null);
        result.put("currentLocation", currentLocation != null ? currentLocation.toMap() : null);
        result.put("lastUpdated", lastUpdated);
        result.put("schoolId", schoolId);
        result.put("isActive", isActive);
        result.put("createdAt", createdAt);
        return result;
    }

    /**
     * Create Bus object from Firestore Map
     */
    public static Bus fromMap(Map<String, Object> map) {
        Bus bus = new Bus();
        bus.setBusId((String) map.get("busId"));
        bus.setLicensePlate((String) map.get("licensePlate"));
        bus.setModel((String) map.get("model"));
        bus.setCapacity((Integer) map.getOrDefault("capacity", 0));
        bus.setDriverId((String) map.get("driverId"));
        bus.setRouteId((String) map.get("routeId"));
        bus.setStatus(BusStatus.fromString((String) map.get("status")));
        
        // Handle current location
        Map<String, Object> locationMap = (Map<String, Object>) map.get("currentLocation");
        if (locationMap != null) {
            bus.setCurrentLocation(Location.fromMap(locationMap));
        }
        
        bus.setLastUpdated((Timestamp) map.get("lastUpdated"));
        bus.setSchoolId((String) map.get("schoolId"));
        bus.setActive((Boolean) map.getOrDefault("isActive", true));
        bus.setCreatedAt((Timestamp) map.get("createdAt"));
        
        return bus;
    }

    public enum BusStatus {
        PARKED("Parked"),
        EN_ROUTE("En Route"),
        ARRIVED_AT_STOP("Arrived at Stop"),
        COMPLETED_TRIP("Trip Completed"),
        MAINTENANCE("Under Maintenance"),
        OUT_OF_SERVICE("Out of Service");

        private final String displayName;

        BusStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static BusStatus fromString(String status) {
            if (status == null) return PARKED;
            
            try {
                return BusStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return PARKED;
            }
        }
    }

    @Override
    public String toString() {
        return "Bus{" +
                "busId='" + busId + '\'' +
                ", licensePlate='" + licensePlate + '\'' +
                ", model='" + model + '\'' +
                ", status=" + status +
                '}';
    }
}
