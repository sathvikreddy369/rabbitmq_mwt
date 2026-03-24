package com.example.rabbitmq_demo.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Notification {
    @JsonProperty("notification_id")
    private String notificationId;
    
    @JsonProperty("order_id")
    private String orderId;
    
    @JsonProperty("recipient_id")
    private String recipientId;
    
    @JsonProperty("recipient_type")
    private String recipientType; // CUSTOMER, RESTAURANT, DELIVERY_PARTNER, ADMIN
    
    @JsonProperty("notification_type")
    private String notificationType; // ORDER_PLACED, ORDER_CONFIRMED, ORDER_READY, DELIVERY_ASSIGNED, etc.
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    public Notification() {
    }

    public Notification(String notificationId, String orderId, String recipientId, 
                       String recipientType, String notificationType, String message) {
        this.notificationId = notificationId;
        this.orderId = orderId;
        this.recipientId = recipientId;
        this.recipientType = recipientType;
        this.notificationType = notificationType;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }

    public String getRecipientType() { return recipientType; }
    public void setRecipientType(String recipientType) { this.recipientType = recipientType; }

    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId='" + notificationId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", recipientType='" + recipientType + '\'' +
                ", notificationType='" + notificationType + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
