#!/bin/bash

# Flight Booking System Startup Script
echo "🚀 Starting Flight Booking System Services"
echo "=========================================="

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to start a service
start_service() {
    local service_name=$1
    local service_dir=$2
    local port=$3
    
    echo -e "${BLUE}Starting $service_name on port $port...${NC}"
    cd "$service_dir"
    mvn spring-boot:run > "../logs/${service_name}.log" 2>&1 &
    echo $! > "../logs/${service_name}.pid"
    cd ..
    sleep 2
}

# Create logs directory
mkdir -p logs

echo -e "${YELLOW}Building all services first...${NC}"
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "Build failed! Please check for compilation errors."
    exit 1
fi

echo -e "${GREEN}Build successful!${NC}"
echo ""

# Start services in order
echo "Starting services (this may take a few minutes)..."
echo ""

start_service "User-Service" "user-service" "8081"
start_service "Booking-Service" "booking-service" "8082"
start_service "Payment-Service" "payment-service" "8083"
start_service "Notification-Service" "notification-service" "8084"
start_service "API-Gateway" "api-gateway" "8080"

echo ""
echo -e "${GREEN}All services are starting up...${NC}"
echo ""
echo "Service URLs:"
echo "• User Service:         http://localhost:8081"
echo "• Booking Service:      http://localhost:8082"
echo "• Payment Service:      http://localhost:8083"
echo "• Notification Service: http://localhost:8084"
echo "• API Gateway:          http://localhost:8080"
echo ""
echo "H2 Database Consoles:"
echo "• User DB:              http://localhost:8081/h2-console"
echo "• Booking DB:           http://localhost:8082/h2-console"
echo "• Payment DB:           http://localhost:8083/h2-console"
echo ""
echo "Wait 30-60 seconds for all services to fully start, then run:"
echo "  ./test-complete-system.sh"
echo ""
echo "To stop all services, run:"
echo "  ./stop-services.sh"
echo ""
echo "View logs with:"
echo "  tail -f logs/user-service.log"
echo "  tail -f logs/booking-service.log"
echo "  tail -f logs/payment-service.log"
echo "  tail -f logs/notification-service.log"
echo "  tail -f logs/api-gateway.log"
