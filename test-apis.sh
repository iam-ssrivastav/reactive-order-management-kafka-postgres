#!/bin/bash

# Configuration
BASE_URL="http://localhost:8080"
ECHO_PREFIX="[TEST]"

echo "$ECHO_PREFIX Starting End-to-End API Test for Order Management System..."

# 1. Health Check
echo -e "\n$ECHO_PREFIX 1. Checking Application Health..."
curl -s "$BASE_URL/actuator/health" | grep -q "UP" && echo "Result: SUCCESS (App is UP)" || echo "Result: FAILED"

# 2. Add Inventory for Product 101
echo -e "\n$ECHO_PREFIX 2. Adding Stock for Product ID 101..."
curl -X POST -s "$BASE_URL/api/inventory/101/add?quantity=200"
echo -e "\nResult: Stock Added"

# 3. Add Inventory for Product 102
echo -e "\n$ECHO_PREFIX 3. Adding Stock for Product ID 102..."
curl -X POST -s "$BASE_URL/api/inventory/102/add?quantity=50"
echo -e "\nResult: Stock Added"

# 4. View Current Inventory
echo -e "\n$ECHO_PREFIX 4. Viewing All Inventory Stock..."
curl -s "$BASE_URL/api/inventory"
echo -e "\n"

# 5. Place an Order for Product 101
echo -e "\n$ECHO_PREFIX 5. Placing Order (Quantity: 10) for Product 101..."
ORDER_RESPONSE=$(curl -X POST -s "$BASE_URL/api/orders" \
-H "Content-Type: application/json" \
-d '{
  "customerId": "tester_01",
  "productId": 101,
  "quantity": 10
}')
echo "$ORDER_RESPONSE"

# 6. Place an Order for Product 102
echo -e "\n$ECHO_PREFIX 6. Placing Order (Quantity: 5) for Product 102..."
curl -X POST -s "$BASE_URL/api/orders" \
-H "Content-Type: application/json" \
-d '{
  "customerId": "tester_02",
  "productId": 102,
  "quantity": 5
}'
echo -e "\n"

# 7. Get All Orders
echo -e "\n$ECHO_PREFIX 7. Listing All Placed Orders..."
curl -s "$BASE_URL/api/orders"
echo -e "\n"

# 8. Check Inventory Deduction (Verification)
echo -e "\n$ECHO_PREFIX 8. Verifying Inventory Deduction for Product 101 (Should be 190)..."
curl -s "$BASE_URL/api/inventory/101"
echo -e "\n"

# 9. Verify Metrics Endpoint
echo -e "\n$ECHO_PREFIX 9. Checking Prometheus Metrics..."
curl -s "$BASE_URL/actuator/prometheus" | head -n 10

echo -e "\n$ECHO_PREFIX End-to-End Test Completed."
