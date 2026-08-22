import { ArrowRightLeft, Search, UsersRound } from "lucide-react";
import type { LocationResponse, TransportOperator, TripResponse } from "../types";
import { useSearchStore } from "../store/searchStore";

type SearchPanelProps = {
  locations: LocationResponse[];
  operators: TransportOperator[];
  trips: TripResponse[];
};

export function SearchPanel({ locations, operators, trips }: SearchPanelProps) {
  const {
    origin,
    destination,
    travelDate,
    seatCount,
    operator,
    vehicleType,
    maxPrice,
    setField
  } = useSearchStore();

  const vehicleTypes = Array.from(
    new Map(
      trips
        .filter((trip) => trip.vehicleTypeCode)
        .map((trip) => [trip.vehicleTypeCode, trip.vehicleTypeName ?? trip.vehicleTypeCode])
    )
  );
  const priceDays = [
    ["T5 · 20/08", 690000, true],
    ["T6 · 21/08", maxPrice, false],
    ["T7 · 22/08", 890000, false],
    ["CN · 23/08", 650000, true],
    ["T2 · 24/08", 720000, false],
    ["T3 · 25/08", 760000, false],
    ["T4 · 26/08", 680000, true]
  ] as const;

  return (
    <section className="search-shell">
      <div className="search-grid">
        <label className="field">
          <span>Điểm đi</span>
          <select value={origin} onChange={(event) => setField("origin", event.target.value)}>
            {locations.map((location) => (
              <option key={location.code} value={location.code}>
                {location.name}
              </option>
            ))}
          </select>
        </label>

        <button
          className="swap-button"
          aria-label="Đổi chiều"
          title="Đổi chiều"
          onClick={() => {
            setField("origin", destination);
            setField("destination", origin);
          }}
        >
          <ArrowRightLeft size={19} />
        </button>

        <label className="field">
          <span>Điểm đến</span>
          <select value={destination} onChange={(event) => setField("destination", event.target.value)}>
            {locations.map((location) => (
              <option key={location.code} value={location.code}>
                {location.name}
              </option>
            ))}
          </select>
        </label>

        <label className="field compact">
          <span>Ngày</span>
          <input
            type="date"
            value={travelDate}
            onChange={(event) => setField("travelDate", event.target.value)}
          />
        </label>

        <label className="field seats">
          <span>Số ghế</span>
          <div className="stepper">
            <UsersRound size={18} />
            <button
              aria-label="Giảm số ghế"
              title="Giảm số ghế"
              onClick={() => setField("seatCount", Math.max(1, seatCount - 1))}
            >
              -
            </button>
            <strong>{seatCount}</strong>
            <button
              aria-label="Tăng số ghế"
              title="Tăng số ghế"
              onClick={() => setField("seatCount", Math.min(3, seatCount + 1))}
            >
              +
            </button>
          </div>
        </label>
      </div>

      <div className="filter-row">
        <div className="pill-tabs">
          <button
            className={`pill ${vehicleType === "all" ? "active" : ""}`}
            onClick={() => setField("vehicleType", "all")}
          >
            Tất cả dòng xe
          </button>
          {vehicleTypes.map(([code, name]) => (
            <button
              key={code}
              className={`pill ${vehicleType === code ? "active" : ""}`}
              onClick={() => setField("vehicleType", code ?? "all")}
            >
              {name}
            </button>
          ))}
          <button
            className={`pill ${operator !== "all" ? "active" : ""}`}
            onClick={() => setField("operator", operator === "all" ? operators[0]?.operatorCode ?? "all" : "all")}
          >
            {operator === "all"
              ? "Nhà xe nổi bật"
              : operators.find((item) => item.operatorCode === operator)?.name ?? "Nhà xe"}
          </button>
          <button className={`pill ${maxPrice <= 300000 ? "active" : ""}`} onClick={() => setField("maxPrice", 300000)}>
            Dưới 300k
          </button>
        </div>
        <button className="search-button">
          <Search size={18} />
          Tìm chuyến
        </button>
      </div>

      <div className="price-cal">
        {priceDays.map(([label, price, cheap], index) => (
          <button
            key={label}
            className={`cal-day ${index === 1 ? "active" : ""} ${cheap ? "cheap" : ""}`}
            onClick={() => setField("maxPrice", price)}
          >
            <span>{label}</span>
            <strong>{Math.round(price / 1000)}k</strong>
          </button>
        ))}
      </div>
    </section>
  );
}
