package com.example.kuyatechfix;

public class Booking {
    private String id;
    private String customerId;
    private String customerName;
    private String technicianId;
    private String technicianName;
    private String serviceType;
    private String description;
    private String status; // pending, accepted, in_progress, completed, cancelled
    private long timestamp;
    private String location;
    private double latitude;
    private double longitude;

    // Empty constructor for Firebase
    public Booking() {
    }

    // Full constructor
    public Booking(String id, String customerId, String customerName, String technicianId,
                   String technicianName, String serviceType, String description, String status,
                   long timestamp, String location, double latitude, double longitude) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.technicianId = technicianId;
        this.technicianName = technicianName;
        this.serviceType = serviceType;
        this.description = description;
        this.status = status;
        this.timestamp = timestamp;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getTechnicianId() {
        return technicianId;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getLocation() {
        return location;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setTechnicianId(String technicianId) {
        this.technicianId = technicianId;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
