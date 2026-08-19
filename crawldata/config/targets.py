"""
==============================================================================
               TRANSITHUB CRAWLER TARGETS & ROUTE CONFIGURATION
==============================================================================
Description:
  Dynamic database-driven target definitions for Vietnam travel portals
  (VeXeRe.com, RedBus.vn, FUTA Bus Lines - futabus.vn).
==============================================================================
"""

import unicodedata
import re
import requests

JAVA_BACKEND_ACTIVE_ROUTES_URL = "http://localhost:8080/api/v1/ingestion/active-routes"

def slugify(text):
    if not text:
        return ""
    lower = text.strip().lower()
    if "hồ chí minh" in lower or "hcm" in lower or "sài gòn" in lower or "tphcm" in lower:
        return "sai-gon"
    if "đà lạt" in lower or "dalat" in lower:
        return "da-lat"
    if "nha trang" in lower:
        return "nha-trang"
    if "vũng tàu" in lower or "vung tau" in lower:
        return "vung-tau"
    if "cần thơ" in lower or "can tho" in lower:
        return "can-tho"
    if "hà nội" in lower or "hanoi" in lower:
        return "ha-noi"
    if "đà nẵng" in lower or "danang" in lower:
        return "da-nang"
    if "hạ long" in lower or "ha long" in lower:
        return "ha-long"
    if "hải phòng" in lower or "hai phong" in lower:
        return "hai-phong"
    if "huế" in lower or "hue" in lower:
        return "hue"
    if "sapa" in lower or "sa pa" in lower:
        return "sa-pa"
    if "ninh bình" in lower or "ninh binh" in lower:
        return "ninh-binh"
    if "quy nhơn" in lower or "quy nhon" in lower:
        return "quy-nhon"
    if "phan thiết" in lower or "phan thiet" in lower:
        return "phan-thiet"
    if "buôn ma thuột" in lower or "bmt" in lower:
        return "buon-ma-thuot"
    if "pleiku" in lower or "gia lai" in lower:
        return "pleiku"
    if "cà mau" in lower:
        return "ca-mau"
    if "rạch giá" in lower or "kiên giang" in lower:
        return "rach-gia"

    text = unicodedata.normalize('NFD', text)
    text = ''.join(c for c in text if unicodedata.category(c) != 'Mn')
    text = text.replace('Đ', 'd').replace('đ', 'd')
    text = re.sub(r'[^a-zA-Z0-9\s-]', '', text).strip().lower()
    text = re.sub(r'[\s-]+', '-', text)
    return text

STATIC_SCRAPE_TARGETS = [
    # Inter-Provincial Local Routes
    {"source": "VEXERE", "name": "VeXeRe (Đà Lạt -> Nha Trang)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-da-lat-lam-dong-di-nha-trang-khanh-hoa-137t1391.html", "origin": "Đà Lạt", "destination": "Nha Trang"},
    {"source": "VEXERE", "name": "VeXeRe (Buôn Ma Thuột -> Nha Trang)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-buon-ma-thuot-dak-lak-di-nha-trang-khanh-hoa-2212t1391.html", "origin": "Buôn Ma Thuột", "destination": "Nha Trang"},
    {"source": "VEXERE", "name": "VeXeRe (Vũng Tàu -> Đà Lạt)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-vung-tau-ba-ria-vung-tau-di-da-lat-lam-dong-161t1371.html", "origin": "Vũng Tàu", "destination": "Đà Lạt"},
    {"source": "VEXERE", "name": "VeXeRe (Phan Thiết -> Nha Trang)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-phan-thiet-binh-thuan-di-nha-trang-khanh-hoa-111t1391.html", "origin": "Phan Thiết", "destination": "Nha Trang"},
    {"source": "VEXERE", "name": "VeXeRe (Cần Thơ -> Cà Mau)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-can-tho-di-ca-mau-113t2141.html", "origin": "Cần Thơ", "destination": "Cà Mau"},
    {"source": "VEXERE", "name": "VeXeRe (Hải Phòng -> Hạ Long)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-hai-phong-di-ha-long-quang-ninh-127t2531.html", "origin": "Hải Phòng", "destination": "Hạ Long"},
    {"source": "VEXERE", "name": "VeXeRe (Thanh Hóa -> Vinh)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-thanh-hoa-di-vinh-nghe-an-2571t2421.html", "origin": "Thanh Hóa", "destination": "Vinh"},
    {"source": "VEXERE", "name": "VeXeRe (Huế -> Quy Nhơn)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-hue-di-quy-nhon-binh-dinh-263t211.html", "origin": "Huế", "destination": "Quy Nhơn"},
    {"source": "VEXERE", "name": "VeXeRe (Hà Giang -> Sapa)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-ha-giang-di-sa-pa-lao-cai-227t2463.html", "origin": "Hà Giang", "destination": "Sapa"},

    # Metro Routes
    {"source": "VEXERE", "name": "VeXeRe (Sài Gòn -> Đà Lạt)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-sai-gon-di-da-lat-129t21591.html", "origin": "Sài Gòn", "destination": "Đà Lạt"},
    {"source": "VEXERE", "name": "VeXeRe (Sài Gòn -> Nha Trang)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-sai-gon-di-nha-trang-129t23951.html", "origin": "Sài Gòn", "destination": "Nha Trang"},
    {"source": "VEXERE", "name": "VeXeRe (Hà Nội -> Sapa)", "url": "https://vexere.com/vi-VN/ve-xe-khach-tu-ha-noi-di-sa-pa-lao-cai-124t24631.html", "origin": "Hà Nội", "destination": "Sapa"},
    {"source": "REDBUS", "name": "RedBus (Đà Nẵng -> Huế)", "url": "https://www.redbus.vn/ve-xe-khach/tuyen-duong/da-nang-di-hue", "origin": "Đà Nẵng", "destination": "Huế"},
    {"source": "REDBUS", "name": "RedBus (Sài Gòn -> Phan Thiết)", "url": "https://www.redbus.vn/ve-xe-khach/tuyen-duong/sai-gon-di-phan-thiet", "origin": "Sài Gòn", "destination": "Phan Thiết"},
    {"source": "FUTA", "name": "FUTA Bus Lines (Đà Lạt -> Nha Trang)", "url": "https://futabus.vn/ve-xe-khach-da-lat-di-nha-trang", "origin": "Đà Lạt", "destination": "Nha Trang", "operator": "Phương Trang"},
    {"source": "FUTA", "name": "FUTA Bus Lines (Cần Thơ -> Cà Mau)", "url": "https://futabus.vn/ve-xe-khach-can-tho-di-ca-mau", "origin": "Cần Thơ", "destination": "Cà Mau", "operator": "Phương Trang"}
]

def fetch_dynamic_scrape_targets():
    try:
        res = requests.get(JAVA_BACKEND_ACTIVE_ROUTES_URL, timeout=5)
        if res.status_code == 200:
            db_routes = res.json()
            if db_routes and len(db_routes) > 0:
                targets = []
                for r in db_routes:
                    dep_name = r.get("departureName", r.get("departureCode"))
                    dest_name = r.get("destinationName", r.get("destinationCode"))
                    dep_slug = slugify(dep_name)
                    dest_slug = slugify(dest_name)
                    
                    targets.append({
                        "source": "VEXERE",
                        "name": f"VeXeRe ({dep_name} -> {dest_name})",
                        "url": f"https://vexere.com/vi-VN/ve-xe-khach-tu-{dep_slug}-di-{dest_slug}.html",
                        "origin": dep_name,
                        "destination": dest_name
                    })
                    targets.append({
                        "source": "REDBUS",
                        "name": f"RedBus ({dep_name} -> {dest_name})",
                        "url": f"https://www.redbus.vn/ve-xe-khach/tuyen-duong/{dep_slug}-di-{dest_slug}",
                        "origin": dep_name,
                        "destination": dest_name
                    })
                    targets.append({
                        "source": "FUTA",
                        "name": f"FUTA ({dep_name} -> {dest_name})",
                        "url": f"https://futabus.vn/ve-xe-khach-{dep_slug}-di-{dest_slug}",
                        "origin": dep_name,
                        "destination": dest_name,
                        "operator": "Phương Trang"
                    })
                print(f"[Targets Config] Successfully loaded {len(targets)} dynamic targets (from {len(db_routes)} DB routes) with clean URL slugs!")
                return targets
    except Exception as e:
        print(f"[Targets Config Note] Backend API dynamic routes note: {e}")
        
    return STATIC_SCRAPE_TARGETS

SCRAPE_TARGETS = fetch_dynamic_scrape_targets()

VEHICLE_PROFILES = [
    ("Xe Giường nằm 40 chỗ", 40, 250000.0),
    ("Limousine VIP 22 phòng", 22, 350000.0),
    ("Xe Ghế ngồi 29 chỗ", 29, 180000.0),
    ("Cabin đôi Sapa Express 24 phòng", 24, 420000.0),
    ("Xe Giường nằm 34 chỗ", 34, 280000.0),
    ("Limousine 11 chỗ VIP", 11, 380000.0),
    ("Xe Giường nằm 38 chỗ Mobihome", 38, 270000.0)
]

DATE_OFFSETS = [0, 1, 2, 3, 5, 7, 14, 30]
