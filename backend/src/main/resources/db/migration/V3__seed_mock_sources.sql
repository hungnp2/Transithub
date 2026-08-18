-- Migration V3: Seed Core Transport Operator & Data Sources

-- 1. Default Core Transport Operator
INSERT INTO transport_operator (operator_code, name, phone, rating) VALUES 
('FUTA', 'Phương Trang (FUTA Bus Lines)', '1900 6067', 4.70);

-- 2. Official Travel Aggregators & Direct Bus Line Data Sources
INSERT INTO data_source (code, name, source_type, base_url, status) VALUES 
('VEXERE', 'VeXeRe.com Official Web Scraper', 'HTML_SCRAPER', 'https://vexere.com/', 'ACTIVE'),
('REDBUS', 'RedBus.vn Official Web Scraper', 'HTML_SCRAPER', 'https://www.redbus.vn/', 'ACTIVE'),
('FUTABUS', 'FUTA Bus Lines Official Portal (futabus.vn)', 'HTML_SCRAPER', 'https://futabus.vn/', 'ACTIVE'),
('PROVIDER_A', 'Provider A JSON REST API Partner', 'JSON_API', 'http://localhost:8080/api/v1/mock/provider-a/trips', 'ACTIVE'),
('PROVIDER_B', 'Provider B HTML Web Scraper Partner', 'HTML_SCRAPER', 'http://localhost:8080/api/v1/mock/provider-b/trips-page', 'ACTIVE');
