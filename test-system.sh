#!/bin/bash

# Flight Booking System Test Script

echo "=== Flight Booking System Test ==="

# Start all services in background
echo "Starting User Service..."
cd user-service
mvn spring-boot:run > user-service.log 2>&1 &
USER_PID=$!
cd ..

echo "Waiting for services to start..."
sleep 30

echo "Starting Booking Service..."
cd booking-service
mvn spring-boot:run > booking-service.log 2>&1 &
BOOKING_PID=$!
cd ..

sleep 15

echo "Starting Payment Service..."
cd payment-service
mvn spring-boot:run > payment-service.log 2>&1 &
PAYMENT_PID=$!
cd ..

sleep 15

echo "Starting Notification Service..."
cd notification-service
mvn spring-boot:run > notification-service.log 2>&1 &
NOTIFICATION_PID=$!
cd ..

sleep 15

echo "Starting API Gateway..."
cd api-gateway
mvn spring-boot:run > api-gateway.log 2>&1 &
GATEWAY_PID=$!
cd ..

sleep 20

echo "=== Testing API Endpoints ==="

# Test User Registration
echo "1. Testing User Registration..."
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "phoneNumber": "1234567890"
  }' \
  -w "\nStatus: %{http_code}\n"

echo -e "\n2. Testing User Login..."
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }' \
  -w "\nStatus: %{http_code}\n"

echo -e "\n3. Testing Flight Search..."
curl -X POST http://localhost:8082/api/bookings/search-flights \
  -H "Content-Type: application/json" \
  -d '{
    "departureAirport": "JFK",
    "arrivalAirport": "LAX",
    "departureDate": "2025-06-20T10:00:00",
    "passengers": 1
  }' \
  -w "\nStatus: %{http_code}\n"

echo -e "\n=== Test Complete ==="

# Cleanup
echo "Stopping services..."
kill $USER_PID $BOOKING_PID $PAYMENT_PID $NOTIFICATION_PID $GATEWAY_PID 2>/dev/null

echo "Test completed. Check service logs for details."
