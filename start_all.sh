#!/bin/bash

BASE_DIR="/Users/bharath/Downloads/SOA_PROJECT"
LOG_DIR="$BASE_DIR/logs"
mkdir -p "$LOG_DIR"

# Point all client services to Render's live Eureka Registry
export EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE="${EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE:-https://voyagecraft-eureka.onrender.com/eureka/}"

echo "=========================================================="
echo " Starting VoyageCraft (PS030) Microservices Ecosystem"
echo "=========================================================="

start_service() {
    local name=$1
    local port=$2
    local dir="$BASE_DIR/$name"

    # Check if already running on port
    if lsof -i :$port >/dev/null 2>&1; then
        echo "[$name] is already running on port $port."
        return
    fi

    echo "Starting [$name] on port $port..."
    cd "$dir"
    JAR_FILE=$(ls target/*.jar 2>/dev/null | head -n 1)
    if [ -n "$JAR_FILE" ]; then
        nohup java -jar "$JAR_FILE" > "$LOG_DIR/$name.log" 2>&1 &
    else
        nohup ./mvnw spring-boot:run > "$LOG_DIR/$name.log" 2>&1 &
    fi
}

# 1. Start Eureka Server First
start_service "eureka-server" 8761

echo "Waiting 6 seconds for Eureka Server to initialize..."
sleep 6

# 2. Start Core Domain Services
start_service "auth-service" 8081
start_service "package-service" 8082
start_service "payment-service" 8084
start_service "booking-service" 8083
start_service "hotel-service" 8085
start_service "flight-service" 8086
start_service "userdata-service" 8087

echo "Waiting 8 seconds before starting API Gateway..."
sleep 8

# 3. Start API Gateway
start_service "api-gateway" 8080

echo ""
echo "=========================================================="
echo " All services launched in background!"
echo " Logs are available at: $LOG_DIR/<service>.log"
echo " Eureka Dashboard: http://localhost:8761"
echo " API Gateway:      http://localhost:8080"
echo "=========================================================="
