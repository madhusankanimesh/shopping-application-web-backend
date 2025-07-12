package com.example.virtual_city.dto;

import java.util.Map;

public class NotificationMessage {
    private String title;
    private String message;
    private String source;     // seller | buyer | system
    private String createdAt;  // ISO date string
    private String targetAdminId; // ✅ New field to identify which admin was affected
    private Map<String, String> metadata; // ✅ New field to carry change summary

    public NotificationMessage() {}

    public NotificationMessage(String title, String message, String source, String createdAt) {
        this.title = title;
        this.message = message;
        this.source = source;
        this.createdAt = createdAt;
    }

    // ✅ Overloaded constructor including new fields
    public NotificationMessage(String title, String message, String source, String createdAt,
                               String targetAdminId, Map<String, String> metadata) {
        this.title = title;
        this.message = message;
        this.source = source;
        this.createdAt = createdAt;
        this.targetAdminId = targetAdminId;
        this.metadata = metadata;
    }

    // Getters and setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getTargetAdminId() {
        return targetAdminId;
    }

    public void setTargetAdminId(String targetAdminId) {
        this.targetAdminId = targetAdminId;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }
}
