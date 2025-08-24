package com.saferide.app.models;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * Location model representing GPS coordinates and location information
 * Used for tracking buses, students, and route points
 */
public class Location {
    private double latitude;
    private double longitude;
    private double altitude; // Optional
    private float accuracy; // GPS accuracy in meters
    private float speed; // Speed in meters per second
    private float bearing; // Direction of travel
    private String address; // Reverse geocoded address (optional)
    private Timestamp timestamp;

    // Default constructor for Firebase
    public Location() {}

    public Location(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = Timestamp.now();
    }

    public Location(double latitude, double longitude, double altitude, float accuracy) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.accuracy = accuracy;
        this.timestamp = Timestamp.now();
    }

    // Getters and Setters
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }

    public float getAccuracy() { return accuracy; }
    public void setAccuracy(float accuracy) { this.accuracy = accuracy; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }

    public float getBearing() { return bearing; }
    public void setBearing(float bearing) { this.bearing = bearing; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    /**
     * Calculate distance between this location and another location in meters
     */
    public double distanceTo(Location other) {
        if (other == null) return 0;

        final double R = 6371e3; // Earth's radius in meters
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLatRad = Math.toRadians(other.latitude - this.latitude);
        double deltaLngRad = Math.toRadians(other.longitude - this.longitude);

        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLngRad / 2) * Math.sin(deltaLngRad / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    /**
     * Calculate bearing (direction) from this location to another location in degrees
     */
    public double bearingTo(Location other) {
        if (other == null) return 0;

        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLngRad = Math.toRadians(other.longitude - this.longitude);

        double y = Math.sin(deltaLngRad) * Math.cos(lat2Rad);
        double x = Math.cos(lat1Rad) * Math.sin(lat2Rad) -
                Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(deltaLngRad);

        double bearingRad = Math.atan2(y, x);
        double bearingDeg = Math.toDegrees(bearingRad);

        return (bearingDeg + 360) % 360; // Normalize to 0-360 degrees
    }

    /**
     * Check if this location is within a specified radius (in meters) of another location
     */
    public boolean isWithinRadius(Location other, double radiusMeters) {
        return distanceTo(other) <= radiusMeters;
    }

    /**
     * Convert Location object to Map for Firestore
     */
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("latitude", latitude);
        result.put("longitude", longitude);
        result.put("altitude", altitude);
        result.put("accuracy", accuracy);
        result.put("speed", speed);
        result.put("bearing", bearing);
        result.put("address", address);
        result.put("timestamp", timestamp);
        return result;
    }

    /**
     * Create Location object from Firestore Map
     */
    public static Location fromMap(Map<String, Object> map) {
        Location location = new Location();
        location.setLatitude((Double) map.getOrDefault("latitude", 0.0));
        location.setLongitude((Double) map.getOrDefault("longitude", 0.0));
        location.setAltitude((Double) map.getOrDefault("altitude", 0.0));
        location.setAccuracy(((Number) map.getOrDefault("accuracy", 0.0f)).floatValue());
        location.setSpeed(((Number) map.getOrDefault("speed", 0.0f)).floatValue());
        location.setBearing(((Number) map.getOrDefault("bearing", 0.0f)).floatValue());
        location.setAddress((String) map.get("address"));
        location.setTimestamp((Timestamp) map.get("timestamp"));
        return location;
    }

    /**
     * Create Location from Android Location object
     */
    public static Location fromAndroidLocation(android.location.Location androidLocation) {
        if (androidLocation == null) return null;

        Location location = new Location(androidLocation.getLatitude(), androidLocation.getLongitude());
        location.setAltitude(androidLocation.getAltitude());
        location.setAccuracy(androidLocation.getAccuracy());
        
        if (androidLocation.hasSpeed()) {
            location.setSpeed(androidLocation.getSpeed());
        }
        
        if (androidLocation.hasBearing()) {
            location.setBearing(androidLocation.getBearing());
        }
        
        location.setTimestamp(new Timestamp(androidLocation.getTime() / 1000, 0));
        
        return location;
    }

    /**
     * Convert to Android Location object for mapping libraries
     */
    public android.location.Location toAndroidLocation() {
        android.location.Location androidLocation = new android.location.Location("GPS");
        androidLocation.setLatitude(latitude);
        androidLocation.setLongitude(longitude);
        androidLocation.setAltitude(altitude);
        androidLocation.setAccuracy(accuracy);
        androidLocation.setSpeed(speed);
        androidLocation.setBearing(bearing);
        
        if (timestamp != null) {
            androidLocation.setTime(timestamp.toDate().getTime());
        }
        
        return androidLocation;
    }

    @Override
    public String toString() {
        return "Location{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", accuracy=" + accuracy +
                ", timestamp=" + timestamp +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Location location = (Location) obj;
        return Double.compare(location.latitude, latitude) == 0 &&
               Double.compare(location.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        long latBits = Double.doubleToLongBits(latitude);
        long lngBits = Double.doubleToLongBits(longitude);
        return (int) (latBits ^ (latBits >>> 32) ^ lngBits ^ (lngBits >>> 32));
    }
}
