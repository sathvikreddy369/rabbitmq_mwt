# 🍕 Food Delivery System - RabbitMQ Integration

A production-ready Spring Boot application for an online food delivery system that uses RabbitMQ for asynchronous message handling with direct exchange routing. This application demonstrates real-time order processing, delivery tracking, and system monitoring using message queues.

## 🎯 Project Overview

This application showcases a complete architecture for a modern food delivery platform with:
- **Asynchronous Order Processing** using RabbitMQ
- **Real-time Message Routing** with Direct Exchange
- **Multiple Stakeholder Dashboards** (Customer, Restaurant, Delivery, Admin)
- **RESTful API** for seamless integration
- **In-Memory Message Storage** for retrieval and analytics

## 🏗️ Architecture

### RabbitMQ Setup

#### Exchange
- **Name:** `food_delivery_exchange`
- **Type:** Direct Exchange
- **Durability:** Yes

#### Queues
| Queue Name | Purpose | Binding Keys |
|-----------|---------|--------------|
| `restaurant_queue` | Receives new orders | `order.new` |
| `customer_queue` | Receives order updates & delivery tracking | `order.confirmed`, `delivery.in_transit`, `delivery.completed` |
| `delivery_queue` | Receives delivery assignments | `delivery.assigned`, `order.confirmed` |
| `admin_queue` | Receives all system events | `admin.logs` |

#### Routing Keys
- `order.new` - New order placed by customer
- `order.confirmed` - Order confirmed by restaurant
- `delivery.assigned` - Delivery assigned to partner
- `delivery.in_transit` - Delivery is on the way
- `delivery.completed` - Delivery completed
- `admin.logs` - Admin system events

### Message Flow

```
Customer Places Order
        ↓
   [order.new] 
        ↓
Restaurant Queue ← Receives new orders
        ↓
Restaurant Confirms
        ↓
   [order.confirmed]
        ↓
Customer Queue ← Order confirmation
        ↓
Admin Receives Log
        ↓
   [delivery.assigned]
        ↓
Delivery Partner Queue ← Assignment
        ↓
Delivery Partner Updates Status
        ↓
[delivery.in_transit] / [delivery.completed]
        ↓
Customer Queue ← Real-time tracking
Admin Queue ← System events
```

## 📦 Project Structure

```
rabbitmq-demo/
├── src/
│   ├── main/
│   │   ├── java/com/example/rabbitmq_demo/
│   │   │   ├── config/
│   │   │   │   └── RabbitMQConfig.java          # RabbitMQ configuration
│   │   │   ├── controller/
│   │   │   │   └── MessageController.java       # REST API endpoints
│   │   │   ├── model/
│   │   │   │   ├── Order.java                   # Order model
│   │   │   │   ├── DeliveryStatus.java          # Delivery status model
│   │   │   │   ├── Notification.java            # Notification model
│   │   │   │   └── User.java                    # Legacy user model
│   │   │   ├── producer/
│   │   │   │   └── MessageProducer.java         # Message publishing
│   │   │   ├── consumer/
│   │   │   │   └── MessageConsumer.java         # Message consuming
│   │   │   ├── service/
│   │   │   │   └── MessageStorageService.java   # In-memory storage
│   │   │   └── RabbitmqDemoApplication.java     # Main application
│   │   └── resources/
│   │       ├── application.properties            # Configuration
│   │       └── templates/
│   │           ├── index.html                    # Home page
│   │           ├── order-sender.html             # Order/Customer dashboard
│   │           ├── delivery-status.html          # Delivery partner dashboard
│   │           └── admin-dashboard.html          # Admin console
│   └── test/
│       └── java/com/example/rabbitmq_demo/
│           └── RabbitmqDemoApplicationTests.java
├── docker-compose.yml                               # RabbitMQ container setup
├── pom.xml                                          # Maven dependencies
├── mvnw                                             # Maven wrapper
└── README.md                                        # This file
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+ or use `./mvnw`
- Docker & Docker Compose (optional but recommended)
- RabbitMQ running on localhost:5672

### Option 1: Quick Start with Docker

1. **Start RabbitMQ container:**
   ```bash
   docker-compose up -d
   ```
   This will start RabbitMQ with management UI at `http://localhost:15672`

2. **Build and run the Spring Boot application:**
   ```bash
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```

3. **Access the application:**
   - Home Page: `http://localhost:8080/`
   - Order Management: `http://localhost:8080/order-sender.html`
   - Delivery Partner: `http://localhost:8080/delivery-status.html`
   - Admin Dashboard: `http://localhost:8080/admin-dashboard.html`
   - RabbitMQ Management: `http://localhost:15672/` (guest/guest)

### Option 2: Local RabbitMQ Setup

1. **Install RabbitMQ locally:**
   - macOS: `brew install rabbitmq`
   - Linux: `apt-get install rabbitmq-server`
   - Or download from https://www.rabbitmq.com/download.html

2. **Start RabbitMQ:**
   - macOS: `brew services start rabbitmq`
   - Linux: `sudo systemctl start rabbitmq-server`

3. **Run the Spring Boot application:**
   ```bash
   ./mvnw spring-boot:run
   ```

## 📡 REST API Endpoints

### Order Endpoints

**Send New Order**
```http
POST /api/orders/send
Content-Type: application/json

{
  "customer_id": "CUST_123",
  "customer_name": "John Doe",
  "customer_phone": "555-1234",
  "restaurant_id": "REST_456",
  "restaurant_name": "Pizza Palace",
  "delivery_address": "123 Main St",
  "items": ["Margherita Pizza", "Coca Cola"],
  "total_amount": 25.99,
  "order_status": "PENDING"
}
```

**Confirm Order**
```http
POST /api/orders/confirm
Content-Type: application/json

{
  "order_id": "ORD_789",
  "customer_name": "John Doe",
  "restaurant_name": "Pizza Palace",
  "order_status": "CONFIRMED"
}
```

### Delivery Endpoints

**Assign Delivery**
```http
POST /api/delivery/assign
Content-Type: application/json

{
  "order_id": "ORD_789",
  "delivery_partner_id": "PARTNER_001",
  "delivery_partner_name": "Mike Johnson",
  "status": "ASSIGNED",
  "current_location": "Restaurant pickup point"
}
```

**Update Delivery Status**
```http
POST /api/delivery/update-status
Content-Type: application/json

{
  "delivery_id": "DEL_001",
  "order_id": "ORD_789",
  "delivery_partner_name": "Mike Johnson",
  "status": "IN_TRANSIT",
  "current_location": "Downtown area",
  "estimated_arrival": "5 mins"
}
```

### Message Endpoints

**Retrieve Messages by Routing Key**
```http
GET /api/messages/{routing_key}
```

**Get All Messages**
```http
GET /api/messages
```

**Send Message with Routing Key**
```http
POST /api/messages/send
Content-Type: application/json

{
  "routing_key": "order.new",
  "message": {
    "order_id": "ORD_123",
    "customer_name": "Jane Doe"
  }
}
```

**Clear Messages**
```http
DELETE /api/messages/{routing_key}
```

### Admin Endpoints

**Send Admin Log**
```http
POST /api/admin/log
Content-Type: application/json

{
  "message": "System maintenance completed"
}
```

**Get System Health**
```http
GET /api/health
```

**Get Configuration Info**
```http
GET /api/config
```

## 🖥️ Frontend Pages

### 1. **Home Page** (`/`)
Landing page with navigation to all dashboards and system information.

### 2. **Order Management** (`/order-sender.html`)
- **Features:**
  - Place new food orders
  - Add multiple items to order
  - Real-time message reception
  - Tab-based view for different roles (Restaurant, Customer, Delivery, Admin)
  - Auto-refresh every 2 seconds

- **Use Case:**
  - Customers: Place orders
  - Restaurants: Receive and confirm orders
  - Admins: Monitor all order activities

### 3. **Delivery Partner Dashboard** (`/delivery-status.html`)
- **Features:**
  - Update delivery status (Assigned, In Transit, Completed)
  - View active delivery assignments
  - Real-time tracking updates
  - Location and ETA management

- **Use Case:**
  - Delivery partners: Manage assigned deliveries
  - Update pickup and delivery status
  - Receive real-time delivery assignments

### 4. **Admin Dashboard** (`/admin-dashboard.html`)
- **Features:**
  - System statistics (orders, deliveries, confirmations)
  - Real-time event logs
  - Message type distribution
  - Send admin logs
  - Monitor all system events
  - Auto-refresh every 3 seconds

- **Use Case:**
  - Admins: Monitor entire system
  - View all messages and events
  - Generate system logs
  - Real-time analytics

## 🔧 Configuration

### Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Server
server.port=8080

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# Connection Pool
spring.rabbitmq.listener.simple.concurrency=5
spring.rabbitmq.listener.simple.max-concurrency=10

# Logging
logging.level.com.example.rabbitmq_demo=DEBUG
```

## 🧪 Testing the Application

### 1. **Start the System**
```bash
# Terminal 1: Start RabbitMQ
docker-compose up -d

# Terminal 2: Start Spring Boot app
./mvnw spring-boot:run
```

### 2. **Test Order Flow**
1. Open `http://localhost:8080/order-sender.html`
2. Fill in order details and click "Place Order"
3. Switch to "Restaurant" tab to see the new order
4. Click "Refresh" to see the message received

### 3. **Test Delivery Flow**
1. Open `http://localhost:8080/delivery-status.html`
2. Update delivery status
3. See updates in both Delivery and Customer dashboards

### 4. **Monitor Activities**
1. Open `http://localhost:8080/admin-dashboard.html`
2. View all system events and statistics in real-time

### 5. **RabbitMQ Management UI**
1. Visit `http://localhost:15672/`
2. Login with `guest/guest`
3. View queues, exchanges, connections, and message counts

## 📊 Key Models

### Order Model
```java
- orderId: String
- customerId: String
- customerName: String
- customerPhone: String
- restaurantId: String
- restaurantName: String
- deliveryAddress: String
- items: List<String>
- totalAmount: Double
- orderStatus: String (PENDING, CONFIRMED, READY, COMPLETED)
- timestamp: LocalDateTime
- estimatedDeliveryTime: String
```

### DeliveryStatus Model
```java
- deliveryId: String
- orderId: String
- deliveryPartnerId: String
- deliveryPartnerName: String
- status: String (ASSIGNED, IN_TRANSIT, DELIVERED, CANCELLED)
- currentLocation: String
- estimatedArrival: String
- timestamp: LocalDateTime
- customerId: String
```

### Notification Model
```java
- notificationId: String
- orderId: String
- recipientId: String
- recipientType: String (CUSTOMER, RESTAURANT, DELIVERY_PARTNER, ADMIN)
- notificationType: String
- message: String
- timestamp: LocalDateTime
```

## 🔐 Security Considerations

1. **Production Deployment:**
   - Change default RabbitMQ credentials
   - Use SSL/TLS for AMQP connections
   - Implement authentication/authorization
   - Use environment variables for sensitive data

2. **API Security:**
   - Add Spring Security for endpoint protection
   - Implement JWT token-based authentication
   - Add rate limiting
   - Use HTTPS in production

3. **Data Validation:**
   - Validate all incoming requests
   - Sanitize user inputs
   - Implement proper error handling

## 📈 Performance Optimization

1. **RabbitMQ Tuning:**
   - Adjust consumer concurrency based on load
   - Configure message prefetch limits
   - Use batching for bulk operations

2. **Database Optimization:**
   - Add indexes to frequently queried columns
   - Implement connection pooling
   - Use caching strategies

3. **Application Optimization:**
   - Enable gzip compression
   - Implement pagination for list endpoints
   - Use async processing where applicable

## 🐛 Troubleshooting

### RabbitMQ Connection Issues
```bash
# Check if RabbitMQ is running
docker ps | grep rabbitmq

# View RabbitMQ logs
docker logs food-delivery-rabbitmq

# Restart RabbitMQ
docker-compose restart rabbitmq
```

### Message Not Being Received
1. Check routing key spelling
2. Verify queue bindings in RabbitMQ UI
3. Check consumer logs for errors
4. Verify message format matches model

### High Memory Usage
1. Check message accumulation in queues
2. Clear old messages from storage
3. Adjust consumer concurrency
4. Implement message TTL

## 📚 Additional Resources

- [RabbitMQ Documentation](https://www.rabbitmq.com/documentation.html)
- [Spring AMQP Documentation](https://spring.io/projects/spring-amqp)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Docker Documentation](https://docs.docker.com/)

## 🤝 Contributing

Feel free to fork, modify, and improve this project!

## 📝 License

This project is open source and available under the MIT License.

## 👨‍💻 Author

Created as a demonstration of Spring Boot and RabbitMQ integration for food delivery systems.

---

## Quick Commands

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run

# Run tests
./mvnw test

# Start RabbitMQ
docker-compose up -d

# Stop RabbitMQ
docker-compose down

# View RabbitMQ logs
docker-compose logs -f rabbitmq

# Access RabbitMQ Management
open http://localhost:15672/

# Package as JAR
./mvnw clean package -DskipTests

# Run JAR
java -jar target/rabbitmq-demo-0.0.1-SNAPSHOT.jar
```

---

**Happy Coding! 🚀**
