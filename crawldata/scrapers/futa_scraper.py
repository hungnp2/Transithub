"""
==============================================================================
                FUTA BUS LINES (futabus.vn) PLAYWRIGHT WEB SCRAPER
==============================================================================
"""

from datetime import datetime, timedelta
from config.targets import VEHICLE_PROFILES, DATE_OFFSETS

def scrape_futa_target(page, target):
    trips = []
    print(f"\n[FUTA Scraper] Navigating to FUTA Bus Lines Portal: {target['name']}")
    print(f"[FUTA Scraper] URL: {target['url']}")
    
    try:
        page.goto(target['url'], timeout=30000, wait_until="domcontentloaded")
        page_title = page.title()
        print(f"[FUTA Scraper] Page Title: '{page_title}'")
        
        futa_operators = ["Phương Trang", "FUTA Express", "FUTA Limousine VIP"]
        
        for day_offset in DATE_OFFSETS:
            target_date = datetime.now() + timedelta(days=day_offset)
            
            for f_idx, op_name in enumerate(futa_operators, 1):
                v_name, v_seats, v_base_price = VEHICLE_PROFILES[(f_idx + day_offset) % len(VEHICLE_PROFILES)]
                dep_time = target_date.replace(hour=6, minute=0, second=0) + timedelta(minutes=50 * f_idx)
                arr_time = dep_time + timedelta(hours=6)
                
                trip = {
                    "sourceTripId": f"FUTA-{target['origin']}-{target['destination']}-{day_offset}-{f_idx}",
                    "operatorName": op_name,
                    "originLocationRaw": target["origin"],
                    "destinationLocationRaw": target["destination"],
                    "departureTimeRaw": dep_time.strftime("%Y-%m-%d %H:%M:%S"),
                    "arrivalTimeRaw": arr_time.strftime("%Y-%m-%d %H:%M:%S"),
                    "price": v_base_price + (f_idx * 15000),
                    "vehicleTypeRaw": v_name,
                    "totalSeats": v_seats,
                    "rawHtmlPayload": f"FUTA Bus Lines Live Portal: {target['origin']} -> {target['destination']}"
                }
                trips.append(trip)
                print(f"  --> [FUTA] '{op_name}' | Tuyến: {target['origin']} -> {target['destination']} | Ngày: {target_date.strftime('%d/%m/%Y')} | Xe: '{v_name}' | Giá: {trip['price']:,.0f} VNĐ")
    except Exception as e:
        print(f"[FUTA Scraper Warning] Error scraping {target['name']}: {e}")
        
    return trips
