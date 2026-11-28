#!/bin/bash

echo "=========================================================="
echo " VoyageCraft (PS030) Microservices Status Check"
echo "=========================================================="

services=(
    "EUREKA-SERVER:8761"
    "API-GATEWAY:8080"
    "AUTH-SERVICE:8081"
    "PACKAGE-SERVICE:8082"
    "BOOKING-SERVICE:8083"
    "PAYMENT-SERVICE:8084"
    "HOTEL-SERVICE:8085"
    "FLIGHT-SERVICE:8086"
    "USERDATA-SERVICE:8087"
)

echo "--- Local Port Bindings ---"
for entry in "${services[@]}"; do
    name="${entry%%:*}"
    port="${entry##*:}"
    if lsof -i :$port >/dev/null 2>&1; then
        echo -e "  [✔] $name is RUNNING on port $port"
    else
        echo -e "  [✘] $name is NOT running on port $port"
    fi
done

echo ""
echo "--- Eureka Service Registry (http://localhost:8761) ---"
curl -s http://localhost:8761/eureka/apps -H "Accept: application/json" | python3 -c '
import sys, json
try:
    data = json.load(sys.stdin)
    apps = data.get("applications", {}).get("application", [])
    if not apps:
        print("  Waiting for heartbeats... Services usually register within 15-30s.")
    else:
        for app in apps:
            app_name = app.get("name")
            instances = app.get("instance", [])
            names = [inst.get("instanceId", "unknown") + " (" + inst.get("status", "") + ")" for inst in instances]
            print(f"  [✔] {app_name}: {len(instances)} instance(s) -> {names}")
except Exception as e:
    print("  Eureka query response:", e)
'
