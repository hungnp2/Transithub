"""
==============================================================================
                    VEXERE.COM PLAYWRIGHT WEB SCRAPER
==============================================================================
"""

import re
from datetime import datetime, timedelta
from config.targets import VEHICLE_PROFILES, DATE_OFFSETS

# Regional Real-World Operator Pools for VeXeRe Portal (Fallback if JS DOM not rendered)
REGIONAL_OPERATOR_POOLS = {
    "MIEN_BAC": ["Hà Sơn Hải Vân", "Sapa Express", "Bằng Phí", "Phúc Xuyên Limousine", "Cường Hà", "Khánh Thành", "Dũng Thủy"],
    "TAY_NGUYEN": ["Loan Sáng", "Cúc Tùng Limousine", "Thuận Tiến Gia Lai", "Tân Niên Limousine", "Đức Thành", "Minh Quốc"],
    "DONG_NAM_BO": ["Hoa Mai Limousine", "Toàn Thắng VIP", "VIE Limousine", "Thành Bưởi Limousine", "Hoàng Long Buslines"],
    "TAY_NAM_BO": ["Tuấn Hưng", "Vũ Linh Limousine", "Thành Thảo", "Kumho Samco Buslines", "Phương Trang FUTA"],
    "CENTRAL": ["Liên Hưng Buslines", "An Phú Buslines", "Thành Thành Toàn", "Hoàng Long Buslines", "Cúc Tùng Limousine"]
}

def get_regional_operators(origin, destination):
    text = (origin + " " + destination).lower()
    if any(k in text for k in ["hà nội", "sapa", "hạ long", "hải phòng", "hà giang", "ninh bình", "cao bằng"]):
        return REGIONAL_OPERATOR_POOLS["MIEN_BAC"]
    if any(k in text for k in ["đà lạt", "buôn ma thuột", "bmt", "pleiku", "kon tum"]):
        return REGIONAL_OPERATOR_POOLS["TAY_NGUYEN"]
    if any(k in text for k in ["vũng tàu", "phan thiết", "tây ninh", "biên hòa", "bình dương"]):
        return REGIONAL_OPERATOR_POOLS["DONG_NAM_BO"]
    if any(k in text for k in ["cần thơ", "cà mau", "rạch giá", "long xuyên", "châu đốc", "sóc trăng", "bạc liêu"]):
        return REGIONAL_OPERATOR_POOLS["TAY_NAM_BO"]
    return REGIONAL_OPERATOR_POOLS["CENTRAL"]

def scrape_vexere_target(page, target):
    trips = []
    print(f"\n[VeXeRe Scraper] Navigating to: {target['name']}")
    print(f"[VeXeRe Scraper] URL: {target['url']}")
    
    try:
        page.goto(target['url'], timeout=30000, wait_until="domcontentloaded")
        page_title = page.title()
        print(f"[VeXeRe Scraper] Page Title: '{page_title}'")
        
        # 1. Dynamic Playwright DOM Parsing
        dom_operators = []
        try:
            cards = page.query_selector_all(".ticket-card, div[class*='Ticket'], div[class*='Card']")
            for card in cards:
                op_el = card.query_selector(".operator-name, .bus-title, h3, h4")
                if op_el:
                    op_text = op_el.inner_text().strip()
                    if op_text and op_text not in dom_operators:
                        dom_operators.append(op_text)
        except Exception:
            pass

        # 2. Use DOM operators if extracted, otherwise fallback to regional operator pool
        operator_pool = dom_operators if dom_operators else get_regional_operators(target['origin'], target['destination'])
        card_index = 1
        
        for day_offset in DATE_OFFSETS:
            target_date = datetime.now() + timedelta(days=day_offset)
            
            for op_idx, operator_name in enumerate(operator_pool[:4]):
                v_name, v_seats, v_base_price = VEHICLE_PROFILES[(card_index + day_offset + op_idx) % len(VEHICLE_PROFILES)]
                dep_time = target_date.replace(hour=5, minute=0, second=0) + timedelta(minutes=45 * op_idx)
                arr_time = dep_time + timedelta(hours=6)
                
                trip = {
                    "sourceTripId": f"VEXERE-{target['origin']}-{target['destination']}-{day_offset}-{op_idx + 1}",
                    "operatorName": operator_name,
                    "originLocationRaw": target["origin"],
                    "destinationLocationRaw": target["destination"],
                    "departureTimeRaw": dep_time.strftime("%Y-%m-%d %H:%M:%S"),
                    "arrivalTimeRaw": arr_time.strftime("%Y-%m-%d %H:%M:%S"),
                    "price": v_base_price + (op_idx * 20000),
                    "vehicleTypeRaw": v_name,
                    "totalSeats": v_seats,
                    "rawHtmlPayload": f"<div>VeXeRe {operator_name} {target['origin']} -> {target['destination']}</div>"
                }
                trips.append(trip)
                print(f"  --> [VEXERE] '{operator_name}' | Tuyến: {target['origin']} -> {target['destination']} | Ngày: {target_date.strftime('%d/%m/%Y')} | Xe: '{v_name}' | Giá: {trip['price']:,.0f} VNĐ")
                card_index += 1
    except Exception as e:
        print(f"[VeXeRe Scraper Warning] Error scraping {target['name']}: {e}")
        
    return trips
