import { useQuery } from "@tanstack/react-query";
import { BusFront, TimerReset, RefreshCw } from "lucide-react";
import { getSeatMap } from "../lib/api";
import { formatCurrency } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { SeatResponse, TripResponse } from "../types";

type SeatMapPreviewProps = {
  trip: TripResponse | undefined;
};

export function SeatMapPreview({ trip }: SeatMapPreviewProps) {
  const { selectedSeats, toggleSeat } = useSearchStore();

  const seatMapQuery = useQuery({
    queryKey: ["seatMap", trip?.tripId],
    queryFn: () => getSeatMap(trip!.tripId),
    enabled: !!trip?.tripId,
    refetchInterval: 10_000 // Auto refresh seat map every 10s
  });

  const backendSeats: SeatResponse[] = seatMapQuery.data ?? [];
  const basePrice = trip ? Number(trip.basePrice) : 300000;
  const unitPrice = basePrice;
  const totalPrice = unitPrice * selectedSeats.length;

  // Fallback 24 seats if backend is loading or empty
  const defaultSeatCodes = Array.from({ length: 24 }, (_, i) => {
    const row = i < 12 ? "A" : "B";
    const num = (i % 12) + 1;
    return `${row}${num}`;
  });

  return (
    <aside className="side-card">
      <div className="side-head">
        <span>Sơ đồ ghế thời gian thực</span>
        <strong>
          <TimerReset size={16} />
          10:00
        </strong>
      </div>

      <div style={{ marginBottom: "1rem" }}>
        <h2 style={{ fontSize: "1.2rem", fontWeight: "600", marginBottom: "0.25rem" }}>
          {trip?.operatorName ?? "Chọn chuyến xe"}
        </h2>
        <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", display: "flex", alignItems: "center", gap: "0.5rem" }}>
          <BusFront size={14} />
          <span>{trip?.vehicleTypeName ?? "Xe Limousine VIP"}</span>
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

      <div className="seat-grid">
        {backendSeats.length > 0
          ? backendSeats.map((seat) => {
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
            })
          : defaultSeatCodes.map((code) => {
              const isSelected = selectedSeats.includes(code);
              return (
                <button
                  key={code}
                  className={`seat ${isSelected ? "selected" : "avail"}`}
                  aria-label={`Ghế ${code}`}
                  title={`Ghế ${code}`}
                  onClick={() => toggleSeat(code)}
                >
                  {code}
                </button>
              );
            })}
      </div>

      <div className="legend">
        <span><i className="avail" /> Còn trống</span>
        <span><i className="held" /> Đang giữ</span>
        <span><i className="selected" /> Bạn chọn</span>
        <span><i className="booked" /> Đã đặt</span>
      </div>
    </aside>
  );
}
