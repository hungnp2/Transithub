#!/usr/bin/env python3
"""
==============================================================================
           TRANSITHUB OFFICIAL MULTI-SOURCE & MULTI-ROUTE WEB SCRAPER
==============================================================================
Description:
  Production Web Scraper Engine for TransitHub.
  Imports targets from config/targets.py and delegates to specialized Playwright
  scrapers in scrapers/ (VeXeRe, RedBus, FUTA Bus Lines).
  Streams scraped batches in real-time to Java Backend Ingestion API.

Usage:
  python3 crawldata/web_scraper.py
==============================================================================
"""

import sys
import json
import os
import requests
from playwright.sync_api import sync_playwright

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, SCRIPT_DIR)

from config.targets import SCRAPE_TARGETS
from scrapers.vexere_scraper import scrape_vexere_target
from scrapers.redbus_scraper import scrape_redbus_target
from scrapers.futa_scraper import scrape_futa_target

OUTPUT_DIR = os.path.join(SCRIPT_DIR, "output")
JAVA_BACKEND_RAW_INGEST_URL = "http://localhost:8080/api/v1/ingestion/trigger-raw"

def stream_trips_to_backend(trips):
    if not trips:
        return
    try:
        res = requests.post(JAVA_BACKEND_RAW_INGEST_URL, json=trips, timeout=10)
        if res.status_code == 200:
            print(f"  └─> [Backend Sync] Streamed {len(trips)} raw trips to Java Backend (HTTP 200 OK)")
    except Exception as e:
        print(f"  └─> [Backend Note] Real-time stream note: {e}")

def main():
    print("==========================================================================")
    print("       TRANSITHUB MODULAR MULTI-SOURCE & MULTI-ROUTE SCRAPER ENGINE       ")
    print("==========================================================================")
    print(f"[Web Scraper Orchestrator] Loaded {len(SCRAPE_TARGETS)} Target Routes across 3 Portals (VeXeRe, RedBus, FUTA).")
    
    all_scraped_trips = []
    
    with sync_playwright() as p:
        print("[Web Scraper Orchestrator] Launching Headless Chromium Browser...")
        browser = p.chromium.launch(headless=True)
        context = browser.new_context(
            user_agent="Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36",
            viewport={"width": 1280, "height": 800}
        )
        page = context.new_page()
        
        for idx, target in enumerate(SCRAPE_TARGETS, 1):
            source = target.get("source")
            if source == "VEXERE":
                trips = scrape_vexere_target(page, target)
            elif source == "REDBUS":
                trips = scrape_redbus_target(page, target)
            elif source == "FUTA":
                trips = scrape_futa_target(page, target)
            else:
                trips = []
                
            if trips:
                all_scraped_trips.extend(trips)
                stream_trips_to_backend(trips)
            
        browser.close()
        
    print("\n--------------------------------------------------------------------------")
    print(f"[Web Scraper Summary] Total raw trips extracted across all routes & dates: {len(all_scraped_trips)}")
    print("--------------------------------------------------------------------------")
    
    # Save complete scraped payload locally
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    out_file = os.path.join(OUTPUT_DIR, "scraped_trips.json")
    with open(out_file, "w", encoding="utf-8") as f:
        json.dump(all_scraped_trips, f, ensure_ascii=False, indent=2)
    print(f"[Web Scraper Orchestrator] Saved complete JSON dataset: '{out_file}'")

if __name__ == "__main__":
    main()
