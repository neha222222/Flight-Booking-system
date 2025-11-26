# Flight Booking Backend System

A microservices-based flight booking system built with Spring Boot, featuring distributed architecture with REST APIs, Kafka messaging, Redis caching, and JWT authentication.

## Architecture Overview

The system consists of 5 microservices:

1. **User Service** (Port 8081) - User registration, authentication, JWT tokens
2. **Booking Service** (Port 8082) - Flight search, booking management, seat reservation
3. **Payment Service** (Port 8083) - Payment processing, transaction management
4. **Notification Service** (Port 8084) - Email/SMS notifications via Kafka events
5. **API Gateway** (Port 8080) - Request routing, CORS handling

## Technology Stack

- **Framework**: Spring Boot 3.1.0
- **Build Tool**: Maven
- **Database**: H2 (in-memory for testing), PostgreSQL/MySQL for production
- **Caching**: Redis
- **Messaging**: Apache Kafka
- **Security**: Spring Security + JWT
- **Communication**: REST APIs + Kafka for async messaging

## Prerequisites

- Java 17+
- Maven 3.6+
- Redis Server (for caching)
- Apache Kafka (for messaging)

## Quick Start

### 1. Start Infrastructure Services

```bash
# Start Redis (macOS with Homebrew)
brew services start redis

# Start Kafka (macOS with Homebrew)
brew services start kafka
```

### 2. Build All Services

```bash
# From project root
mvn clean install
```

### 3. Start Services

Start each service in separate terminals:

```bash
# Terminal 1 - User Service
cd user-service && mvn spring-boot:run

# Terminal 2 - Booking Service
cd booking-service && mvn spring-boot:run

# Terminal 3 - Payment Service
cd payment-service && mvn spring-boot:run

# Terminal 4 - Notification Service
cd notification-service && mvn spring-boot:run

# Terminal 5 - API Gateway
cd api-gateway && mvn spring-boot:run
```

## API Endpoints

### User Service (8081)
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Booking Service (8082)
- `POST /api/bookings/search-flights` - Search available flights
- `POST /api/bookings/book` - Create new booking
- `GET /api/bookings/user/{userId}` - Get user bookings
- `GET /api/bookings/reference/{ref}` - Get booking by reference

### Payment Service (8083)
- `POST /api/payments/process` - Process payment
- `GET /api/payments/user/{userId}` - Get user payments
- `GET /api/payments/reference/{ref}` - Get payment by reference

### Notification Service (8084)
- `POST /api/notifications/email` - Send email notification
- `POST /api/notifications/sms` - Send SMS notification

### API Gateway (8080)
All above endpoints are accessible through the gateway with the same paths.

## Testing the System

### 1. Register a User
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "phoneNumber": "1234567890"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### 3. Search Flights
```bash
curl -X POST http://localhost:8082/api/bookings/search-flights \
  -H "Content-Type: application/json" \
  -d '{
    "departureAirport": "JFK",
    "arrivalAirport": "LAX",
    "departureDate": "2025-06-20T10:00:00",
    "passengers": 1
  }'
```

### 4. Create Booking
```bash
curl -X POST http://localhost:8082/api/bookings/book \
  -H "Content-Type: application/json" \
  -H "User-Id: 1" \
  -d '{
    "flightId": 1,
    "passengerName": "Test User",
    "passengerEmail": "test@example.com",
    "passengerPhone": "1234567890",
    "seatNumber": "12A"
  }'
```

### 5. Process Payment
```bash
curl -X POST http://localhost:8083/api/payments/process \
  -H "Content-Type: application/json" \
  -H "User-Id: 1" \
  -d '{
    "bookingId": 1,
    "bookingReference": "BK12345678",
    "amount": 299.99,
    "paymentMethod": "CREDIT_CARD",
    "cardNumber": "4111111111111111",
    "cardHolderName": "Test User",
    "expiryDate": "12/25",
    "cvv": "123"
  }'
```

## Configuration

### Database Configuration
Each service uses H2 in-memory database for testing. To switch to PostgreSQL/MySQL:

1. Update `pom.xml` dependencies
2. Modify `application.properties` with production database settings

### Kafka Topics
The system uses these Kafka topics:
- `booking-events` - Booking lifecycle events
- `payment-events` - Payment transaction events

### Redis Caching
Booking service caches flight search results for 30 minutes to improve performance.

## Security Features

- JWT-based authentication
- Password encryption with BCrypt
- Thread-safe seat booking with locks
- Request validation and error handling

## Monitoring & Health

Access H2 database consoles:
- User Service: http://localhost:8081/h2-console
- Booking Service: http://localhost:8082/h2-console
- Payment Service: http://localhost:8083/h2-console

JDBC URL: `jdbc:h2:mem:[servicename]db`
Username: `sa`
Password: `password`

## Production Deployment

For production deployment:

1. Replace H2 with PostgreSQL/MySQL
2. Configure external Redis cluster
3. Set up Kafka cluster
4. Configure proper JWT secrets
5. Set up proper email/SMS providers
6. Implement proper logging and monitoring
7. Add Docker containerization
