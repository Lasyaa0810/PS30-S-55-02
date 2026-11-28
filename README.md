# VoyageCraft: Multi-Destination Travel Package & Reservation Orchestration Platform

**Project Code:** PS030  
**Course:** 24SDCS03A – SOA Programming and Microservices  
**Team Name:** PS30-S-55-02  
**Company Use Case:** VoyageCraft Travel Group  

---

## 1. Executive Summary & Business Use Case

VoyageCraft Travel Group requires an enterprise-grade, distributed tour reservation platform to manage multi-vendor travel itineraries, handle real-time vacation package inventory, prevent overbooking during high-traffic seasonal campaigns, execute secure reservations, and process instant financial transactions.

To satisfy these business and architectural mandates, the platform is structured as an event-driven, decoupled microservices ecosystem utilizing Spring Boot, Spring Cloud, Netflix Eureka for Service Discovery, Spring Cloud Gateway with reactive routing, Spring Cloud OpenFeign for declarative inter-service communication, and PostgreSQL for isolated service-level persistence.

---

## 2. Microservices Architecture & Ecosystem

```text
                               +-----------------------------+
                               |   Traveler / Frontend Client|
                               +--------------+--------------+
                                              |
                                              | HTTP Requests
                                              v
                        +---------------------------------------+
                        |  API Gateway (Port: 8080)             |
                        |  - Global Routing & CORS              |
                        |  - JWT Authentication Filter          |
                        +-------------------+-------------------+
                                            |
         +----------------------------------+----------------------------------+
         |                                  |                                  |
         v                                  v                                  v
+------------------+              +-------------------+              +-------------------+
|  Auth Service    |              |  Booking Service  |              |  Package Service  |
|  (Port: 8081)    |              |  (Port: 8083)     |              |  (Port: 8082)     |
|  - Register/Login|              |  - Reservations   | Feign Client |  - Travel Packages|
|  - JWT Generator |              |  - Itinerary Calc |<------------>|  - Capacity/Stock |
+--------+---------+              +---------+---------+              +---------+---------+
         |                                  |                                  |
         |                                  | Feign Client                     |
         |                                  v                                  |
         |                        +-------------------+                        |
         |                        |  Payment Service  |                        |
         |                        |  (Port: 8084)     |                        |
         |                        |  - Transactions   |                        |
         |                        +---------+---------+                        |
         |                                  |                                  |
         +-------------------+--------------+----------------------------------+
                             |
                             v
               +---------------------------+
               | Eureka Service Discovery  |
               | (Port: 8761)              |
               | Load Balancing (lb://)    |
               +---------------------------+
```

### Supporting Multi-Vendor Services
* **Hotel Service (`hotel-service`, Port: 8085):** Manages hotel accommodations, multi-city lodging rates, and room availability.
* **Flight Service (`flight-service`, Port: 8086):** Manages flight inventory, airlines, schedules, and seat pricing.
* **UserData Service (`userdata-service`, Port: 8087):** Manages traveler favorites, personalized trip wishlists, and travel notes.

---

## 3. Key Architectural Implementations

### 1. Inter-Service Communication & Orchestration (Booking -> Payment -> Package Update)
When a traveler books a predefined or custom multi-destination package:
1. **Capacity Validation:** `BookingService` contacts `PackageService` via `PackageClient` (OpenFeign) to verify that `availability > 0`.
2. **Reservation Staging:** The reservation record is saved with status `PENDING`.
3. **Payment Initiation:** `BookingService` triggers `PaymentClient.createPayment()` in `PaymentService` for the calculated trip total (Package Base + Multi-Destination Hotels + Flights).
4. **Transaction Settlement & Atomicity:** Upon traveler payment verification (`processPaymentSuccess`):
   - `PaymentService` marks payment as `SUCCESS`.
   - `PackageService.decreaseAvailability()` is invoked atomically to deduct package capacity and prevent overbooking.
   - `BookingService` transitions reservation status to `CONFIRMED`.

### 2. JWT Security & Identity Propagation
* **Secret Key:** HMAC-SHA 256-bit encryption.
* **Token Issuance:** `AuthService` handles authentication and signs JWT tokens with traveler ID, username, and role.
* **Gateway Filter (`JwtValidationFilter`):** Intercepts inbound traffic. Public browsing (`GET /api/packages/**`, `GET /api/hotels/**`, `GET /api/flights/**`, `/api/auth/**`) passes through without token verification. Protected endpoints (`/api/bookings/**`, `/api/payments/**`, write operations) enforce strict Bearer token authentication with instant `401 Unauthorized` rejection for invalid/expired tokens.
* **Context Propagation:** Microservices extract user claims directly from the `Authorization: Bearer <token>` header to guarantee data isolation.

### 3. Service Discovery & Client-Side Load Balancing
* **Eureka Registry:** All services register with `http://localhost:8761/eureka/`.
* **Client-Side Load Balancing:** Spring Cloud Gateway and Feign clients resolve target instances dynamically using logical service names (`lb://PACKAGE-SERVICE`, `lb://BOOKING-SERVICE`, `lb://PAYMENT-SERVICE`), distributing traffic seamlessly across instances.

---

## 4. Technology Stack & Versions

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Java (JDK) | OpenJDK 17 / 24 |
| **Framework** | Spring Boot | 4.1.1 / 3.x Starter Parent |
| **Cloud Framework** | Spring Cloud | 2025.1.3 |
| **Service Discovery** | Netflix Eureka Server & Client | 2.0.6 |
| **Declarative REST Client** | Spring Cloud OpenFeign | Integrated |
| **API Gateway** | Spring Cloud Gateway (Reactive / WebFlux) | Integrated |
| **Database & ORM** | PostgreSQL 16+ / Hibernate JPA | PostgreSQL JDBC Driver |
| **Security & Auth** | JSON Web Tokens (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`), Spring Security BCrypt | 0.12.6 |
| **Build Tool** | Apache Maven | 3.9+ / Wrapper (`mvnw`) |
| **Testing** | JUnit 5 (Jupiter), Mockito | Integrated |

---

## 5. Microservice Specifications & Port Matrix

| Service | Port | Database Name | Primary Responsibility |
| :--- | :--- | :--- | :--- |
| **Eureka Server** | `8761` | *N/A* | Centralized discovery registry & heartbeat monitor |
| **API Gateway** | `8080` | *N/A* | Reactive reverse proxy, load balancer, JWT security gateway |
| **Auth Service** | `8081` | `travello_auth` | User accounts, credentials, BCrypt hashing, JWT issuance |
| **Package Service** | `8082` | `mydb` | Multi-destination tour catalog, itinerary days, real-time quota |
| **Booking Service** | `8083` | `travello_booking` | Reservation workflows, dynamic pricing, Feign orchestration |
| **Payment Service** | `8084` | `travello_payment` | Payment transactions, status tracking, settlement callbacks |
| **Hotel Service** | `8085` | `travello_hotel` | Accommodation inventory, destination lookups, hotel tariffs |
| **Flight Service** | `8086` | `travello_flight` | Airline inventory, flight schedules, airfares |
| **UserData Service** | `8087` | `travello_userdata` | Traveler favorites, custom notes, user interaction data |

---

## 6. API Reference (Core Endpoints)

### Auth Service (`/api/auth`)
* `POST /api/auth/register` - Create traveler account.
* `POST /api/auth/login` - Authenticate traveler & obtain JWT token.

### Package Service (`/api/packages`)
* `GET /api/packages` - Browse all packages (Public).
* `GET /api/packages/{id}` - Get package & itinerary details (Public).
* `POST /api/packages` - Create vacation package (Protected).
* `PUT /api/packages/{id}` - Update package details (Protected).
* `PUT /api/packages/{id}/decrease` - Atomically decrement package availability (Internal/Feign).
* `DELETE /api/packages/{id}` - Remove package (Protected).

### Booking Service (`/api/bookings`)
* `GET /api/bookings` - List all reservations (Protected).
* `GET /api/bookings/{id}` - Get reservation by ID (Protected).
* `GET /api/bookings/my` - Get current user reservations (Protected).
* `POST /api/bookings` - Create reservation & initiate payment (Protected).
* `PUT /api/bookings/{id}/payment-success` - Complete booking after payment (Protected).
* `DELETE /api/bookings/{id}` - Cancel reservation (Protected).

### Payment Service (`/api/payments`)
* `GET /api/payments` - List all transactions (Admin/Protected).
* `GET /api/payments/{id}` - Get transaction details (Protected).
* `GET /api/payments/my` - Get authenticated traveler transactions (Protected).
* `POST /api/payments` - Create transaction record (Internal/Feign).
* `PUT /api/payments/{id}/success` - Mark transaction SUCCESS by payment ID.
* `PUT /api/payments/booking/{bookingId}/success` - Mark transaction SUCCESS by booking ID.

---

## 7. Local Setup & Execution Guide

### 1. Database Initialization (PostgreSQL)
Ensure PostgreSQL is active on port `5432` with username `postgres` and password `root` (or update respective `application.properties`):
```sql
CREATE DATABASE travello_auth;
CREATE DATABASE mydb;
CREATE DATABASE travello_booking;
CREATE DATABASE travello_payment;
CREATE DATABASE travello_hotel;
CREATE DATABASE travello_flight;
CREATE DATABASE travello_userdata;
```

### 2. Service Startup Order
To ensure proper discovery registration and dependency resolution, launch the microservices in this sequence:
1. **Eureka Server** (`eureka-server`):
   ```bash
   cd eureka-server && ./mvnw spring-boot:run
   ```
   *Dashboard available at: `http://localhost:8761`*
2. **Core Domain Services** (Run in parallel in separate terminal tabs):
   ```bash
   cd package-service && ./mvnw spring-boot:run
   cd payment-service && ./mvnw spring-boot:run
   cd booking-service && ./mvnw spring-boot:run
   cd auth-service && ./mvnw spring-boot:run
   cd hotel-service && ./mvnw spring-boot:run
   cd flight-service && ./mvnw spring-boot:run
   cd userdata-service && ./mvnw spring-boot:run
   ```
3. **API Gateway** (`api-gateway`):
   ```bash
   cd api-gateway && ./mvnw spring-boot:run
   ```
   *Gateway listening on port `8080`*

---

## 8. Verification & Test Suite Summary

Every microservice includes automated unit tests with Mockito and integration tests with `@SpringBootTest`.

```bash
# Run unit and integration tests across microservices
mvn test
```

### Test Coverage Breakdown:
* **Booking Service (`com.travello.BookingServiceTest` & `BookingServiceApplicationTests`):** 16 Tests Passed (15 Mockito unit tests covering predefined/custom trips, missing package exceptions, hotel/flight multi-destination cost calculations, payment success workflows, and 1 SpringBootTest integration test).
* **Payment Service (`com.travello.service.PaymentServiceTest` & `PaymentServiceApplicationTests`):** 15 Tests Passed (14 Mockito unit tests covering CRUD, payment status updates by ID and booking ID, and 1 SpringBootTest integration test).
* **Package Service (`com.travello.package_service.TravelPackageServiceTest` & `PackageServiceApplicationTests`):** 13 Tests Passed (12 Mockito unit tests covering package lifecycle, inventory deduction, zero/null capacity exceptions, and 1 SpringBootTest integration test).
* **Auth Service (`com.travello.service.AuthServiceTest` & `AuthServiceApplicationTests`):** 11 Tests Passed (10 Mockito unit tests covering user registration, duplicate email handling, login validation, token issuance, and 1 SpringBootTest integration test).
* **Flight Service (`com.travello.FlightServiceTest` & `FlightServiceApplicationTests`):** 10 Tests Passed.
* **Hotel Service (`com.travello.HotelServiceTest`):** 9 Tests Passed.
* **API Gateway (`com.travello.ApiGatewayApplicationTests`):** 1 Test Passed.
* **Eureka Server (`com.travello.EurekaServerApplicationTests`):** 1 Test Passed.

**Total Project Automated Test Cases: 76+ Passing (100% Pass Rate).**

---

## 9. Review Defense Points for Hackathon Evaluation

When presenting to the jury during evaluation reviews:
1. **Real-time Capacity & Overbooking Prevention:** Explain how `PackageService.decreaseAvailability()` is invoked during `processPaymentSuccess` with transactional guarantees, preventing race conditions.
2. **Decoupled Architecture:** Emphasize that `BookingService` does not directly manipulate the `payment` or `package` tables; it interacts strictly via declarative Feign interfaces over Eureka service discovery.
3. **Edge Security at Gateway:** Point out how `JwtValidationFilter` operates on Netty WebFlux, validating HMAC-SHA tokens before requests reach microservices, thus protecting internal microservice resources from denial-of-service and unauthorized operations.
4. **Resilience & Scalability:** Explain how Eureka with dynamic round-robin load balancing allows horizontal scaling of `package-service` or `booking-service` during peak vacation booking seasons.
