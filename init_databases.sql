-- ====================================================================
-- VoyageCraft (PS030) - PostgreSQL Database Initialization Script
-- For use in pgAdmin Query Tool or psql
-- ====================================================================

-- 1. DATABASE CREATION COMMANDS (Execute in 'postgres' database)
-- -------------------------------------------------------------
-- CREATE DATABASE travello_auth;
-- CREATE DATABASE mydb;
-- CREATE DATABASE travello_booking;
-- CREATE DATABASE travello_payment;
-- CREATE DATABASE travello_flight;
-- CREATE DATABASE travello_hotel;
-- CREATE DATABASE travello_userdata;

-- ====================================================================
-- 2. SCHEMA & SEED DATA FOR 'travello_auth'
-- ====================================================================
\c travello_auth;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    role VARCHAR(255)
);

INSERT INTO users (name, email, password, role)
VALUES 
('Lasya Traveler', 'traveler@voyagecraft.com', 'password123', 'USER'),
('Admin VoyageCraft', 'admin@voyagecraft.com', 'admin123', 'ADMIN')
ON CONFLICT (email) DO NOTHING;

-- ====================================================================
-- 3. SCHEMA & SEED DATA FOR 'mydb' (Package Service)
-- ====================================================================
\c mydb;

CREATE TABLE IF NOT EXISTS packages (
    package_id BIGSERIAL PRIMARY KEY,
    package_name VARCHAR(255),
    destination VARCHAR(255),
    description TEXT,
    price DOUBLE PRECISION,
    availability INTEGER,
    total_days INTEGER,
    image TEXT
);

CREATE TABLE IF NOT EXISTS package_destinations (
    destination_id BIGSERIAL PRIMARY KEY,
    destination_name VARCHAR(255),
    sequence_number INTEGER,
    arrival_day INTEGER,
    departure_day INTEGER,
    package_id BIGINT REFERENCES packages(package_id) ON DELETE CASCADE
);

INSERT INTO packages (package_id, package_name, destination, description, price, availability, total_days, image)
VALUES 
(1, 'Golden Triangle Explorer', 'Delhi-Agra-Jaipur', 'Experience the rich heritage of Delhi, Taj Mahal in Agra, and royal palaces in Jaipur.', 25000.0, 15, 6, 'https://images.unsplash.com/photo-1548013146-72479768bada'),
(2, 'Goa Coastal Serenity', 'Goa', 'Relax on the sun-kissed beaches of North and South Goa with luxury beach resort stays.', 18000.0, 20, 4, 'https://images.unsplash.com/photo-1512343879784-a960bf40e7f2'),
(3, 'Kerala Backwaters & Hills', 'Kochi-Munnar-Alleppey', 'Journey through tea plantations of Munnar and unwind in authentic Alleppey houseboats.', 22000.0, 12, 5, 'https://images.unsplash.com/photo-1602216056096-3b40cc0c9944')
ON CONFLICT (package_id) DO UPDATE SET 
    package_name = EXCLUDED.package_name,
    price = EXCLUDED.price,
    availability = EXCLUDED.availability;

SELECT setval('packages_package_id_seq', COALESCE((SELECT MAX(package_id) FROM packages), 1));

INSERT INTO package_destinations (package_id, sequence_number, destination_name, arrival_day, departure_day)
SELECT 1, 1, 'Delhi', 1, 2 WHERE NOT EXISTS (SELECT 1 FROM package_destinations WHERE package_id=1 AND sequence_number=1);
INSERT INTO package_destinations (package_id, sequence_number, destination_name, arrival_day, departure_day)
SELECT 1, 2, 'Agra', 3, 4 WHERE NOT EXISTS (SELECT 1 FROM package_destinations WHERE package_id=1 AND sequence_number=2);
INSERT INTO package_destinations (package_id, sequence_number, destination_name, arrival_day, departure_day)
SELECT 1, 3, 'Jaipur', 5, 6 WHERE NOT EXISTS (SELECT 1 FROM package_destinations WHERE package_id=1 AND sequence_number=3);

-- ====================================================================
-- 4. SCHEMA & SEED DATA FOR 'travello_hotel'
-- ====================================================================
\c travello_hotel;

CREATE TABLE IF NOT EXISTS hotels (
    hotel_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    location VARCHAR(255),
    destination VARCHAR(255),
    rating DOUBLE PRECISION,
    description VARCHAR(2000),
    image_url VARCHAR(255),
    amenities VARCHAR(2000),
    price_per_night DOUBLE PRECISION,
    available_rooms INTEGER
);

INSERT INTO hotels (name, location, destination, rating, description, image_url, amenities, price_per_night, available_rooms)
VALUES 
('Taj Holiday Village Resort', 'Candolim, North Goa', 'Goa', 4.8, '5-star beach resort offering luxury cottages with terracotta roofs.', 'https://images.unsplash.com/photo-1566073771259-6a8506099945', 'Pool, Free WiFi, Spa, Beachfront Dining', 6500.0, 25),
('ITC Mughal Heritage Hotel', 'Taj Ganj', 'Agra', 4.7, 'Luxury heritage property recreating medieval Mughal gardens and architecture.', 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b', 'Spa, Pool, Multi-Cuisine Restaurants, Fitness Center', 5500.0, 30),
('The Leela Palace', 'Chanakyapuri', 'Delhi', 4.9, 'Modern luxury hotel with royal Indian hospitality in the diplomatic enclave.', 'https://images.unsplash.com/photo-1542314831-068cd1dbfeeb', 'Infinity Rooftop Pool, Michelin Star Dining, Luxury Spa', 8500.0, 20);

-- ====================================================================
-- 5. SCHEMA & SEED DATA FOR 'travello_flight'
-- ====================================================================
\c travello_flight;

CREATE TABLE IF NOT EXISTS flights (
    flight_id BIGSERIAL PRIMARY KEY,
    airline VARCHAR(255),
    flight_number VARCHAR(255),
    source VARCHAR(255),
    destination VARCHAR(255),
    departure_time VARCHAR(255),
    arrival_time VARCHAR(255),
    price DOUBLE PRECISION,
    available_seats INTEGER
);

INSERT INTO flights (airline, flight_number, source, destination, departure_time, arrival_time, price, available_seats)
VALUES
('IndiGo', '6E-204', 'Bangalore (BLR)', 'Goa (GOI)', '08:30 AM', '09:45 AM', 3200.0, 45),
('Air India', 'AI-101', 'Delhi (DEL)', 'Agra (AGR)', '07:00 AM', '08:15 AM', 2800.0, 35),
('Vistara', 'UK-812', 'Mumbai (BOM)', 'Kochi (COK)', '10:15 AM', '12:20 PM', 4200.0, 50);

-- ====================================================================
-- 6. SCHEMA FOR 'travello_booking'
-- ====================================================================
\c travello_booking;

CREATE TABLE IF NOT EXISTS bookings (
    booking_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    package_id BIGINT,
    trip_type VARCHAR(255),
    status VARCHAR(255),
    check_in DATE,
    check_out DATE,
    adults INTEGER,
    children INTEGER,
    hotel_name VARCHAR(255),
    hotel_price DOUBLE PRECISION,
    flight_number VARCHAR(255),
    flight_airline VARCHAR(255),
    flight_price DOUBLE PRECISION,
    total_amount DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS booking_destinations (
    destination_id BIGSERIAL PRIMARY KEY,
    destination_name VARCHAR(255),
    sequence_number INTEGER,
    arrival_date DATE,
    departure_date DATE,
    hotel_name VARCHAR(255),
    hotel_price DOUBLE PRECISION,
    flight_number VARCHAR(255),
    flight_airline VARCHAR(255),
    flight_price DOUBLE PRECISION,
    booking_id BIGINT REFERENCES bookings(booking_id) ON DELETE CASCADE
);

-- ====================================================================
-- 7. SCHEMA FOR 'travello_payment'
-- ====================================================================
\c travello_payment;

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT,
    user_id BIGINT,
    amount DOUBLE PRECISION,
    status VARCHAR(255)
);

-- ====================================================================
-- 8. SCHEMA FOR 'travello_userdata'
-- ====================================================================
\c travello_userdata;

CREATE TABLE IF NOT EXISTS user_data (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255),
    place VARCHAR(255),
    rating INTEGER,
    note VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS favorites (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255),
    favorite_place VARCHAR(255),
    favorite_image TEXT,
    note TEXT
);

INSERT INTO favorites (email, favorite_place, favorite_image, note)
VALUES 
('traveler@voyagecraft.com', 'Goa', 'https://images.unsplash.com/photo-1512343879784-a960bf40e7f2', 'Must visit Baga beach shacks and sunset cruise');
