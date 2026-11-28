# VoyageCraft Travel Group (PS030)
## Complete Postman API Documentation & Execution Reference

---

### Global Configuration
* **API Gateway Base URL:** `http://localhost:8080` (All client traffic routes through here)
* **Eureka Server Dashboard:** `http://localhost:8761`
* **Default Authorization Header:**
  ```http
  Authorization: Bearer {{jwtToken}}
  ```
* **Default Content-Type Header:**
  ```http
  Content-Type: application/json
  ```

---

## 1. Authentication Service (`/api/auth`)

### 1.1 Register New User
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/auth/register`
* **Access:** Public (No token required)
* **Request Headers:**
  ```http
  Content-Type: application/json
  ```
* **Request Body:**
  ```json
  {
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com",
    "password": "password123",
    "role": "USER"
  }
  ```
* **Success Response (`200 OK`):**
  ```json
  {
    "userId": 3,
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com",
    "password": "password123",
    "role": "USER"
  }
  ```
* **Error Response (`400 Bad Request`):**
  ```text
  Email already registered
  ```

---

### 1.2 Login User & Generate JWT
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/auth/login`
* **Access:** Public
* **Request Body (Traveler):**
  ```json
  {
    "email": "traveler@voyagecraft.com",
    "password": "password123"
  }
  ```
* **Request Body (Admin):**
  ```json
  {
    "email": "admin@voyagecraft.com",
    "password": "admin123"
  }
  ```
* **Success Response (`200 OK`):**
  ```json
  {
    "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0cmF2ZWxlckB2b3lhZ2VjcmFmdC5jb20iLCJ1c2VySWQiOjEsIm5hbWUiOiJMYXN5YSBUcmF2ZWxlciIsInJvbGUiOiJVU0VSIiwiaWF0IjoxNzk1ODk2NzM2LCJleHAiOjE3OTU5ODMxMzZ9...",
    "userId": 1,
    "name": "Lasya Traveler",
    "email": "traveler@voyagecraft.com",
    "role": "USER"
  }
  ```
* **Postman Test Script (Auto-save token):**
  ```javascript
  var data = pm.response.json();
  if (data.token) {
      pm.collectionVariables.set("jwtToken", data.token);
      pm.collectionVariables.set("userId", data.userId);
  }
  ```

---

### 1.3 Get All Users
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/auth/users`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "userId": 1,
      "name": "Lasya Traveler",
      "email": "traveler@voyagecraft.com",
      "role": "USER"
    },
    {
      "userId": 2,
      "name": "Admin VoyageCraft",
      "email": "admin@voyagecraft.com",
      "role": "ADMIN"
    }
  ]
  ```

---

### 1.4 Delete User by ID
* **Method:** `DELETE`
* **URL:** `http://localhost:8080/api/auth/users/3`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```text
  User deleted successfully
  ```

---

## 2. Travel Package Service (`/api/packages`)

### 2.1 Get All Travel Packages (Public Browsing)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/packages`
* **Access:** Public (Allowed through Gateway without JWT)
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "packageId": 1,
      "packageName": "Golden Triangle Explorer",
      "destination": "Delhi-Agra-Jaipur",
      "description": "Experience the rich heritage of Delhi, Taj Mahal in Agra, and royal palaces in Jaipur.",
      "price": 25000.0,
      "availability": 14,
      "totalDays": 6,
      "image": "https://images.unsplash.com/photo-1548013146-72479768bada",
      "destinations": [
        {
          "destinationId": 1,
          "destinationName": "Delhi",
          "sequenceNumber": 1,
          "arrivalDay": 1,
          "departureDay": 2
        },
        {
          "destinationId": 2,
          "destinationName": "Agra",
          "sequenceNumber": 2,
          "arrivalDay": 3,
          "departureDay": 4
        },
        {
          "destinationId": 3,
          "destinationName": "Jaipur",
          "sequenceNumber": 3,
          "arrivalDay": 5,
          "departureDay": 6
        }
      ]
    }
  ]
  ```

---

### 2.2 Get Package by ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/packages/1`
* **Access:** Public
* **Success Response (`200 OK`):** Single `TravelPackage` JSON.
* **Error Response (`404 Not Found`):** When ID does not exist.

---

### 2.3 Create Multi-Destination Package
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/packages`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "packageName": "Himalayan Foothills Circuit",
    "destination": "Chandigarh-Shimla-Manali",
    "description": "Scenic valleys and pine forests across Himachal Pradesh.",
    "price": 32000.0,
    "availability": 10,
    "totalDays": 7,
    "image": "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23",
    "destinations": [
      {
        "destinationName": "Chandigarh",
        "sequenceNumber": 1,
        "arrivalDay": 1,
        "departureDay": 2
      },
      {
        "destinationName": "Shimla",
        "sequenceNumber": 2,
        "arrivalDay": 2,
        "departureDay": 4
      },
      {
        "destinationName": "Manali",
        "sequenceNumber": 3,
        "arrivalDay": 4,
        "departureDay": 7
      }
    ]
  }
  ```
* **Success Response (`200 OK`):** Created package with generated `packageId`.

---

### 2.4 Update Package
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/packages/1`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "packageName": "Golden Triangle Explorer - Luxury Edition",
    "destination": "Delhi-Agra-Jaipur",
    "description": "Upgraded 5-star heritage tour with royal palace dining.",
    "price": 28000.0,
    "availability": 25,
    "totalDays": 6,
    "image": "https://images.unsplash.com/photo-1548013146-72479768bada"
  }
  ```
* **Success Response (`200 OK`):** Updated package JSON.

---

### 2.5 Decrease Package Availability (Atomic Quota Decrement)
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/packages/1/decrease`
* **Access:** Protected / Feign Inter-service
* **Success Response (`200 OK`):** Returns package with decremented `availability` count ($n - 1$).
* **Error Response (`404 Not Found` / `400 Bad Request`):** When package is out of stock (`availability <= 0`).

---

### 2.6 Delete Package
* **Method:** `DELETE`
* **URL:** `http://localhost:8080/api/packages/4`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`204 No Content`):** Empty body.

---

## 3. Booking Service (`/api/bookings`) — Orchestration Engine

### 3.1 Create Predefined Package Reservation
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/bookings`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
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
* **Success Response (`201 Created`):**
  ```json
  {
    "bookingId": 1,
    "userId": 1,
    "packageId": 1,
    "tripType": "PREDEFINED",
    "status": "PENDING",
    "checkIn": "2026-12-15",
    "checkOut": "2026-12-21",
    "adults": 2,
    "children": 0,
    "hotelName": "The Leela Palace Delhi",
    "hotelPrice": 8500.0,
    "flightNumber": "6E-204",
    "flightAirline": "IndiGo",
    "flightPrice": 3200.0,
    "totalAmount": 36700.0,
    "destinations": [
      {
        "destinationId": 1,
        "destinationName": "Delhi",
        "sequenceNumber": 1,
        "arrivalDate": "2026-12-15",
        "departureDate": "2026-12-16"
      },
      {
        "destinationId": 2,
        "destinationName": "Agra",
        "sequenceNumber": 2,
        "arrivalDate": "2026-12-17",
        "departureDate": "2026-12-18"
      },
      {
        "destinationId": 3,
        "destinationName": "Jaipur",
        "sequenceNumber": 3,
        "arrivalDate": "2026-12-19",
        "departureDate": "2026-12-20"
      }
    ]
  }
  ```
* **Orchestration Actions Executed:**
  1. Feign call to `Package Service` to check availability ($> 0$).
  2. Aggregates pricing: `25000 + 8500 + 3200 = 36700`.
  3. Feign call to `Payment Service` to create corresponding `PENDING` payment.

---

### 3.2 Create Custom Multi-Destination Reservation
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/bookings`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "tripType": "CUSTOM",
    "checkIn": "2026-12-20",
    "checkOut": "2026-12-27",
    "adults": 2,
    "children": 1,
    "destinations": [
      {
        "destinationName": "Goa Beach Resort",
        "sequenceNumber": 1,
        "arrivalDate": "2026-12-20",
        "departureDate": "2026-12-23",
        "hotelName": "Taj Holiday Village Resort",
        "hotelPrice": 6500.0,
        "flightNumber": "6E-204",
        "flightAirline": "IndiGo",
        "flightPrice": 3200.0
      },
      {
        "destinationName": "Kochi Backwaters",
        "sequenceNumber": 2,
        "arrivalDate": "2026-12-23",
        "departureDate": "2026-12-27",
        "hotelName": "Grand Hyatt Kochi",
        "hotelPrice": 7500.0,
        "flightNumber": "UK-812",
        "flightAirline": "Vistara",
        "flightPrice": 4200.0
      }
    ]
  }
  ```
* **Success Response (`201 Created`):** Returns saved custom booking with aggregated destination hotel & flight totals.

---

### 3.3 Confirm Booking via Payment Settlement
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/bookings/1/payment-success`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```json
  {
    "bookingId": 1,
    "userId": 1,
    "packageId": 1,
    "tripType": "PREDEFINED",
    "status": "CONFIRMED",
    "totalAmount": 36700.0
  }
  ```
* **Orchestration Actions Executed:**
  1. Feign call to `Payment Service` marking payment `SUCCESS`.
  2. Feign call to `Package Service` decreasing capacity from `15` to `14`.
  3. Updates reservation status to `CONFIRMED`.

---

### 3.4 Get Logged-In User Bookings
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/bookings/my`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** Array of bookings belonging to the token's authenticated user ID.

---

### 3.5 Get All Bookings (Admin)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/bookings`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** Array of all booking records.

---

### 3.6 Get Booking by ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/bookings/1`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** Single `Booking` JSON object.

---

### 3.7 Cancel / Delete Booking
* **Method:** `DELETE`
* **URL:** `http://localhost:8080/api/bookings/1`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`204 No Content`):** Empty body.

---

## 4. Payment Service (`/api/payments`)

### 4.1 Get Logged-In User Payments
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/payments/my`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "paymentId": 1,
      "bookingId": 1,
      "userId": 1,
      "amount": 36700.0,
      "status": "SUCCESS"
    }
  ]
  ```

---

### 4.2 Get All Payments (Admin)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/payments`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** Array of all payment transactions.

---

### 4.3 Get Payment by ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/payments/1`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** Single `Payment` JSON object.

---

### 4.4 Mark Payment Success by Booking ID
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/payments/booking/1/success`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```json
  {
    "paymentId": 1,
    "bookingId": 1,
    "userId": 1,
    "amount": 36700.0,
    "status": "SUCCESS"
  }
  ```

---

## 5. Hotel Service (`/api/hotels`)

### 5.1 Get All Hotels (Public)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/hotels`
* **Access:** Public
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "hotelId": 1,
      "name": "Taj Holiday Village Resort",
      "location": "Candolim, North Goa",
      "destination": "Goa",
      "rating": 4.8,
      "description": "5-star beach resort offering luxury cottages with terracotta roofs.",
      "imageUrl": "https://images.unsplash.com/photo-1566073771259-6a8506099945",
      "amenities": "Pool, Free WiFi, Spa, Beachfront Dining",
      "pricePerNight": 6500.0,
      "availableRooms": 25
    }
  ]
  ```

---

### 5.2 Get Hotel by ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/hotels/1`
* **Access:** Public
* **Success Response (`200 OK`):** Single `Hotel` JSON object.

---

### 5.3 Filter Hotels by Destination
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/hotels/destination/Goa`
* **Access:** Public
* **Success Response (`200 OK`):** List of hotels situated in Goa.

---

### 5.4 Add New Hotel
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/hotels`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "name": "Rambagh Palace",
    "location": "Bhawani Singh Road",
    "destination": "Jaipur",
    "rating": 5.0,
    "description": "Former royal palace featuring luxury suites and peacock gardens.",
    "imageUrl": "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b",
    "amenities": "Pool, Polo Bar, Jiva Spa, Fine Dining",
    "pricePerNight": 12000.0,
    "availableRooms": 15
  }
  ```
* **Success Response (`200 OK`):** Saved `Hotel` JSON.

---

## 6. Flight Service (`/api/flights`)

### 6.1 Get All Flights (Public)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/flights`
* **Access:** Public
* **Success Response (`200 OK`):** Array of all flights.

---

### 6.2 Get Flight by ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/flights/1`
* **Access:** Public
* **Success Response (`200 OK`):** Single `Flight` JSON object.

---

### 6.3 Search Flights by Source and Destination
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/flights/search?source=Bangalore%20(BLR)&destination=Goa%20(GOI)`
* **Access:** Public
* **Query Parameters:**
  * `source`: `Bangalore (BLR)`
  * `destination`: `Goa (GOI)`
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "flightId": 1,
      "airline": "IndiGo",
      "flightNumber": "6E-204",
      "source": "Bangalore (BLR)",
      "destination": "Goa (GOI)",
      "departureTime": "08:30 AM",
      "arrivalTime": "09:45 AM",
      "price": 3200.0,
      "availableSeats": 45
    }
  ]
  ```

---

### 6.4 Add New Flight
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/flights`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "airline": "Akasa Air",
    "flightNumber": "QP-1302",
    "source": "Delhi (DEL)",
    "destination": "Jaipur (JAI)",
    "departureTime": "11:00 AM",
    "arrivalTime": "12:05 PM",
    "price": 2400.0,
    "availableSeats": 60
  }
  ```
* **Success Response (`200 OK`):** Created `Flight` JSON.

---

## 7. UserData & Favorites Service (`/api/userdata`, `/api/favorites`)

### 7.1 Get User Wishlist / Favorites
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/favorites/traveler@voyagecraft.com`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):**
  ```json
  [
    {
      "id": 1,
      "email": "traveler@voyagecraft.com",
      "favoritePlace": "Goa",
      "favoriteImage": "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2",
      "note": "Must visit Baga beach shacks and sunset cruise"
    }
  ]
  ```

---

### 7.2 Save New Favorite Place
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/favorites/save`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "email": "traveler@voyagecraft.com",
    "favoritePlace": "Jaipur Hawa Mahal",
    "favoriteImage": "https://images.unsplash.com/photo-1548013146-72479768bada",
    "note": "Plan visit during evening lighting."
  }
  ```
* **Success Response (`200 OK`):** Created `Favorite` JSON.

---

### 7.3 Get User Journey Records & Ratings
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/userdata/traveler@voyagecraft.com`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Success Response (`200 OK`):** List of user journey logs.

---

### 7.4 Save Journey Record
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/userdata/save`
* **Access:** Protected (`Authorization: Bearer {{jwtToken}}`)
* **Request Body:**
  ```json
  {
    "email": "traveler@voyagecraft.com",
    "place": "Agra Taj Mahal",
    "rating": 5,
    "note": "Spectacular sunrise view."
  }
  ```
* **Success Response (`200 OK`):** Saved `UserData` JSON.

---

## 8. Summary Route Table for Review Presentation

| # | Service Name | Method | Route | Auth Required | Description |
|---|:---|:---:|:---|:---:|:---|
| 1 | Auth | `POST` | `/api/auth/register` | No | Register traveler or admin |
| 2 | Auth | `POST` | `/api/auth/login` | No | Login and obtain JWT token |
| 3 | Auth | `GET` | `/api/auth/users` | **Yes** | View all registered accounts |
| 4 | Package | `GET` | `/api/packages` | No | Browse vacation packages |
| 5 | Package | `GET` | `/api/packages/{id}` | No | Get package itinerary details |
| 6 | Package | `POST` | `/api/packages` | **Yes** | Create multi-destination package |
| 7 | Package | `PUT` | `/api/packages/{id}` | **Yes** | Update package information |
| 8 | Package | `PUT` | `/api/packages/{id}/decrease` | **Yes** | Decrement capacity atomically |
| 9 | Package | `DELETE` | `/api/packages/{id}` | **Yes** | Delete package |
| 10 | Booking | `POST` | `/api/bookings` | **Yes** | Create reservation & trigger payment |
| 11 | Booking | `PUT` | `/api/bookings/{id}/payment-success` | **Yes** | Confirm booking & decrement quota |
| 12 | Booking | `GET` | `/api/bookings/my` | **Yes** | Retrieve user's reservations |
| 13 | Booking | `GET` | `/api/bookings` | **Yes** | View all reservations (Admin) |
| 14 | Booking | `GET` | `/api/bookings/{id}` | **Yes** | View reservation details |
| 15 | Booking | `DELETE` | `/api/bookings/{id}` | **Yes** | Cancel reservation |
| 16 | Payment | `GET` | `/api/payments/my` | **Yes** | View user's payment transactions |
| 17 | Payment | `GET` | `/api/payments` | **Yes** | View all payments (Admin) |
| 18 | Payment | `GET` | `/api/payments/{id}` | **Yes** | View payment details |
| 19 | Payment | `PUT` | `/api/payments/booking/{bookingId}/success` | **Yes** | Mark payment successful |
| 20 | Hotel | `GET` | `/api/hotels` | No | Browse available hotels |
| 21 | Hotel | `GET` | `/api/hotels/{id}` | No | Get hotel information |
| 22 | Hotel | `GET` | `/api/hotels/destination/{destination}` | No | Filter hotels by city |
| 23 | Hotel | `POST` | `/api/hotels` | **Yes** | Add new hotel property |
| 24 | Flight | `GET` | `/api/flights` | No | Browse flight options |
| 25 | Flight | `GET` | `/api/flights/search` | No | Search flights by origin & destination |
| 26 | Flight | `POST` | `/api/flights` | **Yes** | Add flight schedule |
| 27 | Favorites | `GET` | `/api/favorites/{email}` | **Yes** | View traveler saved destinations |
| 28 | Favorites | `POST` | `/api/favorites/save` | **Yes** | Save destination to wishlist |
| 29 | UserData | `GET` | `/api/userdata/{email}` | **Yes** | View travel notes and ratings |
| 30 | UserData | `POST` | `/api/userdata/save` | **Yes** | Save travel review and note |
