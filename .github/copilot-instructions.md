<!-- Use this file to provide workspace-specific custom instructions to Copilot. For more details, visit https://code.visualstudio.com/docs/copilot/copilot-customization#_use-a-githubcopilotinstructionsmd-file -->

# Flight Booking System - Copilot Instructions

This is a microservices-based flight booking system built with Spring Boot and Java 17.

## Architecture
- **User Service** (Port 8081): Authentication, JWT tokens, user management
- **Booking Service** (Port 8082): Flight search, seat reservation, Redis caching
- **Payment Service** (Port 8083): Payment processing, transaction management
- **Notification Service** (Port 8084): Email/SMS notifications via Kafka
- **API Gateway** (Port 8080): Request routing and aggregation

## Technologies
- Spring Boot 3.1.0
- Maven for build management
- H2 Database (in-memory for testing)
- Redis for caching
- Apache Kafka for messaging
- Spring Security + JWT
- Thread locks for seat booking consistency

## Key Features
- JWT-based authentication
- Distributed architecture with REST APIs
- Asynchronous messaging with Kafka
- Redis caching for performance
- Thread-safe seat booking
- Mock payment gateway
- Email/SMS notifications

## Development Guidelines
- Each microservice is independently deployable
- Use appropriate Spring Boot starters for each service
- Follow REST API best practices
- Implement proper error handling and validation
- Use Kafka for inter-service communication
- Cache frequently accessed data in Redis
- Implement thread safety for concurrent operations

# Flight Booking System - Copilot Instructions

This is a microservices-based flight booking system built with Spring Boot and Java 17.

## Architecture
- **User Service** (Port 8081): Authentication, JWT tokens, user management
- **Booking Service** (Port 8082): Flight search, seat reservation, Redis caching
- **Payment Service** (Port 8083): Payment processing, transaction management
- **Notification Service** (Port 8084): Email/SMS notifications via Kafka
- **API Gateway** (Port 8080): Request routing and aggregation

## Technologies
- Spring Boot 3.1.0
- Maven for build management
- H2 Database (in-memory for testing)
- Redis for caching
- Apache Kafka for messaging
- Spring Security + JWT
- Thread locks for seat booking consistency

## Key Features
- JWT-based authentication
- Distributed architecture with REST APIs
- Asynchronous messaging with Kafka
- Redis caching for performance
- Thread-safe seat booking
- Mock payment gateway
- Email/SMS notifications

## Development Guidelines
- Each microservice is independently deployable
- Use appropriate Spring Boot starters for each service
- Follow REST API best practices
- Implement proper error handling and validation
- Use Kafka for inter-service communication
- Cache frequently accessed data in Redis
- Implement thread safety for concurrent operations
