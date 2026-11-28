#!/bin/bash

echo "=========================================================="
echo " Stopping all VoyageCraft Microservices..."
echo "=========================================================="

ports=(8761 8080 8081 8082 8083 8084 8085 8086 8087)

for port in "${ports[@]}"; do
    pid=$(lsof -ti :$port 2>/dev/null)
    if [ -n "$pid" ]; then
        echo "Killing process on port $port (PID: $pid)..."
        kill -9 $pid 2>/dev/null || true
    else
        echo "Port $port is clear."
    fi
done

echo "All services stopped."
