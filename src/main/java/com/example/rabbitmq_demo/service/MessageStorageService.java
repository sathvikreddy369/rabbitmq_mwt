package com.example.rabbitmq_demo.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;

/**
 * Service to store and retrieve messages in memory
 * This simulates a simple database for demonstration purposes
 */
@Service
public class MessageStorageService {
    
    private final Map<String, List<Map<String, Object>>> messageStore = new HashMap<>();
    
    public synchronized void storeMessage(String routingKey, Object message, String messageType) {
        messageStore.computeIfAbsent(routingKey, k -> new CopyOnWriteArrayList<>());
        
        Map<String, Object> storedMessage = new HashMap<>();
        storedMessage.put("type", messageType);
        storedMessage.put("data", message);
        storedMessage.put("timestamp", System.currentTimeMillis());
        
        messageStore.get(routingKey).add(storedMessage);
    }
    
    public synchronized List<Map<String, Object>> getMessages(String routingKey) {
        return new ArrayList<>(messageStore.getOrDefault(routingKey, new ArrayList<>()));
    }
    
    public synchronized List<Map<String, Object>> getMessagesByType(String routingKey, String messageType) {
        List<Map<String, Object>> messages = messageStore.getOrDefault(routingKey, new ArrayList<>());
        List<Map<String, Object>> filtered = new ArrayList<>();
        
        for (Map<String, Object> msg : messages) {
            if (msg.get("type").equals(messageType)) {
                filtered.add(msg);
            }
        }
        return filtered;
    }
    
    public synchronized void clearMessages(String routingKey) {
        messageStore.remove(routingKey);
    }
    
    public synchronized Map<String, List<Map<String, Object>>> getAllMessages() {
        return new HashMap<>(messageStore);
    }
    
    public synchronized int getMessageCount(String routingKey) {
        return messageStore.getOrDefault(routingKey, new ArrayList<>()).size();
    }
}
