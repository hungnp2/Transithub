-- Migration V1: Initial Schema for TransitHub on MySQL

CREATE TABLE location (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    province VARCHAR(150) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'Vietnam',
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE location_alias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_code VARCHAR(20) NOT NULL,
    alias VARCHAR(150) NOT NULL,
    normalized_alias VARCHAR(150) NOT NULL,
    CONSTRAINT UQ_location_alias_normalized UNIQUE(normalized_alias),
    CONSTRAINT FK_location_alias_location FOREIGN KEY (location_code) REFERENCES location(code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE transport_operator (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    phone VARCHAR(30) NULL,
    rating DECIMAL(3,2) NOT NULL DEFAULT 4.50,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    origin_location_id BIGINT NOT NULL,
    destination_location_id BIGINT NOT NULL,
    distance_km DECIMAL(10,2) NULL,
    estimated_duration_minutes INT NULL,
    CONSTRAINT UQ_route_origin_destination UNIQUE(origin_location_id, destination_location_id),
    CONSTRAINT FK_route_origin FOREIGN KEY (origin_location_id) REFERENCES location(id),
    CONSTRAINT FK_route_destination FOREIGN KEY (destination_location_id) REFERENCES location(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE trip (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    operator_id BIGINT NOT NULL,
    departure_time DATETIME(6) NOT NULL,
    arrival_time DATETIME(6) NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL DEFAULT 'SLEEPER',
    total_seats INT NOT NULL DEFAULT 40,
    base_price DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    canonical_trip_key VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_trip_route FOREIGN KEY (route_id) REFERENCES route(id),
    CONSTRAINT FK_trip_operator FOREIGN KEY (operator_id) REFERENCES transport_operator(id),
    INDEX IX_trip_route_departure (route_id, departure_time),
    INDEX IX_trip_operator_departure (operator_id, departure_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE data_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    source_type VARCHAR(30) NOT NULL DEFAULT 'API',
    base_url VARCHAR(500) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_success_at DATETIME(6) NULL,
    last_failure_at DATETIME(6) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE external_trip (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    source_trip_id VARCHAR(200) NOT NULL,
    normalized_trip_id BIGINT NULL,
    raw_payload LONGTEXT NULL,
    first_seen_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    last_seen_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    last_crawled_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    data_freshness_status VARCHAR(20) NOT NULL DEFAULT 'FRESH',
    CONSTRAINT UQ_external_trip_source_trip_id UNIQUE(source_id, source_trip_id),
    CONSTRAINT FK_external_trip_source FOREIGN KEY (source_id) REFERENCES data_source(id),
    CONSTRAINT FK_external_trip_normalized FOREIGN KEY (normalized_trip_id) REFERENCES trip(id) ON DELETE SET NULL,
    INDEX IX_external_trip_source_crawled (source_id, last_crawled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE trip_price_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    source_id BIGINT NULL,
    price DECIMAL(18,2) NOT NULL,
    observed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_price_history_trip FOREIGN KEY (trip_id) REFERENCES trip(id) ON DELETE CASCADE,
    CONSTRAINT FK_price_history_source FOREIGN KEY (source_id) REFERENCES data_source(id),
    INDEX IX_price_history_trip_observed (trip_id, observed_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pickup_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    location_id BIGINT NULL,
    name VARCHAR(200) NOT NULL,
    address VARCHAR(500) NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    pickup_time DATETIME(6) NULL,
    CONSTRAINT FK_pickup_point_trip FOREIGN KEY (trip_id) REFERENCES trip(id) ON DELETE CASCADE,
    CONSTRAINT FK_pickup_point_location FOREIGN KEY (location_id) REFERENCES location(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    seat_code VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT UQ_seat_trip_code UNIQUE(trip_id, seat_code),
    CONSTRAINT FK_seat_trip FOREIGN KEY (trip_id) REFERENCES trip(id) ON DELETE CASCADE,
    INDEX IX_seat_trip_status (trip_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seat_hold (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seat_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    session_id VARCHAR(100) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'HELD',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_seat_hold_seat FOREIGN KEY (seat_id) REFERENCES seat(id) ON DELETE CASCADE,
    INDEX IX_seat_hold_expires (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_booking_trip FOREIGN KEY (trip_id) REFERENCES trip(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    CONSTRAINT UQ_booking_seat UNIQUE(booking_id, seat_id),
    CONSTRAINT FK_booking_seat_booking FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE CASCADE,
    CONSTRAINT FK_booking_seat_seat FOREIGN KEY (seat_id) REFERENCES seat(id)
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
    CONSTRAINT UQ_payment_provider_txn UNIQUE(provider, provider_txn_id),
    CONSTRAINT FK_payment_booking FOREIGN KEY (booking_id) REFERENCES booking(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
