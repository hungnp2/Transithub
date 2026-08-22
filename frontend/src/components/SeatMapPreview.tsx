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

  // Ticking countdown timer effect - ONLY runs when user has selected at least 1 seat
  useEffect(() => {
    if (selectedSeats.length === 0) {
      setSecondsLeft(600);
      return;
    }

    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          return 600; // Reset to 10 minutes when expired
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [selectedSeats.length]);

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

  // Natural numeric sorting for seats: A1, A2, A3, ..., A10, A11, A12 (not A1, A10, A11, A2)
  const sortedSeats = [...rawSeats].sort((a, b) =>
    a.seatCode.localeCompare(b.seatCode, undefined, { numeric: true, sensitivity: "base" })
  );

  if (!trip) {
    return (
      <aside className="side-card" style={{ padding: "2.5rem 1.5rem", textAlign: "center", color: "var(--text-muted)" }}>
        <BusFront size={36} style={{ margin: "0 auto 12px", opacity: 0.5, display: "block" }} />
        <h3 style={{ fontSize: "1.05rem", color: "var(--ink)", marginBottom: "6px", fontWeight: "600" }}>Chưa chọn chuyến xe</h3>
        <p style={{ fontSize: "0.85rem", margin: 0 }}>Vui lòng chọn một chuyến xe có sẵn trong cơ sở dữ liệu để xem sơ đồ ghế.</p>
      </aside>
    );
  }

  const basePrice = Number(trip.basePrice || 300000);
  const unitPrice = basePrice;

  // Separate seats into Floor A (Tầng dưới) and Floor B (Tầng trên) for 2-story buses
  const floorA = sortedSeats.filter((s) => s.seatCode.startsWith("A"));
  const floorB = sortedSeats.filter((s) => s.seatCode.startsWith("B"));

  return (
    <aside className="side-card">
      <div className="side-head">
        <span>Sơ đồ ghế {totalSeats} chỗ</span>
        <strong style={{ color: selectedSeats.length === 0 ? "var(--text-muted)" : secondsLeft < 120 ? "#EF4444" : "#10B981" }}>
          <TimerReset size={16} />
          {selectedSeats.length === 0 ? "10:00" : formatTimer(secondsLeft)}
        </strong>
      </div>


      <div style={{ marginBottom: "1rem" }}>
        <h2 style={{ fontSize: "1.2rem", fontWeight: "600", marginBottom: "0.25rem" }}>
          {trip.operatorName ?? "Chọn chuyến xe"}
        </h2>
        <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", display: "flex", alignItems: "center", gap: "0.5rem" }}>
          <BusFront size={14} />
          <span>{trip.vehicleTypeName ?? "Xe Limousine VIP"} ({totalSeats} chỗ)</span>
          <span>•</span>
          <strong>{formatCurrency(unitPrice)}/ghế</strong>
        </div>
      </div>

      <div className="seat-map-title">
        <span>
          {selectedSeats.length}/3 ghế đang chọn ({selectedSeats.join(", ") || "Chưa chọn"})
        </span>
        <button
          onClick={() => seatMapQuery.refetch()}
          style={{ background: "none", border: "none", color: "var(--accent)", cursor: "pointer", display: "flex", alignItems: "center", gap: "0.25rem", fontSize: "0.8rem" }}
          title="Tải lại sơ đồ ghế"
        >
          <RefreshCw size={13} className={seatMapQuery.isFetching ? "animate-spin" : ""} />
          Làm mới
        </button>
      </div>

      {selectedSeats.length >= 3 && (
        <div style={{ fontSize: "11.5px", color: "#b45309", background: "#fef3c7", padding: "4px 8px", borderRadius: "6px", marginBottom: "10px", textAlign: "center" }}>
          ⚠️ Đã đạt tối đa 3 ghế cho mỗi lần giữ chỗ
        </div>
      )}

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
            <Layers size={13} /> SÀN XE (XE GHẾ NGỒI) - {sortedSeats.length} GHẾ
          </div>
          <div className="seat-grid">
            {sortedSeats.map((seat) => renderSeatButton(seat, selectedSeats, toggleSeat))}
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
  const isOccupied = seat.status === "BOOKED" || seat.status === "HELD";
  const isSelected = !isOccupied && selectedSeats.includes(seat.seatCode);
  const isMaxReached = selectedSeats.length >= 3 && !isSelected;

  let stateClass = "avail";
  if (seat.status === "BOOKED") {
    stateClass = "booked";
  } else if (seat.status === "HELD") {
    stateClass = "held";
  } else if (isSelected) {
    stateClass = "selected";
  }

  return (
    <button
      key={seat.seatCode}
      className={`seat ${stateClass}`}
      aria-label={`Ghế ${seat.seatCode}`}
      title={
        seat.status === "BOOKED"
          ? `Ghế ${seat.seatCode} (Đã đặt)`
          : seat.status === "HELD"
          ? `Ghế ${seat.seatCode} (Đang giữ)`
          : isSelected
          ? `Ghế ${seat.seatCode} (Bạn đang chọn)`
          : isMaxReached
          ? `Ghế ${seat.seatCode} (Tối đa 3 ghế/lần đặt)`
          : `Ghế ${seat.seatCode} (Còn trống)`
      }
      disabled={isOccupied || isMaxReached}
      onClick={() => toggleSeat(seat.seatCode)}
    >
      {seat.seatCode}
    </button>
  );
}
