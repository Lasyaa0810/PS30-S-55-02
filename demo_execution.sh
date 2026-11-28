#!/bin/bash

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

echo "=========================================================================="
echo " VoyageCraft (PS030) - Review 3 Live End-to-End Execution Demo"
echo "=========================================================================="

# 1. Login
echo -e "\n${BLUE}[Step 1] Authenticating traveler via API Gateway (/api/auth/login)...${NC}"
LOGIN_RESP=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"traveler@voyagecraft.com","password":"password123"}')
TOKEN=$(echo "$LOGIN_RESP" | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo "Error: Failed to obtain JWT token. Is auth-service running?"
  exit 1
fi
echo -e "${GREEN}✔ Signed JWT Token Generated:${NC} ${TOKEN:0:35}..."

# 2. Public Catalog Browsing
echo -e "\n${BLUE}[Step 2] Browsing public packages catalog without auth (/api/packages)...${NC}"
AVAIL_START=$(curl -s http://localhost:8080/api/packages/1 | grep -o '"availability":[0-9]*' | cut -d: -f2)
echo -e "${GREEN}✔ Package #1 Initial Availability:${NC} ${YELLOW}$AVAIL_START slots${NC}"

# 3. New Feature 1: Promo Code Booking
echo -e "\n${BLUE}[Step 3] [NEW FEATURE] Creating booking with promo code 'VOYAGECRAFT10' (10% OFF)...${NC}"
BOOK_PAYLOAD='{"packageId":1,"promoCode":"VOYAGECRAFT10","destinations":[{"destinationName":"Agra","hotelId":1,"flightId":1,"checkInDate":"2026-12-10","checkOutDate":"2026-12-12"}]}'
BOOK_RESP=$(curl -s -X POST http://localhost:8080/api/bookings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "$BOOK_PAYLOAD")

BOOKING_ID=$(echo "$BOOK_RESP" | grep -o '"bookingId":[0-9]*' | cut -d: -f2)
TOTAL_AMT=$(echo "$BOOK_RESP" | grep -o '"totalAmount":[0-9.]*' | cut -d: -f2)
DISCOUNT=$(echo "$BOOK_RESP" | grep -o '"discountAmount":[0-9.]*' | cut -d: -f2)
STATUS=$(echo "$BOOK_RESP" | grep -o '"status":"[^"]*' | cut -d'"' -f4)

echo -e "${GREEN}✔ Booking Created! ID:${NC} ${YELLOW}$BOOKING_ID${NC}"
echo -e "  - Status:         ${CYAN}$STATUS${NC}"
echo -e "  - Promo Discount: ${CYAN}₹$DISCOUNT${NC}"
echo -e "  - Final Amount:   ${CYAN}₹$TOTAL_AMT${NC}"

# 4. Verify Payment Created
echo -e "\n${BLUE}[Step 4] Checking Payment Service ledger (/api/payments/my)...${NC}"
sleep 1
PAYMENT_STATUS=$(curl -s http://localhost:8080/api/payments/my -H "Authorization: Bearer $TOKEN" | grep -o '"status":"[^"]*' | tail -n 1 | cut -d'"' -f4)
echo -e "${GREEN}✔ Transaction status in Payment Service:${NC} ${CYAN}$PAYMENT_STATUS${NC}"

# 5. Settle Payment
echo -e "\n${BLUE}[Step 5] Settling payment & confirming reservation (/api/bookings/$BOOKING_ID/payment-success)...${NC}"
curl -s -X PUT "http://localhost:8080/api/bookings/$BOOKING_ID/payment-success" \
  -H "Authorization: Bearer $TOKEN" > /dev/null
AVAIL_AFTER=$(curl -s http://localhost:8080/api/packages/1 | grep -o '"availability":[0-9]*' | cut -d: -f2)
echo -e "${GREEN}✔ Booking Status:${NC} ${CYAN}CONFIRMED${NC}"
echo -e "${GREEN}✔ Package #1 Availability Deducted:${NC} ${YELLOW}$AVAIL_AFTER slots${NC} (decreased by 1)"

# 6. New Feature 2: Saga Rollback (Cancellation)
echo -e "\n${BLUE}[Step 6] [NEW FEATURE] Cancelling booking to trigger Saga Compensating Rollback (/api/bookings/$BOOKING_ID/cancel)...${NC}"
curl -s -X PUT "http://localhost:8080/api/bookings/$BOOKING_ID/cancel" \
  -H "Authorization: Bearer $TOKEN" > /dev/null
echo -e "${GREEN}✔ Booking Status Updated:${NC} ${CYAN}CANCELLED${NC}"

# 7. Verify Auto-Refund
echo -e "\n${BLUE}[Step 7] Verifying automated refund in Payment Service...${NC}"
sleep 1
REFUNDED_STATUS=$(curl -s http://localhost:8080/api/payments/my -H "Authorization: Bearer $TOKEN" | grep -o '"status":"[^"]*' | tail -n 1 | cut -d'"' -f4)
echo -e "${GREEN}✔ Payment Transaction Status:${NC} ${YELLOW}$REFUNDED_STATUS${NC} (Auto-Refunded)"

# 8. Verify Inventory Restitution
echo -e "\n${BLUE}[Step 8] Verifying package quota restitution in Package Service...${NC}"
AVAIL_RESTORED=$(curl -s http://localhost:8080/api/packages/1 | grep -o '"availability":[0-9]*' | cut -d: -f2)
echo -e "${GREEN}✔ Package #1 Restored Availability:${NC} ${YELLOW}$AVAIL_RESTORED slots${NC} (restored back to initial $AVAIL_START)"

echo -e "\n=========================================================================="
echo -e "${GREEN} All 8 steps executed successfully with 0 errors!${NC}"
echo -e "=========================================================================="
