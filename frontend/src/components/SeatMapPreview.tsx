import { TimerReset } from "lucide-react";
import { useMemo } from "react";
import { buildMockSeats, getTicketType, getTicketUnitPrice, ticketTypes } from "../data/ticketTypes";
import { formatCurrency } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { SeatState, TripResponse } from "../types";

type SeatMapPreviewProps = {
  trip: TripResponse | undefined;
};

export function SeatMapPreview({ trip }: SeatMapPreviewProps) {
  const {
    selectedSeats,
    selectedTicketTypeId,
    selectTicketType,
    toggleSeat
  } = useSearchStore();
  const selectedType = getTicketType(selectedTicketTypeId);
  const unitPrice = getTicketUnitPrice(trip?.basePrice, selectedTicketTypeId);
  const seats = useMemo(
    () => buildMockSeats(selectedTicketTypeId, selectedSeats),
    [selectedSeats, selectedTicketTypeId]
  );

  return (
    <aside className="side-card">
      <div className="side-head">
        <span>Seat map</span>
        <strong>
          <TimerReset size={16} />
          04:58
        </strong>
      </div>
      <h2>{trip?.operatorName ?? "Chọn chuyến"}</h2>

      <div className="ticket-type-list">
        {ticketTypes.map((type) => (
          <button
            key={type.id}
            className={type.id === selectedTicketTypeId ? "active" : ""}
            onClick={() => selectTicketType(type.id)}
          >
            <span>
              <strong>{type.name}</strong>
              <em>{type.subtitle}</em>
            </span>
            <b>{type.priceOffset ? `+${formatCurrency(type.priceOffset)}` : "Giá gốc"}</b>
          </button>
        ))}
      </div>

      <div className="seat-map-title">
        <span>{selectedType.name} · {selectedSeats.length} ghế đang chọn</span>
        <strong>{formatCurrency(unitPrice)}/ghế</strong>
      </div>

      <div className="seat-grid">
        {seats.map((seat) => (
          <button
            key={seat.code}
            className={`seat ${seatClass(seat.state)}`}
            aria-label={`Ghế ${seat.code}`}
            title={`Ghế ${seat.code}`}
            disabled={seat.state === "booked" || seat.state === "held"}
            onClick={() => toggleSeat(seat.code)}
          >
            {seat.code}
          </button>
        ))}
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

function seatClass(state: SeatState) {
  return state === "available" ? "avail" : state;
}
