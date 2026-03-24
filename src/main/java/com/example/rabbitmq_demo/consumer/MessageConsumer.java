package com.example.rabbitmq_demo.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.example.rabbitmq_demo.config.RabbitMQConfig;
import com.example.rabbitmq_demo.model.DeliveryStatus;
import com.example.rabbitmq_demo.model.Notification;
import com.example.rabbitmq_demo.model.Order;
import com.example.rabbitmq_demo.service.MessageStorageService;

/**
 * Message Consumer that listens to RabbitMQ queues
 * Multiple listener methods for different queues and messages
 */
@Service
public class MessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(MessageConsumer.class);
    private final MessageStorageService messageStorageService;

    public MessageConsumer(MessageStorageService messageStorageService) {
        this.messageStorageService = messageStorageService;
    }

    /**
     * Listen to restaurant queue for new orders
     */
    @RabbitListener(queues = RabbitMQConfig.RESTAURANT_QUEUE)
    public void receiveOrderAtRestaurant(Order order) {
        logger.info("=== RESTAURANT RECEIVED ===");
        logger.info("New order received at restaurant: Order ID: {}", order.getOrderId());
        logger.info("Customer: {}, Restaurant: {}", order.getCustomerName(), order.getRestaurantName());
        logger.info("Items: {}, Total: {}", order.getItems(), order.getTotalAmount());
        messageStorageService.storeMessage(RabbitMQConfig.RESTAURANT_QUEUE, order, "ORDER");
    }

    /**
     * Listen to customer queue for order confirmations
     */
    @RabbitListener(queues = RabbitMQConfig.CUSTOMER_QUEUE)
    public void receiveNotificationAtCustomer(Order order) {
        logger.info("=== CUSTOMER RECEIVED ===");
        logger.info("Order update received: Order ID: {}", order.getOrderId());
        logger.info("Status: {}", order.getOrderStatus());
        messageStorageService.storeMessage(RabbitMQConfig.CUSTOMER_QUEUE, order, "ORDER_UPDATE");
    }

    /**
     * Listen to customer queue for delivery updates
     */
    @RabbitListener(queues = RabbitMQConfig.CUSTOMER_QUEUE)
    public void receiveDeliveryUpdateAtCustomer(DeliveryStatus deliveryStatus) {
        logger.info("=== CUSTOMER RECEIVED DELIVERY UPDATE ===");
        logger.info("Delivery update: Order ID: {}, Status: {}", 
                   deliveryStatus.getOrderId(), deliveryStatus.getStatus());
        logger.info("Location: {}, ETA: {}", 
                   deliveryStatus.getCurrentLocation(), deliveryStatus.getEstimatedArrival());
        messageStorageService.storeMessage(RabbitMQConfig.CUSTOMER_QUEUE, deliveryStatus, "DELIVERY_UPDATE");
    }

    /**
     * Listen to delivery queue for delivery assignments
     */
    @RabbitListener(queues = RabbitMQConfig.DELIVERY_QUEUE)
    public void receiveDeliveryAssignmentAtPartner(DeliveryStatus deliveryStatus) {
        logger.info("=== DELIVERY PARTNER RECEIVED ===");
        logger.info("New delivery assigned: Delivery ID: {}", deliveryStatus.getDeliveryId());
        logger.info("Order ID: {}, Pickup: {}", 
                   deliveryStatus.getOrderId(), deliveryStatus.getCurrentLocation());
        messageStorageService.storeMessage(RabbitMQConfig.DELIVERY_QUEUE, deliveryStatus, "DELIVERY_ASSIGNMENT");
    }

    /**
     * Listen to admin queue for all events
     */
    @RabbitListener(queues = RabbitMQConfig.ADMIN_QUEUE)
    public void receiveEventAtAdmin(Object message) {
        logger.info("=== ADMIN RECEIVED EVENT ===");
        if (message instanceof Order) {
            Order order = (Order) message;
            logger.info("Admin Event - Order: ID: {}, Customer: {}, Status: {}", 
                       order.getOrderId(), order.getCustomerName(), order.getOrderStatus());
        } else if (message instanceof DeliveryStatus) {
            DeliveryStatus delivery = (DeliveryStatus) message;
            logger.info("Admin Event - Delivery: ID: {}, Order: {}, Status: {}", 
                       delivery.getDeliveryId(), delivery.getOrderId(), delivery.getStatus());
        } else if (message instanceof Notification) {
            Notification notification = (Notification) message;
            logger.info("Admin Event - Notification: {}", notification.getMessage());
        }
        messageStorageService.storeMessage(RabbitMQConfig.ADMIN_QUEUE, message, "ADMIN_EVENT");
    }
}