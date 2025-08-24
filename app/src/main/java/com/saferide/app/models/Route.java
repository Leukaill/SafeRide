package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Route model class representing a transport route in the SafeRide system
 */
public class Route {
    private String routeId;
    private String routeName;
    private String driverId;
    private String vehicleNumber;
    private List<String> pickupPoints;
    private String startTime;
    private String endTime;
    private boolean isActive;
    private Timestamp createdAt;
    private String schoolId;

    // Default constructor for Firebase
    public Route() {
        this.pickupPoints = new ArrayList<>();
    }

    public Route(String routeId, String routeName, String driverId, String vehicleNumber) {
        this.routeId = routeId;
        this.routeName = routeName;
        this.driverId = driverId;
        this.vehicleNumber = vehicleNumber;
        this.pickupPoints = new ArrayList<>();
        this.isActive = true;
        this.createdAt = Timestamp.now();
        this.schoolId = "ecole_les_hirondelles_don_bosco";
    }

    // Getters and Setters
    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public List<String> getPickupPoints() { return pickupPoints; }
    public void setPickupPoints(List<String> pickupPoints) { this.pickupPoints = pickupPoints; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    /**
     * Convert Route object to Map for Firestore
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("routeId", routeId);
        result.put("routeName", routeName);
        result.put("driverId", driverId);
        result.put("vehicleNumber", vehicleNumber);
        result.put("pickupPoints", pickupPoints);
        result.put("startTime", startTime);
        result.put("endTime", endTime);
        result.put("isActive", isActive);
        result.put("createdAt", createdAt);
        result.put("schoolId", schoolId);
        return result;
    }

    /**
     * Create Route object from Firestore Map
     */
    @SuppressWarnings("unchecked")
    public static Route fromMap(Map<String, Object> map) {
        Route route = new Route();
        route.setRouteId((String) map.get("routeId"));
        route.setRouteName((String) map.get("routeName"));
        route.setDriverId((String) map.get("driverId"));
        route.setVehicleNumber((String) map.get("vehicleNumber"));
        route.setPickupPoints((List<String>) map.getOrDefault("pickupPoints", new ArrayList<>()));
        route.setStartTime((String) map.get("startTime"));
        route.setEndTime((String) map.get("endTime"));
        route.setActive((Boolean) map.getOrDefault("isActive", true));
        route.setCreatedAt((Timestamp) map.get("createdAt"));
        route.setSchoolId((String) map.get("schoolId"));
        return route;
    }
}
