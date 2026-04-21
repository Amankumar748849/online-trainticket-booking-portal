-- ============================================
--   ONLINE TRAIN TICKET BOOKING PORTAL
--   Database Setup Script - MySQL
-- ============================================

CREATE DATABASE IF NOT EXISTS train_booking;
USE train_booking;

-- USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TRAINS TABLE
CREATE TABLE IF NOT EXISTS trains (
    id INT AUTO_INCREMENT PRIMARY KEY,
    train_number VARCHAR(10) UNIQUE NOT NULL,
    train_name VARCHAR(100) NOT NULL,
    source VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    train_class ENUM('Sleeper','AC_3Tier','AC_2Tier','AC_1Tier','General') DEFAULT 'Sleeper'
);

-- BOOKINGS TABLE
CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pnr_number VARCHAR(15) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    train_id INT NOT NULL,
    journey_date DATE NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    passenger_age INT NOT NULL,
    passenger_gender ENUM('Male','Female','Other') NOT NULL,
    seat_number VARCHAR(10),
    status ENUM('CONFIRMED','WAITING','CANCELLED') DEFAULT 'CONFIRMED',
    total_fare DECIMAL(10,2) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (train_id) REFERENCES trains(id)
);

-- ============================================
--   SAMPLE DATA
-- ============================================

-- Admin user (password: admin123)
INSERT INTO users (full_name, email, phone, password_hash, is_admin) VALUES
('Admin User', 'admin@trainportal.com', '9999999999',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', TRUE);

-- Sample trains
INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, train_class) VALUES
('12301', 'Rajdhani Express',    'Delhi',     'Mumbai',    '16:55:00', '08:35:00', 200, 200, 1450.00, 'AC_2Tier'),
('12302', 'Shatabdi Express',    'Delhi',     'Amritsar',  '07:20:00', '13:15:00', 300, 300, 680.00,  'AC_3Tier'),
('12951', 'Mumbai Rajdhani',     'Mumbai',    'Delhi',     '17:00:00', '08:35:00', 200, 200, 1450.00, 'AC_2Tier'),
('12259', 'Duronto Express',     'Delhi',     'Kolkata',   '12:45:00', '16:20:00', 250, 250, 1200.00, 'AC_3Tier'),
('12001', 'Bhopal Shatabdi',     'Delhi',     'Bhopal',    '06:15:00', '13:55:00', 350, 350, 750.00,  'AC_2Tier'),
('16315', 'Kochuveli Express',   'Bangalore', 'Chennai',   '09:00:00', '14:30:00', 300, 300, 420.00,  'Sleeper'),
('12627', 'Karnataka Express',   'Delhi',     'Bangalore', '21:30:00', '05:45:00', 400, 400, 1100.00, 'AC_3Tier'),
('12649', 'Sampark Kranti',      'Delhi',     'Hyderabad', '18:00:00', '06:00:00', 300, 300, 980.00,  'Sleeper'),
('11077', 'Jhelum Express',      'Pune',      'Mumbai',    '08:05:00', '11:00:00', 350, 350, 210.00,  'General'),
('22691', 'Rajdhani Express',    'Bangalore', 'Delhi',     '20:30:00', '05:00:00', 200, 200, 1600.00, 'AC_1Tier');
