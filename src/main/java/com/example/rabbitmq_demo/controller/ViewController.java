package com.example.rabbitmq_demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * View Controller for serving HTML templates
 */
@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/index.html")
    public String indexHtml() {
        return "index";
    }

    @GetMapping("/order-sender.html")
    public String orderSender() {
        return "order-sender";
    }

    @GetMapping("/delivery-status.html")
    public String deliveryStatus() {
        return "delivery-status";
    }

    @GetMapping("/admin-dashboard.html")
    public String adminDashboard() {
        return "admin-dashboard";
    }
}
