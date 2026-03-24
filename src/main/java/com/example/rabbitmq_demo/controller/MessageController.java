package com.example.rabbitmq_demo.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rabbitmq_demo.config.RabbitMQConfig;
import com.example.rabbitmq_demo.model.DeliveryStatus;
import com.example.rabbitmq_demo.model.Order;
import com.example.rabbitmq_demo.producer.MessageProducer;
import com.example.rabbitmq_demo.service.MessageStorageService;

/**
 * REST Controller for Food Delivery System
 * Handles order and delivery status API requests
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);
    private final MessageProducer messageProducer;
    private final MessageStorageService messageStorageService;

    public MessageController(MessageProducer messageProducer, MessageStorageService messageStorageService) {
        this.messageProducer = messageProducer;
        this.messageStorageService = messageStorageService;
    }

    /**
     * Send a new order through RabbitMQ
     * POST /api/orders/send
     */
    @PostMapping("/orders/send")
    public ResponseEntity<Map<String, Object>> sendOrder(@RequestBody Order order) {
        try {
            // Generate order ID if not provided
            if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                order.setOrderId("ORD_" + System.currentTimeMillis());
            }
            
            messageProducer.sendOrder(order);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order sent successfully");
            response.put("order_id", order.getOrderId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error sending order", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Send order confirmation
     * POST /api/orders/confirm
     */
    @PostMapping("/orders/confirm")
    public ResponseEntity<Map<String, Object>> confirmOrder(@RequestBody Order order) {
        try {
            order.setOrderStatus("CONFIRMED");
            messageProducer.sendOrderConfirmation(order);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order confirmed");
            response.put("order_id", order.getOrderId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error confirming order", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Send delivery assignment
     * POST /api/delivery/assign
     */
    @PostMapping("/delivery/assign")
    public ResponseEntity<Map<String, Object>> assignDelivery(@RequestBody DeliveryStatus deliveryStatus) {
        try {
            if (deliveryStatus.getDeliveryId() == null || deliveryStatus.getDeliveryId().isEmpty()) {
                deliveryStatus.setDeliveryId("DEL_" + System.currentTimeMillis());
            }
            
            deliveryStatus.setStatus("ASSIGNED");
            messageProducer.sendDeliveryAssignment(deliveryStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delivery assigned successfully");
            response.put("delivery_id", deliveryStatus.getDeliveryId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error assigning delivery", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Send delivery status update (in transit)
     * POST /api/delivery/update-status
     */
    @PostMapping("/delivery/update-status")
    public ResponseEntity<Map<String, Object>> updateDeliveryStatus(@RequestBody DeliveryStatus deliveryStatus) {
        try {
            String status = deliveryStatus.getStatus();
            
            if ("IN_TRANSIT".equals(status)) {
                messageProducer.sendDeliveryInTransit(deliveryStatus);
            } else if ("COMPLETED".equals(status)) {
                messageProducer.sendDeliveryCompleted(deliveryStatus);
            } else {
                messageProducer.sendMessageWithRoutingKey("delivery.status", deliveryStatus);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delivery status updated");
            response.put("delivery_id", deliveryStatus.getDeliveryId());
            response.put("status", status);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating delivery status", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Retrieve messages for a specific routing key
     * GET /api/messages/{key}
     */
    @GetMapping("/messages/{key}")
    public ResponseEntity<Map<String, Object>> getMessages(@PathVariable String key) {
        try {
            List<Map<String, Object>> messages = messageStorageService.getMessages(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("routing_key", key);
            response.put("message_count", messages.size());
            response.put("messages", messages);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving messages", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get all messages across all routing keys
     * GET /api/messages
     */
    @GetMapping("/messages")
    public ResponseEntity<Map<String, Object>> getAllMessages() {
        try {
            Map<String, List<Map<String, Object>>> allMessages = messageStorageService.getAllMessages();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("messages", allMessages);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving all messages", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Send admin log
     * POST /api/admin/log
     */
    @PostMapping("/admin/log")
    public ResponseEntity<Map<String, Object>> sendAdminLog(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            messageProducer.sendAdminLog(message);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Admin log sent");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error sending admin log", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Send message with custom routing key
     * POST /api/messages/send
     */
    @PostMapping("/messages/send")
    public ResponseEntity<Map<String, Object>> sendMessageWithRoutingKey(@RequestBody Map<String, Object> request) {
        try {
            String routingKey = (String) request.get("routing_key");
            Object message = request.get("message");
            
            messageProducer.sendMessageWithRoutingKey(routingKey, message);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Message sent");
            response.put("routing_key", routingKey);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error sending message", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Clear messages for a specific routing key
     * DELETE /api/messages/{key}
     */
    @DeleteMapping("/messages/{key}")
    public ResponseEntity<Map<String, Object>> clearMessages(@PathVariable String key) {
        try {
            messageStorageService.clearMessages(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Messages cleared for routing key: " + key);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error clearing messages", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get system health status
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Food Delivery RabbitMQ Service");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get RabbitMQ configuration info
     * GET /api/config
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfig() {
        Map<String, Object> response = new HashMap<>();
        response.put("exchange", RabbitMQConfig.EXCHANGE_NAME);
        response.put("queues", Arrays.asList(
            RabbitMQConfig.RESTAURANT_QUEUE,
            RabbitMQConfig.CUSTOMER_QUEUE,
            RabbitMQConfig.DELIVERY_QUEUE,
            RabbitMQConfig.ADMIN_QUEUE
        ));
        response.put("routing_keys", Arrays.asList(
            RabbitMQConfig.ORDER_NEW_KEY,
            RabbitMQConfig.ORDER_CONFIRMED_KEY,
            RabbitMQConfig.DELIVERY_ASSIGNED_KEY,
            RabbitMQConfig.DELIVERY_IN_TRANSIT_KEY,
            RabbitMQConfig.DELIVERY_COMPLETED_KEY,
            RabbitMQConfig.ADMIN_LOGS_KEY
        ));
        
        return ResponseEntity.ok(response);
    }
}