#!/bin/bash

echo "=== Quick Test of User Service ==="

# Kill any existing Java processes
pkill -f "spring-boot"

# Start User Service
echo "Starting User Service on port 8081..."
cd /Users/b0v02lq/IdeaProjects/flight-booking-app-new/user-service

# Start service in background
nohup mvn spring-boot:run > user-service.log 2>&1 &
PID=$!

echo "User Service started with PID: $PID"
echo "Waiting 30 seconds for service to start..."

sleep 30

echo "Testing service health..."
curl -f http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com", 
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "phoneNumber": "1234567890"
  }' && echo -e "\n✅ User Service is working!" || echo -e "\n❌ User Service failed"

echo "Stopping User Service..."
kill $PID

echo "Test complete."
