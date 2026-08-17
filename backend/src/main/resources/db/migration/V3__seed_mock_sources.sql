-- Migration V3: Seed Transport Operators and Data Sources

-- Transport Operators
INSERT INTO transport_operator (name, phone, rating) VALUES 
('Phương Trang (FUTA Bus Lines)', '1900 6067', 4.70),
('Thành Bưởi Limousine', '1900 6079', 4.50),
('Hoàng Long Bus', '0225 3920920', 4.30),
('Kumho Samco Buslines', '028 35112112', 4.60);

-- Data Sources
INSERT INTO data_source (code, name, source_type, base_url, status) VALUES 
('MOCK_PROVIDER_A', 'Mock Provider A (Rest API JSON)', 'MOCK', 'http://localhost:8080/api/mock/provider-a', 'ACTIVE'),
('MOCK_PROVIDER_B', 'Mock Provider B (HTML Scraper)', 'HTML', 'http://localhost:8080/api/mock/provider-b', 'ACTIVE'),
('GTFS_PUBLIC_FEED', 'Public Transit GTFS Feed', 'FILE', 'https://data.transithub.internal/gtfs.zip', 'ACTIVE');
