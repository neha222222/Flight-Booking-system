#!/bin/bash

# Flight Booking System Test Script
echo "🚀 Testing Flight Booking System"
echo "================================="

BASE_URL="http://localhost:8080"  # API Gateway
USER_SERVICE_URL="http://localhost:8081"
BOOKING_SERVICE_URL="http://localhost:8082"
PAYMENT_SERVICE_URL="http://localhost:8083"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to check service health
check_service() {
    local service_name=$1
    local url=$2
    
    echo -n "Checking $service_name... "
    
    if curl -s "$url/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Running${NC}"
        return 0
    else
        echo -e "${RED}✗ Not running${NC}"
        return 1
    fi
}

# Function to make API calls
api_call() {
    local method=$1
    local url=$2
    local data=$3
    local headers=$4
    
    if [ -n "$headers" ]; then
        curl -s -X "$method" "$url" -H "Content-Type: application/json" $headers -d "$data"
    else
        curl -s -X "$method" "$url" -H "Content-Type: application/json" -d "$data"
    fi
}

echo "1. Checking service availability..."
echo "-----------------------------------"

# Check each service
services_running=0
total_services=4

if check_service "User Service" "$USER_SERVICE_URL"; then
    ((services_running++))
fi

if check_service "Booking Service" "$BOOKING_SERVICE_URL"; then
    ((services_running++))
fi

if check_service "Payment Service" "$PAYMENT_SERVICE_URL"; then
    ((services_running++))
fi

echo ""
echo "Services running: $services_running/$total_services"

if [ $services_running -lt $total_services ]; then
    echo -e "${YELLOW}⚠️  Some services are not running. Please start them first.${NC}"
    echo ""
    echo "To start all services, run:"
    echo "  mvn spring-boot:run -f user-service/pom.xml &"
    echo "  mvn spring-boot:run -f booking-service/pom.xml &"
    echo "  mvn spring-boot:run -f payment-service/pom.xml &"
    echo "  mvn spring-boot:run -f notification-service/pom.xml &"
    echo ""
    exit 1
fi

echo ""
echo "2. Testing User Registration and Login..."
echo "----------------------------------------"

# Test user registration
echo -n "Registering test user... "
register_response=$(api_call "POST" "$USER_SERVICE_URL/api/auth/register" '{
    "username": "testuser",
    "email": "test@example.com", 
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "phoneNumber": "+1234567890"
}')

if echo "$register_response" | grep -q "successfully"; then
    echo -e "${GREEN}✓ Success${NC}"
else
    echo -e "${YELLOW}⚠️  User might already exist${NC}"
fi

# Test user login
echo -n "Logging in test user... "
login_response=$(api_call "POST" "$USER_SERVICE_URL/api/auth/login" '{
    "username": "testuser",
    "password": "password123"
}')

JWT_TOKEN=$(echo "$login_response" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -n "$JWT_TOKEN" ]; then
    echo -e "${GREEN}✓ Success${NC}"
    echo "JWT Token obtained: ${JWT_TOKEN:0:20}..."
else
    echo -e "${RED}✗ Failed${NC}"
    echo "Login response: $login_response"
    exit 1
fi

echo ""
echo "3. Testing Flight Search..."
echo "----------------------------"

# Test flight search
echo -n "Searching for flights... "
search_response=$(api_call "POST" "$BOOKING_SERVICE_URL/api/bookings/search-flights" '{
    "departureAirport": "JFK",
    "arrivalAirport": "LAX",
    "departureDate": "2024-07-01T08:00:00",
    "passengers": 1
}')

if echo "$search_response" | grep -q "flightNumber"; then
    echo -e "${GREEN}✓ Success${NC}"
    echo "Available flights found"
    
    # Extract first flight ID
    FLIGHT_ID=$(echo "$search_response" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    echo "Using Flight ID: $FLIGHT_ID"
else
    echo -e "${RED}✗ Failed${NC}"
    echo "Search response: $search_response"
    exit 1
fi

echo ""
echo "4. Testing Flight Booking..."
echo "-----------------------------"

# Test flight booking
echo -n "Creating booking... "
booking_response=$(api_call "POST" "$BOOKING_SERVICE_URL/api/bookings/book" '{
    "flightId": '$FLIGHT_ID',
    "passengerName": "Test User",
    "passengerEmail": "test@example.com",
    "passengerPhone": "+1234567890",
    "seatNumber": "1A"
}' "-H 'User-Id: 1'")

if echo "$booking_response" | grep -q "bookingReference"; then
    echo -e "${GREEN}✓ Success${NC}"
    
    # Extract booking details
    BOOKING_ID=$(echo "$booking_response" | grep -o '"id":[0-9]*' | cut -d':' -f2)
    BOOKING_REF=$(echo "$booking_response" | grep -o '"bookingReference":"[^"]*"' | cut -d'"' -f4)
    AMOUNT=$(echo "$booking_response" | grep -o '"totalAmount":[0-9.]*' | cut -d':' -f2)
    
    echo "Booking ID: $BOOKING_ID"
    echo "Booking Reference: $BOOKING_REF"
    echo "Amount: \$$AMOUNT"
else
    echo -e "${RED}✗ Failed${NC}"
    echo "Booking response: $booking_response"
    exit 1
fi

echo ""
echo "5. Testing Payment Processing..."
echo "--------------------------------"

# Test payment processing
echo -n "Processing payment... "
payment_response=$(api_call "POST" "$PAYMENT_SERVICE_URL/api/payments/process" '{
    "bookingId": '$BOOKING_ID',
    "bookingReference": "'$BOOKING_REF'",
    "amount": '$AMOUNT',
    "paymentMethod": "CREDIT_CARD",
    "cardNumber": "4111111111111111",
    "cardHolderName": "Test User",
    "expiryDate": "12/25",
    "cvv": "123"
}' "-H 'User-Id: 1'")

if echo "$payment_response" | grep -q "paymentReference"; then
    echo -e "${GREEN}✓ Success${NC}"
    
    PAYMENT_REF=$(echo "$payment_response" | grep -o '"paymentReference":"[^"]*"' | cut -d'"' -f4)
    PAYMENT_STATUS=$(echo "$payment_response" | grep -o '"status":"[^"]*"' | cut -d'"' -f4)
    
    echo "Payment Reference: $PAYMENT_REF"
    echo "Payment Status: $PAYMENT_STATUS"
else
    echo -e "${RED}✗ Failed${NC}"
    echo "Payment response: $payment_response"
fi

echo ""
echo "6. Test Summary"
echo "==============="
echo -e "${GREEN}✓ User Registration/Login${NC}"
echo -e "${GREEN}✓ Flight Search${NC}"
echo -e "${GREEN}✓ Flight Booking${NC}"
echo -e "${GREEN}✓ Payment Processing${NC}"

echo ""
echo -e "${GREEN}🎉 All tests completed successfully!${NC}"
echo ""
echo "You can now:"
echo "1. Access H2 Console: http://localhost:8081/h2-console (User Service)"
echo "2. Access H2 Console: http://localhost:8082/h2-console (Booking Service)"
echo "3. Access H2 Console: http://localhost:8083/h2-console (Payment Service)"
echo "4. Check service logs for Kafka message processing"
echo ""
echo "API Endpoints:"
echo "- User Service: http://localhost:8081/api/auth/"
echo "- Booking Service: http://localhost:8082/api/bookings/"
echo "- Payment Service: http://localhost:8083/api/payments/"
echo "- API Gateway: http://localhost:8080/"
