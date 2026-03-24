package com.example.rabbitmq_demo.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DeliveryStatus {
    @JsonProperty("delivery_id")
    private String deliveryId;
    
    @JsonProperty("order_id")
    private String orderId;
    
    @JsonProperty("delivery_partner_id")
    private String deliveryPartnerId;
    
    @JsonProperty("delivery_partner_name")
    private String deliveryPartnerName;
    
    @JsonProperty("status")
    private String status; // ASSIGNED, IN_TRANSIT, DELIVERED, CANCELLED
    
    @JsonProperty("current_location")
    private String currentLocation;
    
    @JsonProperty("estimated_arrival")
    private String estimatedArrival;
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("customer_id")
    private String customerId;

    public DeliveryStatus() {
    }

    public DeliveryStatus(String deliveryId, String orderId, String deliveryPartnerId, 
                         String deliveryPartnerName, String status, String currentLocation) {
        this.deliveryId = deliveryId;
        this.orderId = orderId;
        this.deliveryPartnerId = deliveryPartnerId;
        this.deliveryPartnerName = deliveryPartnerName;
        this.status = status;
        this.currentLocation = currentLocation;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getDeliveryId() { return deliveryId; }
    public void setDeliveryId(String deliveryId) { this.deliveryId = deliveryId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(String deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }

    public String getDeliveryPartnerName() { return deliveryPartnerName; }
    public void setDeliveryPartnerName(String deliveryPartnerName) { this.deliveryPartnerName = deliveryPartnerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }

    public String getEstimatedArrival() { return estimatedArrival; }
    public void setEstimatedArrival(String estimatedArrival) { this.estimatedArrival = estimatedArrival; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    @Override
    public String toString() {
        return "DeliveryStatus{" +
                "deliveryId='" + deliveryId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", status='" + status + '\'' +
                ", currentLocation='" + currentLocation + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
