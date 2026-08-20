import { Armchair, Bell, CalendarDays, Droplets, MapPinned, PlugZap, Star, Ticket, Wifi } from "lucide-react";
import { formatCurrency, formatDate, formatTime, durationLabel } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { TransportOperator, TripResponse } from "../types";

type TripCardProps = {
  trip: TripResponse;
  operator?: TransportOperator;
  index: number;
};

export function TripCard({ trip, operator, index }: TripCardProps) {
  const { selectedTripId, selectTrip } = useSearchStore();
  const tripKey = trip.tripId || String(trip.id);
  const selected = selectedTripId === tripKey;
  const pickup = trip.stopPoints.find((point) => point.stopType === "PICKUP");
  const score = Math.max(91 - index * 4, 78);
  const availableSeats = Math.max((trip.totalSeats ?? 36) - 11 - index * 3, 2);

  return (
    <article className={`trip-card ticket ${selected ? "selected" : ""}`}>
      <div className="ticket-main">
        <div className="operator-row">
          <span className="operator-logo">{operatorInitials(trip.operatorName)}</span>
          <div>
            <h3>{trip.operatorName ?? "Nhà xe đối tác"}</h3>
            <p>{trip.vehicleTypeName ?? "Xe khách cao cấp"} · {trip.totalSeats ?? 36} chỗ</p>
          </div>
          <div className="trust-cluster">
            <span className="rating">
              <Star size={13} fill="currentColor" />
              {Number(operator?.rating ?? 4.5).toFixed(1)}
            </span>
            {index === 0 && <span className="eco">-38% CO2</span>}
            <span className="fresh">Fresh</span>
            {index === 0 && <span className="recommended">Recommended</span>}
          </div>
        </div>

        <div className="timeline">
          <div className="time-block">
            <strong>{formatTime(trip.departureTime)}</strong>
            <span>{trip.originLocationName}</span>
          </div>
          <div className="route-line">
            <em>{durationLabel(trip.departureTime, trip.arrivalTime)} · {index === 1 ? "1 điểm dừng" : "0 điểm dừng"}</em>
            <span />
          </div>
          <div className="time-block align-right">
            <strong>{formatTime(trip.arrivalTime)}</strong>
            <span>{trip.destinationLocationName}</span>
          </div>
        </div>

        <div className="trip-meta">
          <span>
            <CalendarDays size={15} />
            {formatDate(trip.departureTime)}
          </span>
          <span>
            <MapPinned size={15} />
            {pickup?.stopName ?? "Điểm đón trung tâm"}
          </span>
          <span>
            <Armchair size={15} />
            {availableSeats} ghế trống
          </span>
          <span>{score} điểm phù hợp</span>
        </div>

        <div className="amenities">
          <span title="Wifi"><Wifi size={14} /></span>
          <span title="Ổ cắm"><PlugZap size={14} /></span>
          <span title="Nước uống"><Droplets size={14} /></span>
        </div>

        <div className="trust-strip">
          <i />
          {14 + index * 3} người đang xem · đã bán {6 - Math.min(index, 4)} vé trong 1 giờ qua
        </div>
      </div>

      <div className="ticket-side">
        <strong>{formatCurrency(trip.basePrice)}</strong>
        <span>mỗi ghế</span>
        <button onClick={() => selectTrip(tripKey)}>
          <Ticket size={16} />
          {selected ? "Đang chọn" : "Chọn ghế"}
        </button>
        <small>
          <Bell size={12} />
          Theo dõi giá
        </small>
      </div>
    </article>
  );
}

function operatorInitials(name: string | null | undefined) {
  return (name ?? "TH")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0])
    .join("")
    .toUpperCase();
}
