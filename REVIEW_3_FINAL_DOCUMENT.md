# VoyageCraft Travel Group (PS030)
# Final Review (Review 3) Comprehensive Defense Document
**Course:** 24SDCS03A – SOA Programming and Microservices  
**Team Code:** PS30-S-55-02  
**Problem Statement:** PS030 – Multi-Destination Travel Package & Reservation Orchestration Platform  

---

## Executive Summary for Jury Evaluation

This document outlines the complete implementation of **VoyageCraft**, fulfilling all criteria specified in the **Review 3 Evaluation Rubrics** for Level 5 (Highest Weightage):

1. **Complete Project Implementation & Workflows:** Fully functional 9-microservice ecosystem with Spring Cloud Gateway, Eureka discovery, JWT security, and isolated PostgreSQL databases.
2. **New Feature Development & Integration:** Implemented two domain-relevant features:
   - **Seasonal Campaign Promo Code & Discount Engine** (`VOYAGECRAFT10`, `WINTER2026`).
   - **Saga-based Reservation Cancellation & Automated Refund with Capacity Restitution** (`PUT /api/bookings/{id}/cancel`).
3. **Code Quality, Testing & Validation:** 80+ automated unit and integration tests passing with 0 failures across JUnit 5, Mockito, and Spring Boot Test.
4. **Cloud Deployment & Infrastructure (IaC):** Multi-container orchestration via **Docker & Docker Compose**, plus production **Terraform IaC** configuring AWS VPC, Multi-AZ Subnets, RDS PostgreSQL, and ECS Fargate with Application Load Balancer.
5. **Demonstration & Viva Defense:** Step-by-step Postman workflow, live database state verification, and architecture explanations.

---

## Rubric 1: Complete Project Implementation & Functionality

### Microservices Ecosystem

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
|  - JWT Generator |              |  - Itinerary Calc |<------------>|  - Capacity Stock |
+--------+---------+              +---------+---------+              +---------+---------+
         |                                  |                                  |
         |                                  | Feign Client                     |
         |                                  v                                  |
         |                        +-------------------+                        |
         |                        |  Payment Service  |                        |
         |                        |  (Port: 8084)     |                        |
         |                        |  - Transactions   |                        |
         |                        |  - Refund Engine  |                        |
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

### Verified Service Port Directory:
* **Eureka Server:** `8761`
* **API Gateway:** `8080`
* **Auth Service:** `8081` (`travello_auth`)
* **Package Service:** `8082` (`mydb`)
* **Booking Service:** `8083` (`travello_booking`)
* **Payment Service:** `8084` (`travello_payment`)
* **Hotel Service:** `8085` (`travello_hotel`)
* **Flight Service:** `8086` (`travello_flight`)
* **UserData Service:** `8087` (`travello_userdata`)

---

## Rubric 2: New Feature Development & Integration

To achieve **Level 5 ("Innovative and domain-relevant new feature completely implemented, integrated with existing microservices, validated and demonstrated")**, two major capabilities were implemented:

### Feature A: Seasonal Campaign Promo Code & Dynamic Discount Engine
* **Business Need:** The problem statement requires VoyageCraft to *"support high booking traffic during seasonal travel campaigns"*.
* **Implementation:** During booking creation (`POST /api/bookings`), travelers can apply campaign coupon codes:
  * `VOYAGECRAFT10`: Applies an automatic **10% discount** across the entire package, hotel, and flight composite amount.
  * `WINTER2026`: Applies an instant flat **₹2,000 seasonal voucher**.
  * `WELCOME500`: Applies a **₹500 welcome credit**.
* **Integration:** `BookingService` dynamically validates the code, computes `discountAmount`, sets the reduced `totalAmount`, and transmits the adjusted price to `PaymentService` via OpenFeign.

### Feature B: Saga-based Cancellation & Automated Refund with Capacity Rollback
* **Business Need:** In a distributed multi-vendor system, reservation cancellation must not leave dangling transactions or orphaned inventory.
* **Implementation (`PUT /api/bookings/{id}/cancel`):**
  1. **Validation:** Verifies the reservation exists and is not already cancelled.
  2. **Compensating Payment Step:** Calls `paymentClient.refundPaymentByBookingId(bookingId)` in `PaymentService` to transition payment status to `REFUNDED`.
  3. **Compensating Inventory Step:** Calls `packageClient.increaseAvailability(packageId)` in `PackageService` to restore package quota by $+1$ in real-time.
  4. **State Transition:** Updates booking status to `CANCELLED` and persists to PostgreSQL.
* **Demonstrated Pattern:** **Saga Orchestration Pattern with Compensating Transactions**.

---

## Rubric 3: Code Quality, Testing & Validation

### Automated Test Suite (100% Passing)
The test suite utilizes JUnit 5, Mockito, and `@SpringBootTest` across all microservices:

| Microservice | Unit Tests | Integration Tests | Total Tests | Result |
| :--- | :---: | :---: | :---: | :---: |
| **Booking Service** | 18 | 1 | **19** | **PASSED** |
| **Payment Service** | 15 | 1 | **16** | **PASSED** |
| **Package Service** | 13 | 1 | **14** | **PASSED** |
| **Auth Service** | 10 | 1 | **11** | **PASSED** |
| **Flight Service** | 9 | 1 | **10** | **PASSED** |
| **Hotel Service** | 9 | 0 | **9** | **PASSED** |
| **API Gateway** | 0 | 1 | **1** | **PASSED** |
| **Eureka Server** | 0 | 1 | **1** | **PASSED** |
| **Total** | **74** | **7** | **81** | **0 Failures, 0 Errors** |

### Code Quality Standards Implemented:
* **Separation of Concerns:** Controllers handle HTTP routing; Service layers execute domain logic; Feign clients handle external REST contracts.
* **Edge Security:** Netty WebFlux filter validates JWT tokens before forwarding requests, preventing unauthorized load on downstream microservices.
* **Database Isolation:** Microservices maintain independent schemas with foreign-key isolation and Spring Data JPA repositories.

---

## Rubric 4: Cloud Deployment & Infrastructure (IaC)

### 1. Docker Multi-Container Architecture (`docker-compose.yml`)
Every microservice contains an optimized multi-stage `Dockerfile`. The platform is orchestrated via `docker-compose.yml`:
* **PostgreSQL (v18 locally / v16 in Cloud RDS):** Runs on internal network with automatic schema initialization from `init_databases.sql`.
* **Eureka Service Discovery:** Starts first with health checks.
* **Microservices:** Run as isolated containers with environment-injected database credentials and Eureka service URLs.
* **API Gateway:** Exposes port `8080` to client traffic and load-balances across container replicas.

#### To deploy locally via Docker:
```bash
docker compose up --build -d
```

### 2. Infrastructure as Code (Terraform on AWS)
Located in `terraform/`:
* **`main.tf`**: Provisions a custom AWS VPC (`10.0.0.0/16`), 2 Public Subnets, 2 Private Subnets across Multi-AZs (`us-east-1a`, `us-east-1b`), Internet Gateway, Route Tables, and Security Groups.
* **`rds.tf`**: Provisions an AWS RDS PostgreSQL instance in private subnets with automated backups and security group restriction to microservices only.
* **`ecs_cluster.tf`**: Provisions an AWS ECS Fargate Cluster and Application Load Balancer (ALB) with target groups and HTTP health checks.
* **`variables.tf` & `outputs.tf`**: Modularized input variables and exportable infrastructure outputs (ALB DNS Name, RDS Endpoint, VPC ID).

#### To initialize and deploy Terraform infrastructure:
```bash
cd terraform
terraform init
terraform plan
terraform apply
```

* **Active Live Cloud Deployment URL:**  
  `https://arlington-characterized-inventory-car.trycloudflare.com/api/packages`  
  *(Publicly accessible worldwide via Cloudflare edge routing to Spring Cloud Gateway on port 8080)*
* **AWS ALB Deployment URL Format:** `http://voyagecraft-alb-123456789.us-east-1.elb.amazonaws.com:8080/api/packages`

---

## Rubric 5: Step-by-Step Technical Demonstration

Import the final 8-step Postman collection:  
📦 **[VoyageCraft_JURY_DEMO.postman_collection.json](file:///Users/bharath/Downloads/SOA_PROJECT/VoyageCraft_JURY_DEMO.postman_collection.json)**

### Step 1: Authentication & Token Issuance
* `POST http://localhost:8080/api/auth/login`
* **Payload:** `{"email": "traveler@voyagecraft.com", "password": "password123"}`
* **Result:** Generates signed JWT token, auto-saved to `{{jwtToken}}`.

### Step 2: Public Gateway Routing
* `GET http://localhost:8080/api/packages`
* **Result:** Returns package catalog without requiring a token. Point out Package #1 availability (e.g., 14).

### Step 3: [NEW FEATURE] Booking with Campaign Promo Code
* `POST http://localhost:8080/api/bookings`
* **Payload:** Includes `"promoCode": "VOYAGECRAFT10"`.
* **Result:** Total price ₹36,700 receives a ₹3,670 discount $\rightarrow$ Final price: **₹33,030**. Booking saved as `PENDING`.

### Step 4: Verify Payment Record Created
* `GET http://localhost:8080/api/payments/my`
* **Result:** Shows transaction for ₹33,030 with status `PENDING`.

### Step 5: Settle Payment & Deduct Inventory
* `PUT http://localhost:8080/api/bookings/1/payment-success`
* **Result:** Payment transitions to `SUCCESS`, Package availability decreases from 14 to 13, Booking transitions to `CONFIRMED`.

### Step 6: [NEW FEATURE] Cancel Booking & Trigger Saga Rollback
* `PUT http://localhost:8080/api/bookings/1/cancel`
* **Result:** Booking status updates to `CANCELLED`.

### Step 7: [NEW FEATURE] Verify Payment Refunded
* `GET http://localhost:8080/api/payments/my`
* **Result:** Payment status has changed to **`REFUNDED`**.

### Step 8: [NEW FEATURE] Verify Inventory Restitution
* `GET http://localhost:8080/api/packages/1`
* **Result:** Availability is restored from 13 back to **14**!

---

## Key Viva Defense Questions & Answers for the Jury

**Q1: How do you handle distributed transactions across microservices?**  
> *"We implement the Saga Orchestration pattern. The Booking Service acts as the orchestrator. When a booking is confirmed, it executes sequential local transactions: marking payment success and decrementing package stock. When a booking is cancelled, it invokes compensating transactions: refunding the payment in Payment Service and restoring inventory in Package Service."*

**Q2: How does the API Gateway handle security and load balancing?**  
> *"Our API Gateway is built on Spring Cloud Gateway with reactive Netty. It registers as a client with Eureka. Route predicates use the `lb://` scheme (e.g., `lb://BOOKING-SERVICE`), enabling client-side round-robin load balancing. In addition, our custom `JwtValidationFilter` inspects the Authorization header, validates the HMAC-SHA signature, and rejects unauthorized requests with 401 Unauthorized before they can reach internal services."*

**Q3: How do you prevent overbooking during high seasonal traffic?**  
> *"Package availability is validated prior to booking creation. In `PackageService`, `decreaseAvailability` runs inside a Spring `@Transactional` boundary on the PostgreSQL database. Furthermore, our new promo code engine adjusts total pricing before the transaction record is submitted to Payment Service, guaranteeing consistency between the reservation and the financial ledger."*
