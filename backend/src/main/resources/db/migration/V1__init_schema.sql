-- Migration V1: Initial Core Schema for TransitHub Aggregator Platform

CREATE TABLE location (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    province VARCHAR(100) NOT NULL,
    country VARCHAR(50) NOT NULL DEFAULT 'Vietnam',
    latitude DECIMAL(10,8) NULL,
    longitude DECIMAL(11,8) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX IX_location_province (province)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE location_alias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_code VARCHAR(20) NOT NULL,
    alias VARCHAR(100) NOT NULL,
    normalized_alias VARCHAR(100) NOT NULL,
    CONSTRAINT FK_alias_location FOREIGN KEY (location_code) REFERENCES location(code) ON DELETE CASCADE,
    INDEX IX_alias_normalized (normalized_alias)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE transport_operator (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NULL,
    rating DECIMAL(3,2) NOT NULL DEFAULT 4.50,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    origin_location_code VARCHAR(20) NOT NULL,
    destination_location_code VARCHAR(20) NOT NULL,
    distance_km DECIMAL(8,2) NULL,
    estimated_duration_minutes INT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_route_origin_dest UNIQUE (origin_location_code, destination_location_code),
    CONSTRAINT FK_route_origin FOREIGN KEY (origin_location_code) REFERENCES location(code) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT FK_route_destination FOREIGN KEY (destination_location_code) REFERENCES location(code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vehicle_type (
    code VARCHAR(30) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    default_seats INT NOT NULL DEFAULT 40,
    category VARCHAR(30) NOT NULL DEFAULT 'BUS',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO vehicle_type (code, name, description, default_seats, category) VALUES
('SLEEPER', 'Xe Giường Nằm', 'Xe khách giường nằm tiêu chuẩn 38-40 chỗ', 40, 'BUS'),
('LIMOUSINE', 'Xe Limousine / Phòng VIP', 'Xe limousine phòng nằm cao cấp 11-22 phòng', 22, 'BUS'),
('SEATER', 'Xe Ghế Ngồi VIP', 'Xe ghế ngồi cao cấp ngả lưng 29 chỗ', 29, 'BUS'),
('CABIN', 'Xe Cabin Đôi Sapa Express', 'Xe cabin phòng nằm đôi sang trọng', 24, 'BUS');

CREATE TABLE trip (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id VARCHAR(100) NOT NULL UNIQUE,
    route_id BIGINT NOT NULL,
    operator_code VARCHAR(50) NOT NULL,
    vehicle_type_code VARCHAR(30) NOT NULL DEFAULT 'SLEEPER',
    departure_time DATETIME(6) NOT NULL,
    arrival_time DATETIME(6) NOT NULL,
    total_seats INT NOT NULL DEFAULT 40,
    base_price DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    canonical_trip_key VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_trip_route FOREIGN KEY (route_id) REFERENCES route(id),
    CONSTRAINT FK_trip_operator FOREIGN KEY (operator_code) REFERENCES transport_operator(operator_code) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT FK_trip_vehicle_type FOREIGN KEY (vehicle_type_code) REFERENCES vehicle_type(code) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX IX_trip_id (trip_id),
    INDEX IX_trip_route_departure (route_id, departure_time),
    INDEX IX_trip_operator_departure (operator_code, departure_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE trip_stop_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id VARCHAR(100) NOT NULL,
    stop_type VARCHAR(20) NOT NULL,
    stop_name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NULL,
    stop_time DATETIME(6) NULL,
    location_code VARCHAR(50) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_stop_point_trip FOREIGN KEY (trip_id) REFERENCES trip(trip_id) ON DELETE CASCADE,
    CONSTRAINT FK_stop_point_location FOREIGN KEY (location_code) REFERENCES location(code) ON DELETE SET NULL,
    INDEX IX_stop_point_trip_type (trip_id, stop_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE data_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    source_type VARCHAR(30) NOT NULL,
    base_url VARCHAR(500) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_success_at DATETIME(6) NULL,
    last_failure_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE external_trip (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_code VARCHAR(50) NOT NULL,
    source_trip_id VARCHAR(200) NOT NULL,
    normalized_trip_id VARCHAR(100) NULL,
    raw_price DECIMAL(18,2) NULL,
    raw_payload LONGTEXT NULL,
    first_seen_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    last_seen_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    last_crawled_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    data_freshness_status VARCHAR(20) NOT NULL DEFAULT 'FRESH',
    CONSTRAINT UQ_external_trip_source_trip_id UNIQUE (source_code, source_trip_id),
    CONSTRAINT FK_external_trip_source FOREIGN KEY (source_code) REFERENCES data_source(code) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT FK_external_trip_normalized FOREIGN KEY (normalized_trip_id) REFERENCES trip(trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE trip_price_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id VARCHAR(100) NOT NULL,
    source_code VARCHAR(50) NULL,
    price DECIMAL(18,2) NOT NULL,
    observed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_price_hist_trip FOREIGN KEY (trip_id) REFERENCES trip(trip_id),
    CONSTRAINT FK_price_hist_source FOREIGN KEY (source_code) REFERENCES data_source(code) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX IX_price_history_trip_observed (trip_id, observed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id VARCHAR(100) NOT NULL,
    seat_code VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT UQ_seat_trip_code UNIQUE (trip_id, seat_code),
    CONSTRAINT FK_seat_trip FOREIGN KEY (trip_id) REFERENCES trip(trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seat_hold (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seat_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    session_id VARCHAR(100) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'HELD',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_hold_seat FOREIGN KEY (seat_id) REFERENCES seat(id),
    INDEX IX_seat_hold_expires (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    trip_id VARCHAR(100) NOT NULL,
    customer_name VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_booking_trip FOREIGN KEY (trip_id) REFERENCES trip(trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_seat (
    booking_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    PRIMARY KEY (booking_id, seat_id),
    CONSTRAINT FK_bseat_booking FOREIGN KEY (booking_id) REFERENCES booking(id),
    CONSTRAINT FK_bseat_seat FOREIGN KEY (seat_id) REFERENCES seat(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    provider_txn_id VARCHAR(200) NULL,
    idempotency_key VARCHAR(200) NOT NULL UNIQUE,
    amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_payment_provider_txn UNIQUE (provider, provider_txn_id),
    CONSTRAINT FK_payment_booking FOREIGN KEY (booking_id) REFERENCES booking(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
