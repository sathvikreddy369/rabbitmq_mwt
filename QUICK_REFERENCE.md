# 🚀 Developer Quick Reference Card

## One-Liner Commands

```bash
# Start everything
docker-compose up -d && ./mvnw spring-boot:run

# Stop everything
docker-compose down && pkill -f spring-boot

# Clean & rebuild
./mvnw clean install -DskipTests

# Just run (RabbitMQ must be running)
./mvnw spring-boot:run

# Run with debugging
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

---

## Key URLs

| Purpose | URL |
|---------|-----|
| Home Page | http://localhost:8080/ |
| Order Dashboard | http://localhost:8080/order-sender.html |
| Delivery Dashboard | http://localhost:8080/delivery-status.html |
| Admin Dashboard | http://localhost:8080/admin-dashboard.html |
| API Health | http://localhost:8080/api/health |
| API Config | http://localhost:8080/api/config |
| RabbitMQ UI | http://localhost:15672/ (guest/guest) |

---

## API Quick Reference

### Send Order
```bash
curl -X POST http://localhost:8080/api/orders/send \
  -H "Content-Type: application/json" \
  -d '{"customer_name":"John","customer_phone":"555-1234","restaurant_name":"Pizza Palace","delivery_address":"123 Main","items":["Pizza"],"total_amount":20.00}'
```

### Get Messages
```bash
curl http://localhost:8080/api/messages/order.new
```

### Assign Delivery
```bash
curl -X POST http://localhost:8080/api/delivery/assign \
  -H "Content-Type: application/json" \
  -d '{"order_id":"ORD_123","delivery_partner_name":"John","current_location":"Restaurant"}'
```

### Clear Messages
```bash
curl -X DELETE http://localhost:8080/api/messages/order.new
```

---

## RabbitMQ Queues & Keys

| Queue | Binding Keys | Purpose |
|-------|--------------|---------|
| restaurant_queue | order.new | New orders |
| customer_queue | order.confirmed, delivery.in_transit, delivery.completed | Order & Delivery updates |
| delivery_queue | delivery.assigned, order.confirmed | Delivery assignments |
| admin_queue | admin.logs | System events |

---

## Project Directory Structure Quick Map

```
src/main/java/
├── config/          → RabbitMQConfig (Exchanges, Queues, Bindings)
├── controller/      → REST API endpoints
├── model/          → Order, DeliveryStatus, Notification classes
├── producer/       → Message publishing (RabbitTemplate)
├── consumer/       → Message listening (@RabbitListener)
└── service/        → MessageStorageService (In-memory storage)

src/main/resources/
├── application.properties → Configuration
└── templates/              → HTML frontend pages
    ├── index.html          → Home
    ├── order-sender.html   → Orders
    ├── delivery-status.html → Deliveries
    └── admin-dashboard.html → Admin
```

---

## Debugging Tips

### Check Application Logs
```bash
tail -f /var/log/spring.log
# Or in Spring Boot:
# Check console output for [INFO] tags
```

### Check RabbitMQ
```bash
# View RabbitMQ logs
docker logs food-delivery-rabbitmq

# Check queue status
# Visit: http://localhost:15672/
# Queues section shows message counts
```

### Test API
```bash
# Quick test
curl -i http://localhost:8080/api/health

# Verbose output
curl -v http://localhost:8080/api/health
```

### Common Issues

| Issue | Solution |
|-------|----------|
| Port 8080 in use | `lsof -i :8080` then `kill -9 <PID>` |
| RabbitMQ not responding | `docker logs food-delivery-rabbitmq` |
| Build fails | `./mvnw clean -U install` |
| No messages received | Check routing keys match queue bindings |

---

## File Important Lines Reference

| File | Key Lines | Purpose |
|------|-----------|---------|
| RabbitMQConfig.java | 1-40 | Exchange & Queue setup |
| RabbitMQConfig.java | 60-110 | Bindings configuration |
| MessageProducer.java | 30-70 | Sending orders |
| MessageConsumer.java | 20-50 | Receiving messages |
| MessageController.java | 1-100 | REST endpoints |
| order-sender.html | 150-200 | Form submission |
| delivery-status.html | 200-250 | Status updates |
| admin-dashboard.html | 200-300 | Statistics display |

---

## Development Workflow

### Adding New Feature

1. **Add Router/Queue** → `RabbitMQConfig.java`
```java
public static final String NEW_ROUTING_KEY = "feature.new";
```

2. **Create Model** → `model/Feature.java`
```java
public class Feature { /* properties */ }
```

3. **Add Producer Method** → `producer/MessageProducer.java`
```java
public void sendFeature(Feature feature) { /* publish */ }
```

4. **Add Consumer Method** → `consumer/MessageConsumer.java`
```java
@RabbitListener(queues = "feature_queue")
public void receiveFeature(Feature feature) { /* handle */ }
```

5. **Add API Endpoint** → `controller/MessageController.java`
```java
@PostMapping("/feature/send")
public ResponseEntity<?> sendFeature(@RequestBody Feature feature) { /* process */ }
```

6. **Add Frontend** → `templates/feature.html`

---

## Testing Checklist

- [ ] Application starts without errors
- [ ] RabbitMQ is running and accessible
- [ ] Can access http://localhost:8080/
- [ ] Order form works on order-sender.html
- [ ] Messages appear in real-time
- [ ] Delivery status updates work
- [ ] Admin dashboard shows statistics
- [ ] RabbitMQ UI shows queues and messages
- [ ] API endpoints respond correctly
- [ ] No console errors in browser

---

## Performance Tips

### For Development
- Reduce refresh interval for faster feedback (in HTML): Change `2000` to `1000` ms
- Disable caching: Add `no-cache` headers
- Use browser DevTools throttling to test slow networks

### For Production
- Increase consumer concurrency: `spring.rabbitmq.listener.simple.concurrency=20`
- Enable message batching
- Add Redis caching layer
- Use database persistence
- Add rate limiting
- Monitor with Prometheus

---

## Database Migration Steps (Future)

```java
// 1. Add dependency in pom.xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

// 2. Create entity
@Entity
public class OrderEntity { /* fields */ }

// 3. Create repository
@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {}

// 4. Update service to use repository instead of HashMap
```

---

## Security Checklist

- [ ] Change default RabbitMQ password
- [ ] Add Spring Security to API
- [ ] Implement JWT tokens
- [ ] Use HTTPS in production
- [ ] Validate all inputs
- [ ] Sanitize outputs
- [ ] Add CORS restrictions
- [ ] Implement rate limiting
- [ ] Use environment variables for secrets
- [ ] Add request logging

---

## Deployment Checklist

- [ ] Update `application.properties` for production
- [ ] Build production JAR: `./mvnw clean package -DskipTests`
- [ ] Test JAR: `java -jar target/rabbitmq-demo-0.0.1-SNAPSHOT.jar`
- [ ] Configure RabbitMQ for production
- [ ] Set up SSL/TLS certificates
- [ ] Configure firewall rules
- [ ] Set up logging and monitoring
- [ ] Create backup strategy
- [ ] Document deployment steps
- [ ] Test rollback procedure

---

## Useful Maven Commands

```bash
./mvnw clean          # Clean build
./mvnw install        # Build & install locally
./mvnw package        # Create JAR
./mvnw compile        # Compile only
./mvnw test           # Run tests
./mvnw -U install     # Force update dependencies
./mvnw dependency:tree # View dependencies
```

---

## Environment Variables

```bash
# Database (when added)
DATABASE_URL=jdbc:postgresql://localhost:5432/food_delivery
DATABASE_USER=postgres
DATABASE_PASS=password

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASS=guest

# Application
APP_PORT=8080
LOG_LEVEL=INFO
```

---

## Browser DevTools

### Console Tab
```javascript
// Quick API test
fetch('http://localhost:8080/api/health').then(r => r.json()).then(console.log)
```

### Network Tab
- Monitor API calls
- Check response times
- Verify message counts
- Debug CORS issues

### Application Tab
- Clear LocalStorage
- View cookies
- Check session storage

---

## Important Configuration Options

| Property | Default | Purpose |
|----------|---------|---------|
| server.port | 8080 | Application port |
| spring.rabbitmq.host | localhost | RabbitMQ host |
| spring.rabbitmq.port | 5672 | RabbitMQ port |
| logging.level.* | INFO | Log level |
| spring.rabbitmq.listener.simple.concurrency | 5 | Consumer threads |
| spring.rabbitmq.listener.simple.max-concurrency | 10 | Max consumer threads |

---

## Quick Git Commands (if using version control)

```bash
git add .
git commit -m "Add feature: ..."
git push origin main

# View changes
git status
git diff
git log --oneline

# Create branch
git checkout -b feature/new-feature
```

---

## Documentation Files Location

| Document | Purpose | Lines |
|----------|---------|-------|
| README.md | Full documentation | 379 |
| QUICK_START.md | Quick setup guide | 217 |
| API_DOCUMENTATION.md | API reference | 439 |
| PROJECT_SUMMARY.md | Project overview | 350+ |
| QUICK_REFERENCE.md | This file | 400+ |

---

**Print this page for quick reference! 📋**

Happy Coding! 🎉
