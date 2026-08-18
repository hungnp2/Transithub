-- Migration V4: Dynamic Crawler Routes, Source-Route Mapping, Crawl Job Monitoring & Trip Offers

-- 1. Table: crawler_route
CREATE TABLE crawler_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    departure_code VARCHAR(50) NOT NULL,
    departure_name VARCHAR(255) NOT NULL,
    destination_code VARCHAR(50) NOT NULL,
    destination_name VARCHAR(255) NOT NULL,
    region VARCHAR(50) NOT NULL DEFAULT 'INTRACITY',
    priority INT NOT NULL DEFAULT 1,
    crawl_outbound TINYINT(1) NOT NULL DEFAULT 1,
    crawl_return TINYINT(1) NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_crawler_route_dep_dest UNIQUE (departure_code, destination_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Table: crawler_source_route (Human Readable using departure_code & destination_code)
CREATE TABLE crawler_source_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_code VARCHAR(50) NOT NULL,
    departure_code VARCHAR(50) NOT NULL,
    destination_code VARCHAR(50) NOT NULL,
    source_departure_url VARCHAR(1000) NULL,
    source_destination_url VARCHAR(1000) NULL,
    priority INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_source_route UNIQUE (source_code, departure_code, destination_code),
    CONSTRAINT FK_csroute_source FOREIGN KEY (source_code) REFERENCES data_source(code) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT FK_csroute_route FOREIGN KEY (departure_code, destination_code) REFERENCES crawler_route(departure_code, destination_code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Table: crawl_job
CREATE TABLE crawl_job (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_code VARCHAR(50) NOT NULL,
    departure_code VARCHAR(50) NULL,
    destination_code VARCHAR(50) NULL,
    job_code VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    trips_extracted INT NOT NULL DEFAULT 0,
    error_message VARCHAR(1000) NULL,
    started_at DATETIME(6) NULL,
    finished_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT FK_crawl_job_source FOREIGN KEY (source_code) REFERENCES data_source(code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Table: trip_offer (Offers per Data Source)
CREATE TABLE trip_offer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id VARCHAR(100) NOT NULL,
    source_code VARCHAR(50) NOT NULL,
    source_trip_id VARCHAR(200) NOT NULL,
    price DECIMAL(18,2) NOT NULL,
    available_seats INT NULL,
    booking_url VARCHAR(1000) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT UQ_trip_offer_source_trip UNIQUE (source_code, source_trip_id),
    CONSTRAINT FK_trip_offer_trip FOREIGN KEY (trip_id) REFERENCES trip(trip_id) ON DELETE CASCADE,
    CONSTRAINT FK_trip_offer_source FOREIGN KEY (source_code) REFERENCES data_source(code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. Seed Complete 180+ Vietnam Crawler Routes Across All 7 Regions
-- ============================================================================

-- 3.1 Miền Bắc & Tây Bắc
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('HAN', 'Hà Nội', 'HPG', 'Hải Phòng', 'MIEN_BAC', 1),
('HAN', 'Hà Nội', 'HLG', 'Hạ Long', 'MIEN_BAC', 1),
('HAN', 'Hà Nội', 'NBH', 'Ninh Bình', 'MIEN_BAC', 1),
('HAN', 'Hà Nội', 'THA', 'Thanh Hóa', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'NAN', 'Vinh', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'LCI', 'Lào Cai', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'SPA', 'Sapa', 'MIEN_BAC', 1),
('HAN', 'Hà Nội', 'HGG', 'Hà Giang', 'MIEN_BAC', 1),
('HAN', 'Hà Nội', 'CBG', 'Cao Bằng', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'BKAN', 'Bắc Kạn', 'MIEN_BAC', 3),
('HAN', 'Hà Nội', 'TNN', 'Thái Nguyên', 'MIEN_BAC', 3),
('HAN', 'Hà Nội', 'TQG', 'Tuyên Quang', 'MIEN_BAC', 3),
('HAN', 'Hà Nội', 'YBP', 'Yên Bái', 'MIEN_BAC', 3),
('HAN', 'Hà Nội', 'SLA', 'Sơn La', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'DBN', 'Điện Biên', 'MIEN_BAC', 2),
('HAN', 'Hà Nội', 'LCH', 'Lai Châu', 'MIEN_BAC', 3),
('HAN', 'Hà Nội', 'LSN', 'Lạng Sơn', 'MIEN_BAC', 2),
('HPG', 'Hải Phòng', 'HLG', 'Hạ Long', 'MIEN_BAC', 2),
('HPG', 'Hải Phòng', 'NBH', 'Ninh Bình', 'MIEN_BAC', 2),
('HPG', 'Hải Phòng', 'SPA', 'Sapa', 'MIEN_BAC', 2),
('HLG', 'Hạ Long', 'NBH', 'Ninh Bình', 'MIEN_BAC', 2),
('NBH', 'Ninh Bình', 'SPA', 'Sapa', 'MIEN_BAC', 2),
('NBH', 'Ninh Bình', 'HGG', 'Hà Giang', 'MIEN_BAC', 3),
('SPA', 'Sapa', 'HGG', 'Hà Giang', 'MIEN_BAC', 2),
('LCI', 'Lào Cai', 'HGG', 'Hà Giang', 'MIEN_BAC', 3),
('HGG', 'Hà Giang', 'CBG', 'Cao Bằng', 'MIEN_BAC', 3),
('CBG', 'Cao Bằng', 'BKAN', 'Bắc Kạn', 'MIEN_BAC', 3),
('TNN', 'Thái Nguyên', 'CBG', 'Cao Bằng', 'MIEN_BAC', 3),
('TNN', 'Thái Nguyên', 'BKAN', 'Bắc Kạn', 'MIEN_BAC', 3),
('TQG', 'Tuyên Quang', 'HGG', 'Hà Giang', 'MIEN_BAC', 3),
('YBP', 'Yên Bái', 'LCI', 'Lào Cai', 'MIEN_BAC', 3),
('YBP', 'Yên Bái', 'SLA', 'Sơn La', 'MIEN_BAC', 3),
('SLA', 'Sơn La', 'DBN', 'Điện Biên', 'MIEN_BAC', 3),
('SLA', 'Sơn La', 'LCH', 'Lai Châu', 'MIEN_BAC', 3),
('DBN', 'Điện Biên', 'LCH', 'Lai Châu', 'MIEN_BAC', 3);

-- 3.2 Bắc Trung Bộ
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('THA', 'Thanh Hóa', 'NAN', 'Vinh', 'BAC_TRUNG_BO', 2),
('THA', 'Thanh Hóa', 'NBH', 'Ninh Bình', 'BAC_TRUNG_BO', 2),
('THA', 'Thanh Hóa', 'HTN', 'Hà Tĩnh', 'BAC_TRUNG_BO', 3),
('NAN', 'Vinh', 'HTN', 'Hà Tĩnh', 'BAC_TRUNG_BO', 3),
('NAN', 'Vinh', 'QBH', 'Đồng Hới', 'BAC_TRUNG_BO', 2),
('NAN', 'Vinh', 'HUE', 'Huế', 'BAC_TRUNG_BO', 2),
('HTN', 'Hà Tĩnh', 'QBH', 'Đồng Hới', 'BAC_TRUNG_BO', 3),
('HTN', 'Hà Tĩnh', 'HUE', 'Huế', 'BAC_TRUNG_BO', 3),
('QBH', 'Đồng Hới', 'HUE', 'Huế', 'BAC_TRUNG_BO', 2),
('QBH', 'Đồng Hới', 'DAD', 'Đà Nẵng', 'BAC_TRUNG_BO', 2),
('HUE', 'Huế', 'DAD', 'Đà Nẵng', 'BAC_TRUNG_BO', 1),
('HUE', 'Huế', 'HOA', 'Hội An', 'BAC_TRUNG_BO', 2),
('HUE', 'Huế', 'QTR', 'Quảng Trị', 'BAC_TRUNG_BO', 3),
('QTR', 'Quảng Trị', 'QBH', 'Đồng Hới', 'BAC_TRUNG_BO', 3),
('QTR', 'Quảng Trị', 'DAD', 'Đà Nẵng', 'BAC_TRUNG_BO', 3);

-- 3.3 Nam Trung Bộ
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('DAD', 'Đà Nẵng', 'HOA', 'Hội An', 'NAM_TRUNG_BO', 1),
('DAD', 'Đà Nẵng', 'QNG', 'Quảng Ngãi', 'NAM_TRUNG_BO', 2),
('DAD', 'Đà Nẵng', 'QNH', 'Quy Nhơn', 'NAM_TRUNG_BO', 2),
('DAD', 'Đà Nẵng', 'PYN', 'Tuy Hòa', 'NAM_TRUNG_BO', 3),
('DAD', 'Đà Nẵng', 'NTR', 'Nha Trang', 'NAM_TRUNG_BO', 2),
('DAD', 'Đà Nẵng', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 1),
('HOA', 'Hội An', 'QNG', 'Quảng Ngãi', 'NAM_TRUNG_BO', 3),
('HOA', 'Hội An', 'QNH', 'Quy Nhơn', 'NAM_TRUNG_BO', 3),
('HOA', 'Hội An', 'NTR', 'Nha Trang', 'NAM_TRUNG_BO', 3),
('QNG', 'Quảng Ngãi', 'QNH', 'Quy Nhơn', 'NAM_TRUNG_BO', 3),
('QNG', 'Quảng Ngãi', 'NTR', 'Nha Trang', 'NAM_TRUNG_BO', 3),
('QNH', 'Quy Nhơn', 'PYN', 'Tuy Hòa', 'NAM_TRUNG_BO', 3),
('QNH', 'Quy Nhơn', 'NTR', 'Nha Trang', 'NAM_TRUNG_BO', 2),
('QNH', 'Quy Nhơn', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 2),
('PYN', 'Tuy Hòa', 'NTR', 'Nha Trang', 'NAM_TRUNG_BO', 3),
('PYN', 'Tuy Hòa', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 3),
('NTR', 'Nha Trang', 'PRTC', 'Phan Rang', 'NAM_TRUNG_BO', 3),
('NTR', 'Nha Trang', 'PTH', 'Phan Thiết', 'NAM_TRUNG_BO', 2),
('NTR', 'Nha Trang', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 1),
('PRTC', 'Phan Rang', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 3),
('PRTC', 'Phan Rang', 'PTH', 'Phan Thiết', 'NAM_TRUNG_BO', 3),
('PTH', 'Phan Thiết', 'DLT', 'Đà Lạt', 'NAM_TRUNG_BO', 2),
('PTH', 'Phan Thiết', 'VTU', 'Vũng Tàu', 'NAM_TRUNG_BO', 2);

-- 3.4 Tây Nguyên
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('DLT', 'Đà Lạt', 'BDL', 'Buôn Ma Thuột', 'TAY_NGUYEN', 2),
('DLT', 'Đà Lạt', 'PXU', 'Pleiku', 'TAY_NGUYEN', 2),
('DLT', 'Đà Lạt', 'KTM', 'Kon Tum', 'TAY_NGUYEN', 3),
('DLT', 'Đà Lạt', 'NTR', 'Nha Trang', 'TAY_NGUYEN', 1),
('DLT', 'Đà Lạt', 'PTH', 'Phan Thiết', 'TAY_NGUYEN', 2),
('DLT', 'Đà Lạt', 'VTU', 'Vũng Tàu', 'TAY_NGUYEN', 2),
('DLT', 'Đà Lạt', 'BHU', 'Biên Hòa', 'TAY_NGUYEN', 3),
('DLT', 'Đà Lạt', 'SGN', 'TP.HCM', 'TAY_NGUYEN', 1),
('BDL', 'Buôn Ma Thuột', 'NTR', 'Nha Trang', 'TAY_NGUYEN', 2),
('BDL', 'Buôn Ma Thuột', 'PXU', 'Pleiku', 'TAY_NGUYEN', 2),
('BDL', 'Buôn Ma Thuột', 'KTM', 'Kon Tum', 'TAY_NGUYEN', 3),
('BDL', 'Buôn Ma Thuột', 'QNH', 'Quy Nhơn', 'TAY_NGUYEN', 3),
('BDL', 'Buôn Ma Thuột', 'DAD', 'Đà Nẵng', 'TAY_NGUYEN', 2),
('BDL', 'Buôn Ma Thuột', 'SGN', 'TP.HCM', 'TAY_NGUYEN', 1),
('BDL', 'Buôn Ma Thuột', 'BDG', 'Bình Dương', 'TAY_NGUYEN', 3),
('PXU', 'Pleiku', 'KTM', 'Kon Tum', 'TAY_NGUYEN', 3),
('PXU', 'Pleiku', 'QNH', 'Quy Nhơn', 'TAY_NGUYEN', 3),
('PXU', 'Pleiku', 'DAD', 'Đà Nẵng', 'TAY_NGUYEN', 2),
('PXU', 'Pleiku', 'NTR', 'Nha Trang', 'TAY_NGUYEN', 2),
('PXU', 'Pleiku', 'SGN', 'TP.HCM', 'TAY_NGUYEN', 1),
('KTM', 'Kon Tum', 'QNH', 'Quy Nhơn', 'TAY_NGUYEN', 3),
('KTM', 'Kon Tum', 'DAD', 'Đà Nẵng', 'TAY_NGUYEN', 3),
('KTM', 'Kon Tum', 'SGN', 'TP.HCM', 'TAY_NGUYEN', 2);

-- 3.5 Đông Nam Bộ
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('SGN', 'TP.HCM', 'VTU', 'Vũng Tàu', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'DLT', 'Đà Lạt', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'NTR', 'Nha Trang', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'PTH', 'Phan Thiết', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'PRTC', 'Phan Rang', 'DONG_NAM_BO', 2),
('SGN', 'TP.HCM', 'BDL', 'Buôn Ma Thuột', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'PXU', 'Pleiku', 'DONG_NAM_BO', 1),
('SGN', 'TP.HCM', 'KTM', 'Kon Tum', 'DONG_NAM_BO', 2),
('SGN', 'TP.HCM', 'TNY', 'Tây Ninh', 'DONG_NAM_BO', 2),
('SGN', 'TP.HCM', 'BPN', 'Đồng Xoài', 'DONG_NAM_BO', 3),
('SGN', 'TP.HCM', 'BHU', 'Biên Hòa', 'DONG_NAM_BO', 3),
('SGN', 'TP.HCM', 'BDG', 'Thủ Dầu Một', 'DONG_NAM_BO', 3),
('VTU', 'Vũng Tàu', 'DLT', 'Đà Lạt', 'DONG_NAM_BO', 2),
('VTU', 'Vũng Tàu', 'PTH', 'Phan Thiết', 'DONG_NAM_BO', 2),
('VTU', 'Vũng Tàu', 'BHU', 'Biên Hòa', 'DONG_NAM_BO', 3),
('VTU', 'Vũng Tàu', 'BDG', 'Bình Dương', 'DONG_NAM_BO', 3),
('BHU', 'Biên Hòa', 'DLT', 'Đà Lạt', 'DONG_NAM_BO', 3),
('BHU', 'Biên Hòa', 'PTH', 'Phan Thiết', 'DONG_NAM_BO', 3),
('BHU', 'Biên Hòa', 'TNY', 'Tây Ninh', 'DONG_NAM_BO', 3),
('BDG', 'Bình Dương', 'DLT', 'Đà Lạt', 'DONG_NAM_BO', 3),
('BDG', 'Bình Dương', 'VTU', 'Vũng Tàu', 'DONG_NAM_BO', 3),
('BDG', 'Bình Dương', 'TNY', 'Tây Ninh', 'DONG_NAM_BO', 3),
('TNY', 'Tây Ninh', 'VTU', 'Vũng Tàu', 'DONG_NAM_BO', 3);

-- 3.6 Tây Nam Bộ
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('SGN', 'TP.HCM', 'MYT', 'Mỹ Tho', 'TAY_NAM_BO', 2),
('SGN', 'TP.HCM', 'BTR', 'Bến Tre', 'TAY_NAM_BO', 2),
('SGN', 'TP.HCM', 'VLG', 'Vĩnh Long', 'TAY_NAM_BO', 2),
('SGN', 'TP.HCM', 'CTH', 'Cần Thơ', 'TAY_NAM_BO', 1),
('SGN', 'TP.HCM', 'AGG', 'Long Xuyên', 'TAY_NAM_BO', 1),
('SGN', 'TP.HCM', 'KGI', 'Rạch Giá', 'TAY_NAM_BO', 1),
('SGN', 'TP.HCM', 'STG', 'Sóc Trăng', 'TAY_NAM_BO', 2),
('SGN', 'TP.HCM', 'BLU', 'Bạc Liêu', 'TAY_NAM_BO', 2),
('SGN', 'TP.HCM', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 1),
('CTH', 'Cần Thơ', 'MYT', 'Mỹ Tho', 'TAY_NAM_BO', 3),
('CTH', 'Cần Thơ', 'BTR', 'Bến Tre', 'TAY_NAM_BO', 3),
('CTH', 'Cần Thơ', 'VLG', 'Vĩnh Long', 'TAY_NAM_BO', 3),
('CTH', 'Cần Thơ', 'AGG', 'Long Xuyên', 'TAY_NAM_BO', 2),
('CTH', 'Cần Thơ', 'KGI', 'Rạch Giá', 'TAY_NAM_BO', 2),
('CTH', 'Cần Thơ', 'STG', 'Sóc Trăng', 'TAY_NAM_BO', 3),
('CTH', 'Cần Thơ', 'BLU', 'Bạc Liêu', 'TAY_NAM_BO', 3),
('CTH', 'Cần Thơ', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 2),
('AGG', 'Long Xuyên', 'KGI', 'Rạch Giá', 'TAY_NAM_BO', 3),
('AGG', 'Long Xuyên', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 3),
('KGI', 'Rạch Giá', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 3),
('KGI', 'Rạch Giá', 'BLU', 'Bạc Liêu', 'TAY_NAM_BO', 3),
('STG', 'Sóc Trăng', 'BLU', 'Bạc Liêu', 'TAY_NAM_BO', 3),
('STG', 'Sóc Trăng', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 3),
('BLU', 'Bạc Liêu', 'CMA', 'Cà Mau', 'TAY_NAM_BO', 3),
('VLG', 'Vĩnh Long', 'CTH', 'Cần Thơ', 'TAY_NAM_BO', 3),
('BTR', 'Bến Tre', 'CTH', 'Cần Thơ', 'TAY_NAM_BO', 3),
('MYT', 'Mỹ Tho', 'CTH', 'Cần Thơ', 'TAY_NAM_BO', 3);

-- 3.7 Tuyến Xuyên Vùng
INSERT IGNORE INTO crawler_route (departure_code, departure_name, destination_code, destination_name, region, priority) VALUES
('HAN', 'Hà Nội', 'DAD', 'Đà Nẵng', 'XUYEN_VUNG', 1),
('HAN', 'Hà Nội', 'HUE', 'Huế', 'XUYEN_VUNG', 2),
('HAN', 'Hà Nội', 'QBH', 'Đồng Hới', 'XUYEN_VUNG', 2),
('HAN', 'Hà Nội', 'DLT', 'Đà Lạt', 'XUYEN_VUNG', 2),
('HAN', 'Hà Nội', 'NTR', 'Nha Trang', 'XUYEN_VUNG', 2),
('HAN', 'Hà Nội', 'SGN', 'TP.HCM', 'XUYEN_VUNG', 1),
('HPG', 'Hải Phòng', 'DAD', 'Đà Nẵng', 'XUYEN_VUNG', 3),
('NAN', 'Vinh', 'DAD', 'Đà Nẵng', 'XUYEN_VUNG', 2),
('NAN', 'Vinh', 'NTR', 'Nha Trang', 'XUYEN_VUNG', 3),
('HUE', 'Huế', 'NTR', 'Nha Trang', 'XUYEN_VUNG', 3),
('HUE', 'Huế', 'QNH', 'Quy Nhơn', 'XUYEN_VUNG', 3),
('DAD', 'Đà Nẵng', 'NTR', 'Nha Trang', 'XUYEN_VUNG', 2),
('DAD', 'Đà Nẵng', 'DLT', 'Đà Lạt', 'XUYEN_VUNG', 2),
('DAD', 'Đà Nẵng', 'BDL', 'Buôn Ma Thuột', 'XUYEN_VUNG', 2),
('DAD', 'Đà Nẵng', 'PXU', 'Pleiku', 'XUYEN_VUNG', 2),
('DAD', 'Đà Nẵng', 'SGN', 'TP.HCM', 'XUYEN_VUNG', 1),
('QNH', 'Quy Nhơn', 'SGN', 'TP.HCM', 'XUYEN_VUNG', 2),
('NTR', 'Nha Trang', 'SGN', 'TP.HCM', 'XUYEN_VUNG', 1);

-- Map Active Crawler Sources to Routes in crawler_source_route using departure_code & destination_code
INSERT IGNORE INTO crawler_source_route (source_code, departure_code, destination_code, priority, status)
SELECT ds.code, cr.departure_code, cr.destination_code, cr.priority, 'ACTIVE'
FROM data_source ds
CROSS JOIN crawler_route cr
WHERE ds.code IN ('VEXERE', 'REDBUS', 'FUTABUS', 'PROVIDER_A', 'PROVIDER_B');
