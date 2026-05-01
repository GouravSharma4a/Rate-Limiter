# API Gateway with Rate Limiting, Authentication & Monitoring

A mini API Gateway system built with Java Spring Boot and MongoDB that provides centralized request routing, authentication, rate limiting, and comprehensive logging/monitoring.

## 🎯 Overview

This project demonstrates enterprise-grade backend infrastructure capabilities including:
- ✅ API Gateway pattern for centralized request routing
- ✅ Token-based JWT authentication
- ✅ Token Bucket rate limiting algorithm
- ✅ Comprehensive request/response logging
- ✅ Real-time monitoring and statistics
- ✅ Scalable architecture design

## 📋 Project Structure

```
src/
├── main/java/com/gateway/
│   ├── ApiGatewayApplication.java         # Application entry point
│   ├── config/
│   │   ├── SecurityConfig.java            # Password encoder bean
│   │   └── AsyncConfig.java               # Async logging configuration
│   ├── controller/
│   │   ├── AuthController.java            # Authentication endpoints
│   │   ├── MonitoringController.java      # Monitoring & admin endpoints
│   │   ├── UserServiceController.java     # Dummy user service
│   │   └── OrderServiceController.java    # Dummy order service
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── JwtResponse.java
│   │   └── ApiResponse.java
│   ├── exception/
│   │   └── GlobalExceptionHandler.java
│   ├── filter/
│   │   └── GatewayFilter.java             # Core middleware
│   ├── model/
│   │   ├── ApiLog.java                    # Request log document
│   │   ├── ApiUser.java                   # User credentials document
│   │   └── RateLimiter.java               # Rate limit counter document
│   ├── repository/
│   │   ├── ApiLogRepository.java
│   │   ├── ApiUserRepository.java
│   │   └── RateLimiterRepository.java
│   └── service/
│       ├── JwtService.java                # Token generation/validation
│       ├── AuthService.java               # User authentication
│       ├── TokenBucketRateLimiterService.java
│       └── ApiLogService.java
├── resources/
│   └── application.yml                    # Configuration (dev/prod profiles)
└── test/
    └── service/
        ├── TokenBucketRateLimiterServiceTest.java
        └── AuthServiceTest.java
```

## 🏗️ Architecture & Design

### System Components

```
┌──────────────────────────────────────────────────────────────┐
│                     Client Applications                       │
└──────────────────────────┬───────────────────────────────────┘
                           │ HTTP(S)
                           ▼
┌──────────────────────────────────────────────────────────────┐
│                      API Gateway                             │
├──────────────────────────────────────────────────────────────┤
│  1. GatewayFilter (Request Interceptor)                      │
│     ├─ Extract JWT token from Authorization header          │
│     ├─ Validate token & authenticate user                   │
│     ├─ Check rate limits (Token Bucket)                     │
│     └─ Log request details asynchronously                   │
├──────────────────────────────────────────────────────────────┤
│  2. Service Routers                                          │
│     ├─ /api/users → UserServiceController                   │
│     ├─ /api/orders → OrderServiceController                 │
│     └─ /api/auth → AuthController                           │
└──────────────────────────────────────────────────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
    ┌────────┐        ┌────────┐        ┌────────┐
    │ MongoDB│        │MongoDB │        │MongoDB │
    │ Logs   │        │ Users  │        │ Rate   │
    │Collection       │Collection       │Limiters
    └────────┘        └────────┘        └────────┘
```

### Rate Limiting: Token Bucket Algorithm

**Concept:**
- Each user/IP has a "bucket" containing tokens
- Tokens are consumed at a rate of 1 token per request
- Tokens are refilled over time at a constant rate
- When bucket is empty, requests are rejected (HTTP 429)

**Configuration:**
- Default: 100 requests per minute
- Burst capacity: 150 tokens (1.5x multiplier for burst handling)
- Token refill rate: 1.67 tokens/second

**Mathematical Formula:**
```
tokens_available = min(
    tokens_current + (refill_rate × seconds_elapsed),
    max_tokens
)

If tokens_available >= 1:
    Allow request
    tokens -= 1
Else:
    Reject with HTTP 429
```

**Advantages:**
- ✅ Handles burst traffic gracefully
- ✅ Fair token distribution
- ✅ Simple to implement & understand
- ✅ Predictable behavior

**Disadvantages:**
- ❌ Requires state management (DB operations)
- ❌ Not ideal for distributed systems without sync
- ✅ Solution: Use distributed cache (Redis) in production

### Authentication Flow: JWT Tokens

**User Registration:**
```
POST /api/auth/register?username=john&password=secret&email=john@example.com
↓
User created, password hashed with BCrypt
↓
API key generated
```

**Login & Token Generation:**
```
POST /api/auth/login
{
  "username": "john",
  "password": "secret"
}
↓
Password verified against hash
↓
JWT token generated (valid for 1 hour)
↓
Response: { "token": "eyJhbGc...", "expiresIn": 3600000 }
```

**Token Validation for Each Request:**
```
GET /api/users/123
Authorization: Bearer eyJhbGc...
↓
GatewayFilter extracts & validates token
↓
Extract username from token
↓
Allow/Reject request
```

**JWT Token Structure:**
```
Header:     { "alg": "HS512", "typ": "JWT" }
Payload:    { "sub": "username", "iat": 1234567, "exp": 1234567 }
Signature:  HMACSHA512(header.payload, secret)
```

## 🚀 K Features

### 1. **API Gateway Layer**
- Centralized entry point for all backend services
- Transparent request routing
- Request/response interception
- Cross-cutting concerns (auth, logging, rate limiting)

### 2. **Rate Limiting** 
- Token Bucket algorithm (configurable)
- Per-IP rate limiting
- Graceful degradation under high load
- Burst traffic support
- Real-time status monitoring

### 3. **Authentication**
- JWT token-based auth
- User registration & login
- BCrypt password hashing
- Token expiration & validation
- API key support

### 4. **Logging & Monitoring**
- Asynchronous request logging
- MongoDB persistence
- Request metrics & statistics
- Rate limit violation tracking
- User activity logs
- IP-based activity logs
- Health check endpoints

## 📦 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MongoDB 4.4+ (local or Docker)
- IDE (IntelliJ IDEA, VS Code, Eclipse)

### Installation

1. **Clone and navigate to project:**
```bash
cd RateLimiter
```

2. **Start MongoDB (using Docker):**
```bash
docker run -d -p 27017:27017 --name mongo mongo:latest
```

Or if MongoDB is installed locally:
```bash
mongod
```

3. **Build the project:**
```bash
mvn clean install
```

4. **Run the application:**
```bash
mvn spring-boot:run
```

Or using Java:
```bash
java -jar target/api-gateway-1.0.0.jar
```

The application will start on `http://localhost:8080`

## 🔧 API Endpoints

### Authentication Endpoints (Public)

**Register User:**
```bash
POST /api/auth/register
Params: username, password, email

curl -X POST "http://localhost:8080/api/auth/register" \
  -G -d "username=john" -d "password=secret" -d "email=john@example.com"
```

**Login:**
```bash
POST /api/auth/login
{
  "username": "john",
  "password": "secret"
}

curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"secret"}'
```

**Validate Token:**
```bash
GET /api/auth/validate
Header: Authorization: Bearer <token>

curl -X GET "http://localhost:8080/api/auth/validate" \
  -H "Authorization: Bearer eyJhbGc..."
```

### Protected Endpoints (Require JWT Token)

**Get User:**
```bash
GET /api/users/{userId}
Header: Authorization: Bearer <token>

curl -X GET "http://localhost:8080/api/users/123" \
  -H "Authorization: Bearer eyJhbGc..."
```

**Create User:**
```bash
POST /api/users
Header: Authorization: Bearer <token>

curl -X POST "http://localhost:8080/api/users" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane","email":"jane@example.com"}'
```

**Get Order:**
```bash
GET /api/orders/{orderId}
Header: Authorization: Bearer <token>

curl -X GET "http://localhost:8080/api/orders/ORD-123" \
  -H "Authorization: Bearer eyJhbGc..."
```

### Monitoring Endpoints

**Health Check:**
```bash
GET /api/monitoring/health
```

**Rate Limit Status:**
```bash
GET /api/monitoring/rate-limit-status/{identifier}
```

**Rate Limit Violations:**
```bash
GET /api/monitoring/rate-limit-violations
```

**User Logs:**
```bash
GET /api/monitoring/logs/user/{userId}
```

**IP Logs:**
```bash
GET /api/monitoring/logs/ip/{ipAddress}
```

**Gateway Statistics:**
```bash
GET /api/monitoring/stats
```

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Specific Test
```bash
mvn test -Dtest=TokenBucketRateLimiterServiceTest
```

### Integration Testing

Create test users:
```bash
curl -X POST "http://localhost:8080/api/auth/register" \
  -G -d "username=testuser1" -d "password=password123" -d "email=test1@example.com"

curl -X POST "http://localhost:8080/api/auth/register" \
  -G -d "username=testuser2" -d "password=password123" -d "email=test2@example.com"
```

Test rate limiting (send 101 requests within a minute):
```bash
#!/bin/bash
TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser1","password":"password123"}' | \
  jq -r '.data.token')

for i in {1..110}; do
  curl -X GET "http://localhost:8080/api/users/123" \
    -H "Authorization: Bearer $TOKEN"
  echo "Request $i"
done
```

## 📊 Performance Characteristics

### Rate Limiter

| Metric | Value |
|--------|-------|
| Algorithm | Token Bucket |
| Time Complexity (check) | O(1) |
| Space Complexity | O(n) where n = unique users/IPs |
| Database Operations | 1-2 per request |
| Response Impact | < 5ms average |

### Scalability Considerations

**Current Implementation (Single Instance):**
- ✅ Works well for < 1,000 concurrent users
- ✅ Suitable for dev/staging environments
- ⚠️ Potential bottleneck: MongoDB I/O for rate limiting

**Production Scaling:**
```
1. Use Redis for Rate Limiting State
   - Replace MongoDB with Redis for O(1) atomic operations
   - Sub-millisecond response times
   - Built-in TTL for token expiration
   
2. Distributed Rate Limiting
   - Implement Redis Cluster for high availability
   - Sync rate limiter state across instances
   - Consistent hashing for identifier mapping
   
3. Horizontal Scaling
   - Deploy multiple gateway instances behind load balancer
   - Use MongoDB connection pooling
   - Implement request correlation IDs for tracing
```

### Example Redis Integration (Future Enhancement)

```java
@Service
public class RedisRateLimiterService {
    private final RedisTemplate<String, Object> redisTemplate;
    
    public boolean allowRequest(String identifier) {
        String key = "rl:" + identifier;
        Long tokens = redisTemplate.opsForValue().increment(key);
        if (tokens == 1) {
            redisTemplate.expire(key, 1 minute); // Auto-reset after 1 min
        }
        return tokens <= 100; // Limit
    }
}
```

## 🔐 Security Features

1. **Password Security:**
   - BCrypt hashing (cost factor: 10)
   - Salted passwords
   - Never store plaintext passwords

2. **Token Security:**
   - HS512 HMAC signature
   - 256-bit secret key
   - Token expiration (1 hour default)
   - Httponly cookie support (future enhancement)

3. **Request Validation:**
   - Input sanitization
   - Request header validation
   - IP address verification

4. **Rate Limiting:**
   - Prevents brute force attacks
   - Protects against DDoS
   - Fair resource allocation

## 🐛 Logging Strategy

### Log Levels

```
DEBUG   - Token validation, rate limit decisions, service routing
INFO    - User authentication, registration, rate limit resets
WARN    - Failed authentication, rate limit violations
ERROR   - Exceptions, system failures, connection errors
```

### MongoDB Log Structure

```json
{
  "_id": ObjectId,
  "userId": "john",
  "ipAddress": "192.168.1.1",
  "endpoint": "/api/users/123",
  "method": "GET",
  "statusCode": 200,
  "responseTime": 45,
  "timestamp": "2024-01-15T10:30:45",
  "rateLimitExceeded": false,
  "requestBody": null,
  "responseBody": "...",
  "errorMessage": null
}
```

## 🎛️ Configuration

### Development Profile (`application-dev.yml`)
- MongoDB local connection
- JWT expiration: 1 hour
- Rate limit: 100 requests/minute
- Logging: DEBUG level

### Production Profile (`application-prod.yml`)
- MongoDB Atlas connection
- JWT expiration: 2 hours  
- Rate limit: 50 requests/minute
- Logging: INFO level
- Connection pooling enabled

### Activate Profile
```bash
# Development (default)
mvn spring-boot:run

# Production
mvn spring-boot:run -Dspring-boot.run.arguments='--spring.profiles.active=prod'
```

## 📈 Design Tradeoffs Explained

### 1. Token Bucket vs Sliding Window

| Aspect | Token Bucket | Sliding Window |
|--------|--------------|----------------|
| Burst Handling | ✅ Good | ❌ Strict limit |
| Implementation | ✅ Simple | ⚠️ Complex |
| Memory | ✅ O(1) per user | ❌ O(n) log entries |
| Fairness | ✅ Fair | ✅ Fair |
| Production Ready | ✅ Yes (with Redis) | ✅ Yes (but harder) |

**Choice: Token Bucket** - Better user experience, simpler implementation

### 2. MongoDB vs Redis for State

| Database | Pros | Cons | Use Case |
|----------|------|------|----------|
| MongoDB | Persistent, Query-rich, HA | Slower I/O | Dev/Testing, Logging |
| Redis | Fast, Atomic ops, Expire TTL | In-memory, Limited queries | Production Rate Limiting |

**Choice: MongoDB for Dev** + **Redis for Prod** - Best of both worlds

### 3. Synchronous vs Asynchronous Logging

**Asynchronous (@Async) logging:**
- ✅ Doesn't block request processing
- ✅ Better throughput & latency
- ❌ Risk of losing logs on crash (can use queue)

**Synchronous logging:**
- ✅ Guaranteed log persistence
- ❌ Blocks request (adds 5-10ms)

**Choice: Asynchronous** - Modern cloud-native approach

### 4. Per-IP vs Per-User Rate Limiting

**Per-User:**
- ✅ Fair to authenticated users
- ✅ Prevents single user abuse
- ❌ Doesn't protect against IPs with many users

**Per-IP:**
- ✅ Protects against DDoS
- ✅ Simple to implement
- ❌ Unfair to shared IP networks (offices, proxies)

**Choice: Hybrid (Future)** - Use Per-IP for public IPs, Per-User for authenticated

## 🚨 Error Handling

### HTTP Status Codes

| Code | Scenario | Response |
|------|----------|----------|
| 200 | Success | `{ "success": true, "data": ... }` |
| 201 | Created | `{ "success": true, "data": ... }` |
| 400 | Bad Request | `{ "success": false, "message": "..." }` |
| 401 | Unauthorized | `{ "success": false, "message": "Invalid token" }` |
| 429 | Rate Limited | `{ "success": false, "message": "Rate limit exceeded" }` |
| 500 | Server Error | `{ "success": false, "message": "Internal error" }` |

## 📚 System Design Questions & Answers

### Q1: How would this system scale to millions of users?

**Answer:**
1. **Rate Limiter:** Move from MongoDB to Redis Cluster for O(1) lookups
2. **Load Balancing:** Deploy multiple gateway instances behind NGINX/HAProxy
3. **Database:** Use MongoDB sharding by userId for horizontal scaling
4. **Caching:** Implement Redis cache for JWT claims to reduce DB hits
5. **Monitoring:** Use Prometheus + Grafana for observability
6. **Tracing:** Implement distributed tracing (Jaeger) for request tracking

### Q2: How to handle distributed rate limiting?

**Answer:**
```
Use distributed lock + Redis:
1. Acquire lock on rate limiter key
2. Read current tokens from Redis
3. Check if request allowed
4. Update tokens atomically (Lua script)
5. Release lock

This ensures consistency across instances.
```

### Q3: What about data consistency between logs and rate limits?

**Answer:**
- Rate limiting uses Redis (eventually consistent)
- Logs use MongoDB (durable, consistent)
- Acceptable tradeoff: We care more about rate limit accuracy
- Solution: Event sourcing for critical operations

### Q4: How to prevent token tampering?

**Answer:**
- JWT signature verification on every request
- Use strong secret key (256+ bits)
- Implement token refresh mechanism
- Add user-agent & IP binding to token claims
- Implement key rotation policy

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📄 License

MIT License - feel free to use for learning & projects

## 📞 Support

For questions or issues:
1. Check existing documentation
2. Review source code comments
3. Run unit tests as reference
4. Create detailed GitHub issue

---

**Built with Spring Boot 3.2, MongoDB, JWT & Redis-ready architecture**
