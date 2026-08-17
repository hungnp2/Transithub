-- Migration V2: Seed 63 Provinces, Major Transport Destinations & Comprehensive Aliases Mapped Directly by Location Code

-- 1. Insert Core Locations with Unique Codes
INSERT INTO location (code, name, province, latitude, longitude) VALUES 
-- 5 Central Municipalities & Top Transport Hubs
('SGN', 'TP. Hồ Chí Minh', 'Hồ Chí Minh', 10.776530, 106.700980),
('HAN', 'Hà Nội', 'Hà Nội', 21.028511, 105.804817),
('DAD', 'Đà Nẵng', 'Đà Nẵng', 16.054407, 108.202167),
('HPG', 'Hải Phòng', 'Hải Phòng', 20.844912, 106.688084),
('CTH', 'Cần Thơ', 'Cần Thơ', 10.045162, 105.746857),

-- Major Tourist & Bus Destinations
('DLT', 'Đà Lạt', 'Lâm Đồng', 11.940419, 108.458313),
('NTR', 'Nha Trang', 'Khánh Hòa', 12.238791, 109.196749),
('VTU', 'Vũng Tàu', 'Bà Rịa - Vũng Tàu', 10.345990, 107.084260),
('HUE', 'Huế', 'Thừa Thiên Huế', 16.463713, 107.590866),
('PQC', 'Phú Quốc', 'Kiên Giang', 10.289879, 103.984024),
('SPA', 'Sapa', 'Lào Cai', 22.336400, 103.843800),
('HOA', 'Hội An', 'Quảng Nam', 15.880058, 108.338046),
('QNH', 'Quy Nhơn', 'Bình Định', 13.782967, 109.219666),
('PTH', 'Phan Thiết', 'Bình Thuận', 10.933333, 108.100000),
('BDL', 'Buôn Ma Thuột', 'Đắk Lắk', 12.666191, 108.038247),
('PXU', 'Pleiku', 'Gia Lai', 13.983333, 108.000000),
('HLG', 'Hạ Long', 'Quảng Ninh', 20.950000, 107.083333),
('PRTC', 'Phan Rang - Tháp Chàm', 'Ninh Thuận', 11.566667, 108.983333),

-- Remaining Provinces of Vietnam
('AGG', 'Long Xuyên', 'An Giang', 10.383333, 105.433333),
('BGG', 'Bắc Giang', 'Bắc Giang', 21.273056, 106.194722),
('BKAN', 'Bắc Kạn', 'Bắc Kạn', 22.147222, 105.834722),
('BLU', 'Bạc Liêu', 'Bạc Liêu', 9.283333, 105.716667),
('BNN', 'Bắc Ninh', 'Bắc Ninh', 21.186111, 106.076389),
('BTR', 'Bến Tre', 'Bến Tre', 10.233333, 106.383333),
('BDG', 'Thủ Dầu Một', 'Bình Dương', 10.980556, 106.651944),
('BPN', 'Đồng Xoài', 'Bình Phước', 11.533333, 106.900000),
('CMA', 'Cà Mau', 'Cà Mau', 9.183333, 105.150000),
('CBG', 'Cao Bằng', 'Cao Bằng', 22.666667, 106.250000),
('DNO', 'Gia Nghĩa', 'Đắk Nông', 11.983333, 107.683333),
('DBN', 'Điện Biên Phủ', 'Điện Biên', 21.383333, 103.016667),
('BHU', 'Biên Hòa', 'Đồng Nai', 10.950000, 106.816667),
('TTH', 'Cao Lãnh', 'Đồng Tháp', 10.450000, 105.633333),
('HGG', 'Hà Giang', 'Hà Giang', 22.816667, 104.983333),
('HNA', 'Phủ Lý', 'Hà Nam', 20.541111, 105.913889),
('HTN', 'Hà Tĩnh', 'Hà Tĩnh', 18.333333, 105.900000),
('HDG', 'Hải Dương', 'Hải Dương', 20.933333, 106.316667),
('HGG_S', 'Vị Thanh', 'Hậu Giang', 9.783333, 105.466667),
('HBH', 'Hòa Bình', 'Hòa Bình', 20.816667, 105.333333),
('HYN', 'Hưng Yên', 'Hưng Yên', 20.650000, 106.050000),
('KGI', 'Rạch Giá', 'Kiên Giang', 10.016667, 105.083333),
('KTM', 'Kon Tum', 'Kon Tum', 14.350000, 108.000000),
('LCH', 'Lai Châu', 'Lai Châu', 22.400000, 103.466667),
('LSN', 'Lạng Sơn', 'Lạng Sơn', 21.850000, 106.750000),
('LCI', 'Lào Cai', 'Lào Cai', 22.483333, 103.966667),
('TAY', 'Tân An', 'Long An', 10.533333, 106.400000),
('NDH', 'Nam Định', 'Nam Định', 20.416667, 106.166667),
('NAN', 'Vinh', 'Nghệ An', 18.666667, 105.666667),
('NBH', 'Ninh Bình', 'Ninh Bình', 20.253889, 105.975000),
('PTO', 'Phú Thọ', 'Phú Thọ', 21.300000, 105.200000),
('PYN', 'Tuy Hòa', 'Phú Yên', 13.083333, 109.300000),
('QBH', 'Đồng Hới', 'Quảng Bình', 17.483333, 106.600000),
('QNG', 'Quảng Ngãi', 'Quảng Ngãi', 15.116667, 108.800000),
('QTR', 'Đông Hà', 'Quảng Trị', 16.816667, 107.100000),
('STG', 'Sóc Trăng', 'Sóc Trăng', 9.600000, 105.983333),
('SLA', 'Sơn La', 'Sơn La', 21.333333, 103.916667),
('TNY', 'Tây Ninh', 'Tây Ninh', 11.300000, 106.100000),
('TBH', 'Thái Bình', 'Thái Bình', 20.450000, 106.333333),
('TNN', 'Thái Nguyên', 'Thái Nguyên', 21.592778, 105.844167),
('THA', 'Thanh Hóa', 'Thanh Hóa', 19.800000, 105.766667),
('MYT', 'Mỹ Tho', 'Tiền Giang', 10.350000, 106.350000),
('TVH', 'Trà Vinh', 'Trà Vinh', 9.933333, 106.333333),
('TQG', 'Tuyên Quang', 'Tuyên Quang', 21.816667, 105.216667),
('VLG', 'Vĩnh Long', 'Vĩnh Long', 10.250000, 105.966667),
('VPY', 'Vĩnh Yên', 'Vĩnh Phúc', 21.308333, 105.604167),
('YBP', 'Yên Bái', 'Yên Bái', 21.700000, 104.866667);

-- 2. Insert Aliases Directly by Location Code (Super Clean & Human Readable!)

-- TP. Hồ Chí Minh (SGN)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('SGN', 'Sài Gòn', 'sai gon'),
('SGN', 'TPHCM', 'tphcm'),
('SGN', 'TP.HCM', 'tp hcm'),
('SGN', 'Ho Chi Minh City', 'ho chi minh city'),
('SGN', 'HCMC', 'hcmc'),
('SGN', 'TP Hồ Chí Minh', 'tp ho chi minh'),
('SGN', 'Sài Gòn HCM', 'sai gon hcm');

-- Hà Nội (HAN)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HAN', 'Ha Noi', 'ha noi'),
('HAN', 'Hanoi', 'hanoi'),
('HAN', 'HN', 'hn'),
('HAN', 'Thủ đô Hà Nội', 'thu do ha noi'),
('HAN', 'TP Hà Nội', 'tp ha noi');

-- Đà Nẵng (DAD)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('DAD', 'Da Nang', 'da nang'),
('DAD', 'Danang', 'danang'),
('DAD', 'DN', 'dn'),
('DAD', 'TP Đà Nẵng', 'tp da nang');

-- Hải Phòng (HPG)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HPG', 'Hai Phong', 'hai phong'),
('HPG', 'Haiphong', 'haiphong'),
('HPG', 'Đất Cảng', 'dat cang'),
('HPG', 'TP Hải Phòng', 'tp hai phong');

-- Cần Thơ (CTH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('CTH', 'Can Tho', 'can tho'),
('CTH', 'Tây Nam Bộ', 'tay nam bo'),
('CTH', 'TP Cần Thơ', 'tp can tho');

-- Đà Lạt (DLT)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('DLT', 'Da Lat', 'da lat'),
('DLT', 'Dalat', 'dalat'),
('DLT', 'Lâm Đồng', 'lam dong'),
('DLT', 'TP Đà Lạt', 'tp da lat'),
('DLT', 'Thành phố ngàn hoa', 'thanh pho ngan hoa');

-- Nha Trang (NTR)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('NTR', 'Nha Trang', 'nha trang'),
('NTR', 'Khánh Hòa', 'khanh hoa'),
('NTR', 'TP Nha Trang', 'tp nha trang');

-- Vũng Tàu (VTU)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('VTU', 'Vung Tau', 'vung tau'),
('VTU', 'Bà Rịa', 'ba ria'),
('VTU', 'Bà Rịa Vũng Tàu', 'ba ria vung tau'),
('VTU', 'TP Vũng Tàu', 'tp vung tau');

-- Huế (HUE)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HUE', 'Hue', 'hue'),
('HUE', 'Thừa Thiên Huế', 'thua thien hue'),
('HUE', 'Cố đô Huế', 'co do hue'),
('HUE', 'TP Huế', 'tp hue');

-- Sapa (SPA)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('SPA', 'Sa Pa', 'sa pa'),
('SPA', 'Sapa', 'sapa'),
('SPA', 'Lào Cai Sapa', 'lao cai sapa');

-- Hội An (HOA)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HOA', 'Hội An', 'hoi an'),
('HOA', 'Phố cổ Hội An', 'pho co hoi an');

-- Phú Quốc (PQC)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('PQC', 'Phu Quoc', 'phu quoc'),
('PQC', 'Đảo Ngọc', 'dao ngoc'),
('PQC', 'TP Phú Quốc', 'tp phu quoc');

-- Quy Nhơn (QNH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('QNH', 'Quy Nhon', 'quy nhon'),
('QNH', 'Bình Định', 'binh dinh'),
('QNH', 'TP Quy Nhơn', 'tp quy nhon');

-- Phan Thiết (PTH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('PTH', 'Phan Thiet', 'phan thiet'),
('PTH', 'Bình Thuận', 'binh thuan'),
('PTH', 'TP Phan Thiết', 'tp phan thiet'),
('PTH', 'Mũi Né', 'mui ne');

-- Buôn Ma Thuột (BDL)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('BDL', 'Buon Ma Thuot', 'buon ma thuot'),
('BDL', 'BMT', 'bmt'),
('BDL', 'Đắc Lắk', 'dac lak'),
('BDL', 'Daklak', 'daklak'),
('BDL', 'TP Buôn Ma Thuột', 'tp buon ma thuot');

-- Pleiku (PXU)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('PXU', 'Pleiku', 'pleiku'),
('PXU', 'Gia Lai', 'gia lai'),
('PXU', 'TP Pleiku', 'tp pleiku');

-- Hạ Long (HLG)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HLG', 'Ha Long', 'ha long'),
('HLG', 'Quảng Ninh', 'quang ninh'),
('HLG', 'TP Hạ Long', 'tp ha long'),
('HLG', 'Bãi Cháy', 'bai chay');

-- Phan Rang - Tháp Chàm (PRTC)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('PRTC', 'Phan Rang', 'phan rang'),
('PRTC', 'Tháp Chàm', 'thap cham'),
('PRTC', 'Ninh Thuận', 'ninh thuan');

-- An Giang (AGG)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('AGG', 'Long Xuyên', 'long xuyen'),
('AGG', 'An Giang', 'an giang'),
('AGG', 'Châu Đốc', 'chau doc');

-- Đồng Nai (BHU)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('BHU', 'Biên Hòa', 'bien hoa'),
('BHU', 'Đồng Nai', 'dong nai');

-- Bình Dương (BDG)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('BDG', 'Thủ Dầu Một', 'thu dau mot'),
('BDG', 'Bình Dương', 'binh duong');

-- Nghệ An (NAN)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('NAN', 'Vinh', 'vinh'),
('NAN', 'Nghệ An', 'nghe an');

-- Thanh Hóa (THA)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('THA', 'Thanh Hóa', 'thanh hoa'),
('THA', 'Sầm Sơn', 'sam son');

-- Đồng Tháp (TTH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('TTH', 'Cao Lãnh', 'cao lanh'),
('TTH', 'Đồng Tháp', 'dong thap'),
('TTH', 'Sa Đéc', 'sa dec');

-- Hà Giang (HGG)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('HGG', 'Hà Giang', 'ha giang'),
('HGG', 'Đồng Văn', 'dong van');

-- Phú Thọ (PTO)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('PTO', 'Việt Trì', 'viet tri'),
('PTO', 'Phú Thọ', 'phu tho');

-- Quảng Bình (QBH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('QBH', 'Đồng Hới', 'dong hoi'),
('QBH', 'Quảng Bình', 'quang binh'),
('QBH', 'Phong Nha', 'phong nha');

-- Ninh Bình (NBH)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('NBH', 'Ninh Bình', 'ninh binh'),
('NBH', 'Tràng An', 'trang an');

-- Sơn La (SLA)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('SLA', 'Sơn La', 'son la'),
('SLA', 'Mộc Châu', 'moc chau');

-- Vĩnh Phúc (VPY)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('VPY', 'Vĩnh Yên', 'vinh yen'),
('VPY', 'Vĩnh Phúc', 'vinh phuc'),
('VPY', 'Tam Đảo', 'tam dao');

-- Yên Bái (YBP)
INSERT INTO location_alias (location_code, alias, normalized_alias) VALUES 
('YBP', 'Yên Bái', 'yen bai'),
('YBP', 'Mù Cang Chải', 'mu cang chai');
