-- =====================================================================
-- SMART PARKING MANAGEMENT SYSTEM - SEED DATA (data.sql)
-- Real verified BCrypt hash for "password123":
-- $2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe
-- =====================================================================

-- Users (BCrypt hash for "password123")
INSERT INTO users (id, full_name, email, phone, role, password) VALUES
(1, 'Administrateur Principal', 'admin@parking.com', '+33 6 11 22 33 44', 'ADMIN', '$2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe'),
(2, 'Claire Manager', 'manager@parking.com', '+33 6 22 33 44 55', 'MANAGER', '$2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe'),
(3, 'Alexandre Opérateur', 'operator@parking.com', '+33 6 33 44 55 66', 'OPERATOR', '$2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe'),
(4, 'Jean Dupont', 'jean.dupont@gmail.com', '+33 6 44 55 66 77', 'USER', '$2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe'),
(5, 'Sophie Martin', 'sophie.martin@yahoo.fr', '+33 6 55 66 77 88', 'USER', '$2a$10$nlLBlkwqmp758bBWTISNDeU/gMY0AoL3kh1mWlbv8qVqX9szPFZGe')
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    password = VALUES(password),
    role = VALUES(role);

-- Parking Spaces (Zone A: VIP/PMR, Zone B: STANDARD, Zone C: ABONNE/STANDARD)
INSERT INTO parking_spaces (id, space_number, zone, type, status, hourly_rate) VALUES
(1, 'A-01', 'Zone A', 'VIP', 'OCCUPEE', 17500.00),
(2, 'A-02', 'Zone A', 'VIP', 'LIBRE', 17500.00),
(3, 'A-03', 'Zone A', 'PMR', 'LIBRE', 10000.00),
(4, 'A-04', 'Zone A', 'PMR', 'OCCUPEE', 10000.00),
(5, 'A-05', 'Zone A', 'STANDARD', 'RESERVEE', 15000.00),
(6, 'A-06', 'Zone A', 'STANDARD', 'LIBRE', 15000.00),
(7, 'B-01', 'Zone B', 'STANDARD', 'OCCUPEE', 10000.00),
(8, 'B-02', 'Zone B', 'STANDARD', 'LIBRE', 10000.00),
(9, 'B-03', 'Zone B', 'STANDARD', 'LIBRE', 10000.00),
(10, 'B-04', 'Zone B', 'STANDARD', 'HORS_SERVICE', 10000.00),
(11, 'B-05', 'Zone B', 'STANDARD', 'OCCUPEE', 10000.00),
(12, 'B-06', 'Zone B', 'STANDARD', 'LIBRE', 10000.00),
(13, 'C-01', 'Zone C', 'ABONNE', 'OCCUPEE', 7500.00),
(14, 'C-02', 'Zone C', 'ABONNE', 'LIBRE', 7500.00),
(15, 'C-03', 'Zone C', 'ABONNE', 'RESERVEE', 7500.00),
(16, 'C-04', 'Zone C', 'STANDARD', 'LIBRE', 7500.00),
(17, 'C-05', 'Zone C', 'STANDARD', 'LIBRE', 7500.00),
(18, 'C-06', 'Zone C', 'PMR', 'LIBRE', 7500.00)
ON DUPLICATE KEY UPDATE status=VALUES(status);

-- Vehicles
INSERT INTO vehicles (id, registration_number, brand, model, user_id) VALUES
(1, 'AB-123-CD', 'Peugeot', '308', 4),
(2, 'EF-456-GH', 'Renault', 'Clio V', 5),
(3, 'IJ-789-KL', 'Tesla', 'Model 3', 1),
(4, 'MN-012-OP', 'Toyota', 'Yaris', 2),
(5, 'QR-345-ST', 'Volkswagen', 'Golf 8', 3)
ON DUPLICATE KEY UPDATE brand=VALUES(brand);

-- Subscriptions
INSERT INTO subscriptions (id, user_id, vehicle_id, type, start_date, end_date, status, price) VALUES
(1, 4, 1, 'MENSUEL', '2026-10-01', '2026-10-31', 'ACTIF', 225000.00),
(2, 5, 2, 'ANNUEL', '2026-01-01', '2026-12-31', 'ACTIF', 2250000.00),
(3, 2, 4, 'JOURNALIER', '2026-10-10', '2026-10-11', 'EXPIRE', 75000.00)
ON DUPLICATE KEY UPDATE status=VALUES(status);

-- Reservations
INSERT INTO reservations (id, user_id, vehicle_id, space_id, start_time, end_time, status) VALUES
(1, 4, 1, 5, '2026-10-13 14:00:00', '2026-10-13 19:00:00', 'EN_COURS'),
(2, 5, 2, 15, '2026-10-14 08:00:00', '2026-10-14 18:00:00', 'EN_COURS')
ON DUPLICATE KEY UPDATE status=VALUES(status);

-- Parking Records (Active and finished)
INSERT INTO parking_records (id, vehicle_id, space_id, entry_time, exit_time, expected_duration, actual_duration, fee, status, overstay_minutes, overstay_fee, has_active_subscription) VALUES
(1, 3, 1, '2026-10-13 10:15:00', NULL, 180, NULL, 0.00, 'EN_COURS', 0, 0.00, FALSE),
(2, 4, 7, '2026-10-13 11:30:00', NULL, 120, NULL, 0.00, 'EN_COURS', 0, 0.00, FALSE),
(3, 1, 13, '2026-10-13 09:00:00', NULL, 480, NULL, 0.00, 'EN_COURS', 0, 0.00, TRUE),
(4, 2, 8, '2026-10-12 08:00:00', '2026-10-12 12:30:00', 240, 270, 48750.00, 'TERMINE', 30, 7500.00, FALSE)
ON DUPLICATE KEY UPDATE status=VALUES(status);
