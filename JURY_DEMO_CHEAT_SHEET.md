# VoyageCraft (PS030) - Hackathon Review 2 Cheat Sheet
## Top 7 Postman Requests & Workspace Run Guide

---

## Part 1: How to Run in Your Workspace

### Why you got "Selection does not contain a main type" in STS:
In your screenshot, the editor tab was focused on `application.properties`. When you click the generic green **Run** button at the top, Eclipse tries to run the active tab as a Java application. Since `application.properties` does not have a `public static void main`, Eclipse displays that error.

---

### Option A: The Fastest Way (Single Terminal Command)
Because running 9 microservices individually inside Eclipse consumes high GUI memory, use the terminal script already configured in your workspace:

```bash
# 1. Open Terminal in your project directory
cd /Users/bharath/Downloads/SOA_PROJECT

# 2. Start all services in the background
./start_all.sh

# 3. Verify all 9 services are running and registered with Eureka
./check_status.sh

# 4. When the review is finished, stop all services
./stop_all.sh
```

---

### Option B: Running Inside Spring Tools for Eclipse (STS)
If you want to run services from Eclipse/STS:

1. Look at the **Package Explorer** on the left side of STS.
2. To run **Eureka Server**:
   - Right-click the folder **`eureka-server`** $\rightarrow$ **Run As** $\rightarrow$ **Spring Boot App**.
   - *(Or expand `src/main/java` $\rightarrow$ `com.travello` $\rightarrow$ right-click `EurekaServerApplication.java` $\rightarrow$ Run As $\rightarrow$ Spring Boot App).*
3. Next, start the other services one by one (Right-click project $\rightarrow$ **Run As** $\rightarrow$ **Spring Boot App**):
   - `auth-service`
   - `package-service`
   - `payment-service`
   - `booking-service`
   - `api-gateway`
4. **Boot Dashboard (Easiest inside STS):**
   - Look at the bottom-left pane in STS labeled **Boot Dashboard**.
   - You will see all microservices listed with red/green circles.
   - Simply select them and click the green **(Re)start** icon on the Boot Dashboard toolbar.

---

## Part 2: Top 7 Postman Requests (Sequential Demo Flow)

We created a simplified Postman collection with **ONLY these 7 requests numbered in order**:  
📂 **[VoyageCraft_JURY_DEMO.postman_collection.json](file:///Users/bharath/Downloads/SOA_PROJECT/VoyageCraft_JURY_DEMO.postman_collection.json)**  
*(Import this into Postman via Import -> Drag and Drop)*

---

### 🟢 Request 1: Login & Get JWT Token
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/auth/login`
* **Headers:** `Content-Type: application/json`
* **Body:**
  ```json
  {
    "email": "traveler@voyagecraft.com",
    "password": "password123"
  }
  ```
* **Expected Status:** `200 OK`
* **What to tell the Jury:**  
  *"We authenticate traveler credentials through our Auth Service using BCrypt password verification and generate an HMAC-SHA signed JWT token. The token is automatically saved to our Postman environment variable `{{jwtToken}}` for subsequent requests."*

---

### 🟢 Request 2: View Packages (Public Route)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/packages`
* **Headers:** None (Public)
* **Expected Status:** `200 OK`
* **What to tell the Jury:**  
  *"Our API Gateway contains a `JwtValidationFilter`. Public browsing endpoints like `GET /api/packages` are permitted without a JWT token so prospective travelers can browse multi-destination packages."*
  *(Point out Package #1: note the current `availability` count).*

---

### 🟢 Request 3: Create Booking (Starts Orchestration)
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/bookings`
* **Headers:**  
  * `Content-Type: application/json`
  * `Authorization: Bearer {{jwtToken}}`
* **Body:**
  ```json
  {
    "packageId": 1,
    "tripType": "PREDEFINED",
    "checkIn": "2026-12-15",
    "checkOut": "2026-12-21",
    "adults": 2,
    "children": 0,
    "hotelName": "The Leela Palace Delhi",
    "hotelPrice": 8500.0,
    "flightNumber": "6E-204",
    "flightAirline": "IndiGo",
    "flightPrice": 3200.0
  }
  ```
* **Expected Status:** `201 Created`
* **What to tell the Jury:**  
  *"Here is inter-service orchestration: Booking Service contacts Package Service via OpenFeign to verify package stock. It calculates the total amount (Package 25000 + Hotel 8500 + Flight 3200 = 36700), saves the reservation as `PENDING`, and asynchronously calls PaymentClient to generate a `PENDING` payment."*

---

### 🟢 Request 4: Verify Pending Payment Created
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/payments/my`
* **Headers:** `Authorization: Bearer {{jwtToken}}`
* **Expected Status:** `200 OK`
* **Response:** Shows a payment for `₹36,700` with status `"PENDING"`.
* **What to tell the Jury:**  
  *"Payment Service successfully registered the transaction created by Booking Service through OpenFeign."*

---

### 🟢 Request 5: Complete Payment & Decrement Stock (Core Orchestration)
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/bookings/1/payment-success`
* **Headers:** `Authorization: Bearer {{jwtToken}}`
* **Expected Status:** `200 OK`
* **What to tell the Jury:**  
  *"This is the transaction settlement: Booking Service instructs Payment Service to mark the transaction `SUCCESS`, then calls `PackageService.decreaseAvailability()` to atomically deduct 1 seat to prevent overbooking, and finally transitions the booking status to `CONFIRMED`."*

---

### 🟢 Request 6: Verify Booking is CONFIRMED
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/bookings/my`
* **Headers:** `Authorization: Bearer {{jwtToken}}`
* **Expected Status:** `200 OK`
* **Response:** Shows `status: "CONFIRMED"`.
* **What to tell the Jury:**  
  *"The reservation status is now officially `CONFIRMED`."*

---

### 🟢 Request 7: Verify Package Capacity Reduced
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/packages/1`
* **Headers:** None
* **Expected Status:** `200 OK`
* **Response:** Shows `availability` has decremented by 1 in real-time.
* **What to tell the Jury:**  
  *"As you can see, Package #1's real-time availability decreased by exactly 1, proving our distributed capacity tracking and overbooking prevention."*

---

## Part 3: Live Verification in pgAdmin 4

If the jury asks to see the database in **pgAdmin 4**:

1. Open **pgAdmin 4** $\rightarrow$ Connect to **PostgreSQL 18** (password: `root`).
2. Run these 3 simple queries in Query Tool:

```sql
-- Query 1: Show the Confirmed Reservation in 'travello_booking'
SELECT booking_id, user_id, package_id, trip_type, status, total_amount FROM bookings;

-- Query 2: Show the Successful Transaction in 'travello_payment'
SELECT payment_id, booking_id, user_id, amount, status FROM payments;

-- Query 3: Show Decremented Package Stock in 'mydb'
SELECT package_id, package_name, price, availability FROM packages WHERE package_id = 1;
```

---

## Part 4: Rubrics Coverage Summary

| Review Rubric | How You Covered It |
| :--- | :--- |
| **1. Service Discovery & Eureka** | Eureka Dashboard at `http://localhost:8761` showing 8 client microservices registered as `UP`. |
| **2. REST API & HTTP Methods** | Clean usage of `POST` (create), `GET` (fetch), `PUT` (status update/decrease), with `200`, `201`, `401` status codes. |
| **3. JWT Authentication** | HMAC-SHA512 token issued by Auth Service; Gateway `JwtValidationFilter` blocks unauthenticated calls and permits public routes. |
| **4. Database CRUD & JPA** | Separate PostgreSQL databases (`travello_booking`, `travello_payment`, `mydb`) with Spring Data JPA and transactions. |
| **5. Inter-Service Feign Orchestration** | `BookingService` $\rightarrow$ `PaymentClient` & `PackageClient` completing full payment settlement and capacity reduction. |
