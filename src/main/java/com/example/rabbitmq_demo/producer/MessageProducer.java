package com.example.rabbitmq_demo.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.rabbitmq_demo.config.RabbitMQConfig;
import com.example.rabbitmq_demo.model.DeliveryStatus;
import com.example.rabbitmq_demo.model.Notification;
import com.example.rabbitmq_demo.model.Order;
import com.example.rabbitmq_demo.service.MessageStorageService;

/**
 * Message Producer for sending order and delivery status updates
 * Uses RabbitTemplate to publish messages to the food delivery exchange
 */
@Service
public class MessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(MessageProducer.class);
    private final RabbitTemplate rabbitTemplate;
    private final MessageStorageService messageStorageService;

    public MessageProducer(RabbitTemplate rabbitTemplate, MessageStorageService messageStorageService) {
        this.rabbitTemplate = rabbitTemplate;
        this.messageStorageService = messageStorageService;
    }

    /**
     * Send a new order that will be routed to the restaurant
     */
    public void sendOrder(Order order) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ORDER_NEW_KEY,
                    order
            );
            messageStorageService.storeMessage(RabbitMQConfig.ORDER_NEW_KEY, order, "ORDER");
            logger.info("Order sent successfully: {}", order.getOrderId());
        } catch (Exception e) {
            logger.error("Error sending order: {}", order.getOrderId(), e);
        }
    }

    /**
     * Send order confirmation to customer
     */
    public void sendOrderConfirmation(Order order) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ORDER_CONFIRMED_KEY,
                    order
            );
            messageStorageService.storeMessage(RabbitMQConfig.ORDER_CONFIRMED_KEY, order, "ORDER_CONFIRMATION");
            logger.info("Order confirmation sent: {}", order.getOrderId());
        } catch (Exception e) {
            logger.error("Error sending order confirmation: {}", order.getOrderId(), e);
        }
    }

    /**
     * Send delivery assignment to delivery partner
     */
    public void sendDeliveryAssignment(DeliveryStatus deliveryStatus) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.DELIVERY_ASSIGNED_KEY,
                    deliveryStatus
            );
            messageStorageService.storeMessage(RabbitMQConfig.DELIVERY_ASSIGNED_KEY, deliveryStatus, "DELIVERY_ASSIGNMENT");
            logger.info("Delivery assignment sent: {}", deliveryStatus.getDeliveryId());
        } catch (Exception e) {
            logger.error("Error sending delivery assignment: {}", deliveryStatus.getDeliveryId(), e);
        }
    }

    /**
     * Send delivery status update to customer (in transit)
     */
    public void sendDeliveryInTransit(DeliveryStatus deliveryStatus) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.DELIVERY_IN_TRANSIT_KEY,
                    deliveryStatus
            );
            messageStorageService.storeMessage(RabbitMQConfig.DELIVERY_IN_TRANSIT_KEY, deliveryStatus, "DELIVERY_IN_TRANSIT");
            logger.info("Delivery in transit message sent: {}", deliveryStatus.getDeliveryId());
        } catch (Exception e) {
            logger.error("Error sending delivery in transit: {}", deliveryStatus.getDeliveryId(), e);
        }
    }

    /**
     * Send delivery completion notification
     */
    public void sendDeliveryCompleted(DeliveryStatus deliveryStatus) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.DELIVERY_COMPLETED_KEY,
                    deliveryStatus
            );
            messageStorageService.storeMessage(RabbitMQConfig.DELIVERY_COMPLETED_KEY, deliveryStatus, "DELIVERY_COMPLETED");
            logger.info("Delivery completed message sent: {}", deliveryStatus.getDeliveryId());
        } catch (Exception e) {
            logger.error("Error sending delivery completed: {}", deliveryStatus.getDeliveryId(), e);
        }
    }

    /**
     * Send admin log with a custom routing key
     */
    public void sendAdminLog(String message) {
        try {
            Notification notification = new Notification();
            notification.setNotificationId("ADMIN_LOG_" + System.currentTimeMillis());
            notification.setMessage(message);
            notification.setRecipientType("ADMIN");
            
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ADMIN_LOGS_KEY,
                    notification
            );
            messageStorageService.storeMessage(RabbitMQConfig.ADMIN_LOGS_KEY, notification, "ADMIN_LOG");
            logger.info("Admin log sent: {}", message);
        } catch (Exception e) {
            logger.error("Error sending admin log: {}", message, e);
        }
    }

    /**
     * Send a message with a custom routing key
     */
    public void sendMessageWithRoutingKey(String routingKey, Object message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    routingKey,
                    message
            );
            messageStorageService.storeMessage(routingKey, message, "CUSTOM_MESSAGE");
            logger.info("Message sent with routing key: {}", routingKey);
        } catch (Exception e) {
            logger.error("Error sending message with routing key: {}", routingKey, e);
        }
    }
}