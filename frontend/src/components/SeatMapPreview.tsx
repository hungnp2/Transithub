import { useEffect, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { BusFront, TimerReset, RefreshCw, Layers } from "lucide-react";
import { getSeatMap } from "../lib/api";
import { formatCurrency } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { SeatResponse, TripResponse } from "../types";

type SeatMapPreviewProps = {
  trip: TripResponse | undefined;
};

export function SeatMapPreview({ trip }: SeatMapPreviewProps) {
  const { selectedSeats, toggleSeat } = useSearchStore();
  const [secondsLeft, setSecondsLeft] = useState(600); // 10 minutes countdown (600 seconds)

  const tripKey = trip?.tripId || (trip?.id ? String(trip.id) : "");

  const seatMapQuery = useQuery({
    queryKey: ["seatMap", tripKey],
    queryFn: () => getSeatMap(tripKey),
    enabled: !!tripKey,
    refetchInterval: 10_000 // Auto refresh seat map every 10s
  });

  // Ticking countdown timer effect
  useEffect(() => {
    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          return 600; // Reset to 10 minutes when expired
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  // Format seconds to MM:SS
  const formatTimer = (totalSeconds: number) => {
    const mins = Math.floor(totalSeconds / 60);
    const secs = totalSeconds % 60;
    return `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
  };

  const totalSeats = trip?.totalSeats ?? 34;
  const halfSeats = Math.ceil(totalSeats / 2);

  // Check if bus is 2-story (Giường nằm, Limousine, Cabin) vs 1-floor (Ghế ngồi)
  const isTwoStoryBus =
    trip?.vehicleTypeCode === "SLEEPER" ||
    trip?.vehicleTypeCode === "LIMOUSINE" ||
    trip?.vehicleTypeCode === "CABIN" ||
    (trip?.vehicleTypeName && (
      trip.vehicleTypeName.toLowerCase().includes("giường") ||
      trip.vehicleTypeName.toLowerCase().includes("limousine") ||
      trip.vehicleTypeName.toLowerCase().includes("cabin")
    ));

  // Generate dynamic seat list matching totalSeats if backendSeats is empty
  const rawSeats: SeatResponse[] = (seatMapQuery.data && seatMapQuery.data.length > 0)
    ? seatMapQuery.data
    : Array.from({ length: totalSeats }, (_, i) => {
        if (isTwoStoryBus) {
          const isFloorA = i < halfSeats;
          const code = isFloorA ? `A${i + 1}` : `B${i - halfSeats + 1}`;
          return { id: i + 1, seatCode: code, status: "AVAILABLE", version: 0 };
        } else {
          return { id: i + 1, seatCode: `A${i + 1}`, status: "AVAILABLE", version: 0 };
        }
      });

  // Separate seats into Floor A (Tầng dưới) and Floor B (Tầng trên) for 2-story buses
  const floorA = rawSeats.filter((s) => s.seatCode.startsWith("A"));
  const floorB = rawSeats.filter((s) => s.seatCode.startsWith("B"));

  const basePrice = trip ? Number(trip.basePrice) : 300000;
  const unitPrice = basePrice;

  return (
    <aside className="side-card">
      <div className="side-head">
        <span>Sơ đồ ghế {totalSeats} chỗ</span>
        <strong style={{ color: secondsLeft < 120 ? "#EF4444" : "inherit" }}>
          <TimerReset size={16} />
          {formatTimer(secondsLeft)}
        </strong>
      </div>

      <div style={{ marginBottom: "1rem" }}>
        <h2 style={{ fontSize: "1.2rem", fontWeight: "600", marginBottom: "0.25rem" }}>
          {trip?.operatorName ?? "Chọn chuyến xe"}
        </h2>
        <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", display: "flex", alignItems: "center", gap: "0.5rem" }}>
          <BusFront size={14} />
          <span>{trip?.vehicleTypeName ?? "Xe Limousine VIP"} ({totalSeats} chỗ)</span>
          <span>•</span>
          <strong>{formatCurrency(unitPrice)}/ghế</strong>
        </div>
      </div>

      <div className="seat-map-title">
        <span>{selectedSeats.length} ghế đang chọn ({selectedSeats.join(", ") || "Chưa chọn"})</span>
        <button
          onClick={() => seatMapQuery.refetch()}
          style={{ background: "none", border: "none", color: "var(--accent)", cursor: "pointer", display: "flex", alignItems: "center", gap: "0.25rem", fontSize: "0.8rem" }}
          title="Tải lại sơ đồ ghế"
        >
          <RefreshCw size={13} className={seatMapQuery.isFetching ? "animate-spin" : ""} />
          Làm mới
        </button>
      </div>

      {isTwoStoryBus && floorB.length > 0 ? (
        <>
          {/* Xe 2 Tầng: Tầng dưới / Dãy A */}
          <div style={{ marginBottom: "1rem" }}>
            <div style={{ fontSize: "0.8rem", fontWeight: "600", color: "var(--accent)", marginBottom: "0.5rem", display: "flex", alignItems: "center", gap: "0.35rem" }}>
              <Layers size={13} /> TẦNG DƯỚI (DÃY A) - {floorA.length} GHẾ
            </div>
            <div className="seat-grid">
              {floorA.map((seat) => renderSeatButton(seat, selectedSeats, toggleSeat))}
            </div>
          </div>

          {/* Xe 2 Tầng: Tầng trên / Dãy B */}
          <div style={{ marginBottom: "1rem" }}>
            <div style={{ fontSize: "0.8rem", fontWeight: "600", color: "#EC4899", marginBottom: "0.5rem", display: "flex", alignItems: "center", gap: "0.35rem" }}>
              <Layers size={13} /> TẦNG TRÊN (DÃY B) - {floorB.length} GHẾ
            </div>
            <div className="seat-grid">
              {floorB.map((seat) => renderSeatButton(seat, selectedSeats, toggleSeat))}
            </div>
          </div>
        </>
      ) : (
        /* Xe 1 Tầng (Xe Ghế Ngồi) */
        <div style={{ marginBottom: "1rem" }}>
          <div style={{ fontSize: "0.8rem", fontWeight: "600", color: "var(--accent)", marginBottom: "0.5rem", display: "flex", alignItems: "center", gap: "0.35rem" }}>
            <Layers size={13} /> SÀN XE (XE GHẾ NGỒI) - {rawSeats.length} GHẾ
          </div>
          <div className="seat-grid">
            {rawSeats.map((seat) => renderSeatButton(seat, selectedSeats, toggleSeat))}
          </div>
        </div>
      )}

      <div className="legend">
        <span><i className="avail" /> Còn trống</span>
        <span><i className="held" /> Đang giữ</span>
        <span><i className="selected" /> Bạn chọn</span>
        <span><i className="booked" /> Đã đặt</span>
      </div>
    </aside>
  );
}

function renderSeatButton(
  seat: SeatResponse,
  selectedSeats: string[],
  toggleSeat: (code: string) => void
) {
  const isSelected = selectedSeats.includes(seat.seatCode);
  const isOccupied = seat.status === "BOOKED" || seat.status === "HELD";
  let stateClass = "avail";
  if (seat.status === "BOOKED") stateClass = "booked";
  else if (seat.status === "HELD") stateClass = "held";
  if (isSelected) stateClass = "selected";

  return (
    <button
      key={seat.seatCode}
      className={`seat ${stateClass}`}
      aria-label={`Ghế ${seat.seatCode}`}
      title={`Ghế ${seat.seatCode} (${seat.status})`}
      disabled={isOccupied}
      onClick={() => toggleSeat(seat.seatCode)}
    >
      {seat.seatCode}
    </button>
  );
}
