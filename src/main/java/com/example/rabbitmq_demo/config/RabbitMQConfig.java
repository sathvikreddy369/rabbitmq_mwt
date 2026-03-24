package com.example.rabbitmq_demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

/**
 * RabbitMQ Configuration for Food Delivery System
 * Uses Direct Exchange with multiple routing keys for different use cases
 */
@Configuration
public class RabbitMQConfig {

    // Exchange Name
    public static final String EXCHANGE_NAME = "food_delivery_exchange";

    // Queue Names
    public static final String RESTAURANT_QUEUE = "restaurant_queue";
    public static final String CUSTOMER_QUEUE = "customer_queue";
    public static final String DELIVERY_QUEUE = "delivery_queue";
    public static final String ADMIN_QUEUE = "admin_queue";

    // Routing Keys
    public static final String ORDER_NEW_KEY = "order.new";
    public static final String ORDER_CONFIRMED_KEY = "order.confirmed";
    public static final String DELIVERY_ASSIGNED_KEY = "delivery.assigned";
    public static final String DELIVERY_IN_TRANSIT_KEY = "delivery.in_transit";
    public static final String DELIVERY_COMPLETED_KEY = "delivery.completed";
    public static final String ADMIN_LOGS_KEY = "admin.logs";

    // ==================== EXCHANGE ====================
    @Bean
    public DirectExchange foodDeliveryExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    // ==================== QUEUES ====================
    @Bean
    public Queue restaurantQueue() {
        return new Queue(RESTAURANT_QUEUE, true);
    }

    @Bean
    public Queue customerQueue() {
        return new Queue(CUSTOMER_QUEUE, true);
    }

    @Bean
    public Queue deliveryQueue() {
        return new Queue(DELIVERY_QUEUE, true);
    }

    @Bean
    public Queue adminQueue() {
        return new Queue(ADMIN_QUEUE, true);
    }

    // ==================== BINDINGS ====================
    
    // Restaurant receives new orders
    @Bean
    public Binding restaurantBinding(Queue restaurantQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(restaurantQueue)
                .to(foodDeliveryExchange)
                .with(ORDER_NEW_KEY);
    }

    // Customer receives order confirmations and delivery updates
    @Bean
    public Binding customerBinding1(Queue customerQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(customerQueue)
                .to(foodDeliveryExchange)
                .with(ORDER_CONFIRMED_KEY);
    }

    @Bean
    public Binding customerBinding2(Queue customerQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(customerQueue)
                .to(foodDeliveryExchange)
                .with(DELIVERY_IN_TRANSIT_KEY);
    }

    @Bean
    public Binding customerBinding3(Queue customerQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(customerQueue)
                .to(foodDeliveryExchange)
                .with(DELIVERY_COMPLETED_KEY);
    }

    // Delivery partner receives delivery assignments and status updates
    @Bean
    public Binding deliveryBinding1(Queue deliveryQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(deliveryQueue)
                .to(foodDeliveryExchange)
                .with(DELIVERY_ASSIGNED_KEY);
    }

    @Bean
    public Binding deliveryBinding2(Queue deliveryQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(deliveryQueue)
                .to(foodDeliveryExchange)
                .with(ORDER_CONFIRMED_KEY);
    }

    // Admin receives all events
    @Bean
    public Binding adminBinding(Queue adminQueue, DirectExchange foodDeliveryExchange) {
        return BindingBuilder.bind(adminQueue)
                .to(foodDeliveryExchange)
                .with(ADMIN_LOGS_KEY);
    }

    // ==================== MESSAGE CONVERTER ====================
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}