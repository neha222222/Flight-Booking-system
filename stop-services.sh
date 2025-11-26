#!/bin/bash

# Flight Booking System Stop Script
echo "🛑 Stopping Flight Booking System Services"
echo "========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m' # No Color

# Function to stop a service
stop_service() {
    local service_name=$1
    
    if [ -f "logs/${service_name}.pid" ]; then
        local pid=$(cat "logs/${service_name}.pid")
        if ps -p "$pid" > /dev/null 2>&1; then
            echo -n "Stopping $service_name (PID: $pid)... "
            kill "$pid"
            sleep 2
            
            if ps -p "$pid" > /dev/null 2>&1; then
                echo "Force killing..."
                kill -9 "$pid"
            fi
            
            echo -e "${GREEN}✓ Stopped${NC}"
        else
            echo "$service_name was not running"
        fi
        rm -f "logs/${service_name}.pid"
    else
        echo "$service_name PID file not found"
    fi
}

# Stop all services
stop_service "API-Gateway"
stop_service "Notification-Service"
stop_service "Payment-Service"
stop_service "Booking-Service"
stop_service "User-Service"

# Also kill any remaining Spring Boot processes
echo ""
echo "Cleaning up any remaining Java processes..."
pkill -f "spring-boot:run" 2>/dev/null || true

echo ""
echo -e "${GREEN}All services stopped!${NC}"
