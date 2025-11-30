package com.example.miniproject;

import java.util.Date;

public class Alert {
    public String message;
    public AlertType alertType;
    public String entityId; // e.g., Cow's documentId
    public String entityName; // e.g., Cow's name
    public Date timestamp;

    public Alert() {
        // Default constructor
    }

    public Alert(String message, AlertType alertType, String entityId, String entityName) {
        this.message = message;
        this.alertType = alertType;
        this.entityId = entityId;
        this.entityName = entityName;
        this.timestamp = new Date(); // Set current time
    }

    public enum AlertType {
        BREEDING_COW,
        CALVING_COW,
        MILKING_COW,
        INFO,
        ERROR
    }
}