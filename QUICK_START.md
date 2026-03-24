# Quick Start Guide - Food Delivery RabbitMQ System

## 🚀 30-Second Setup

### 1. Start RabbitMQ (Terminal 1)
```bash
cd /Users/sathvikreddy/Documents/Practise/java/rabbit/rabbitmq-demo
docker-compose up -d
```

### 2. Start the Application (Terminal 2)
```bash
cd /Users/sathvikreddy/Documents/Practise/java/rabbit/rabbitmq-demo
./mvnw spring-boot:run
```

### 3. Access the Application
Open your browser and visit:
- **Home Page:** http://localhost:8080/
- **Order Management:** http://localhost:8080/order-sender.html
- **Delivery Dashboard:** http://localhost:8080/delivery-status.html
- **Admin Dashboard:** http://localhost:8080/admin-dashboard.html
- **RabbitMQ Manager:** http://localhost:15672/ (guest/guest)

---

## 📋 Typical Workflow

### Scenario 1: Place an Order
1. Go to http://localhost:8080/order-sender.html
2. Fill in:
   - Customer Name: "John Doe"
   - Phone: "555-1234"
   - Restaurant: "Pizza Palace"
   - Address: "123 Main St"
   - Items: "Margherita Pizza", "Coca Cola"
   - Total: "$25.99"
3. Click "Place Order"
4. Click "Refresh" or wait 2 seconds to see order in restaurant queue

### Scenario 2: Confirm Order
1. Switch to "Restaurant" tab
2. See the order you just placed
3. The order would be confirmed from restaurant dashboard

### Scenario 3: Assign Delivery
1. Go to http://localhost:8080/delivery-status.html
2. Fill in:
   - Partner Name: "Mike Johnson"
   - Order ID: Use the order ID from step 1
   - Status: "ASSIGNED"
   - Location: "Restaurant"
3. Click "Update Status"
4. See assignment in delivery partner queue

### Scenario 4: Update Delivery Status
1. Stay on /delivery-status.html
2. Update Status to "IN_TRANSIT"
3. Set current location: "Downtown area"
4. See real-time update in Customer queue

### Scenario 5: Monitor System
1. Go to http://localhost:8080/admin-dashboard.html
2. See all events, statistics, and message counts
3. All changes are reflected in real-time

---

## 🔧 Key API Endpoints to Test with cURL

### Send an Order
```bash
curl -X POST http://localhost:8080/api/orders/send \
  -H "Content-Type: application/json" \
  -d '{
    "customer_id": "CUST_001",
    "customer_name": "Alice",
    "customer_phone": "555-9999",
    "restaurant_id": "REST_001",
    "restaurant_name": "Burger King",
    "delivery_address": "456 Oak Ave",
    "items": ["Cheese Burger", "Fries"],
    "total_amount": 15.99
  }'
```

### Get Messages for a Routing Key
```bash
curl http://localhost:8080/api/messages/order.new
```

### Get System Config
```bash
curl http://localhost:8080/api/config
```

### Get Health Status
```bash
curl http://localhost:8080/api/health
```

### Send Admin Log
```bash
curl -X POST http://localhost:8080/api/admin/log \
  -H "Content-Type: application/json" \
  -d '{"message": "System maintenance started"}'
```

---

## 📊 Architecture Summary

```
┌─────────────────────────────────────────────────────────────┐
│                  Spring Boot Application                     │
│                    (Port: 8080)                              │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  Frontend (HTML/CSS/JS)          Backend (Java)             │
│  ├── order-sender.html           ├── MessageController     │
│  ├── delivery-status.html        ├── MessageProducer       │
│  ├── admin-dashboard.html        ├── MessageConsumer       │
│  └── index.html                  ├── MessageStorageService │
│                                  └── RabbitMQConfig        │
├─────────────────────────────────────────────────────────────┤
│                     RabbitMQ                                │
│                   (Port: 5672)                              │
│              (Management: 15672)                            │
├─────────────────────────────────────────────────────────────┤
│  Exchange: food_delivery_exchange (Direct)                 │
│  Queues: restaurant_queue, customer_queue,                 │
│          delivery_queue, admin_queue                       │
└─────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Common Commands

```bash
# Build only (no tests)
./mvnw clean install -DskipTests

# Run tests
./mvnw test

# Run application
./mvnw spring-boot:run

# Stop RabbitMQ
docker-compose down

# View RabbitMQ logs
docker-compose logs -f rabbitmq

# Package as executable JAR
./mvnw clean package -DskipTests

# Run the packaged JAR
java -jar target/rabbitmq-demo-0.0.1-SNAPSHOT.jar

# Clean all containers and volumes
docker-compose down -v
```

---

## 🐛 Troubleshooting

### Application won't start
```bash
# Check if port 8080 is in use
lsof -i :8080

# Kill process on port 8080
kill -9 <PID>
```

### RabbitMQ won't connect
```bash
# Check if RabbitMQ is running
docker ps | grep rabbitmq

# View RabbitMQ logs
docker logs food-delivery-rabbitmq

# Restart RabbitMQ
docker-compose restart rabbitmq
```

### Build fails
```bash
# Clean Maven cache
./mvnw clean

# Update dependencies
./mvnw dependency:resolve

# Full rebuild
./mvnw clean install -U
```

---

## 📱 Frontend Features

### Order Management Page
- ✅ Real-time order placement
- ✅ Tab-based message viewing (Restaurant, Customer, Delivery, Admin)
- ✅ Auto-refresh every 2 seconds
- ✅ Clear message history
- ✅ Dynamic item addition/removal

### Delivery Dashboard
- ✅ Status update form
- ✅ Active deliveries list
- ✅ Status badges (Assigned, In Transit, Completed)
- ✅ Auto-refresh tracking

### Admin Dashboard
- ✅ Real-time statistics dashboard
- ✅ System-wide event logging
- ✅ Message type distribution
- ✅ Tab-based log filtering
- ✅ Send admin logs
- ✅ Auto-refresh every 3 seconds

---

## 🎓 Learning Points

This application demonstrates:
1. ✅ Spring Boot REST API development
2. ✅ RabbitMQ message queue integration
3. ✅ Direct exchange routing patterns
4. ✅ Async message processing
5. ✅ Consumer group patterns
6. ✅ In-memory data storage
7. ✅ Frontend-Backend integration
8. ✅ Docker containerization
9. ✅ Real-time UI updates
10. ✅ Production-ready code structure

---

## 📸 Next Steps

1. **Add Database:** Replace in-memory storage with PostgreSQL/MySQL
2. **Add Authentication:** Implement Spring Security with JWT
3. **Add UI Animation:** Enhance with more animations and transitions
4. **Add Notifications:** Implement email/SMS notifications
5. **Add Monitoring:** Integrate Prometheus and Grafana
6. **Add Rate Limiting:** Protect API endpoints
7. **Add Caching:** Use Redis for performance
8. **Add Testing:** Write comprehensive unit and integration tests

---

**Happy Coding! 🚀**

For detailed documentation, see [README.md](README.md)
