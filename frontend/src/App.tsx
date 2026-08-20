import { useEffect, useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Bot, BusFront, CalendarDays, Map, Send, TicketCheck, WifiOff } from "lucide-react";
import { SearchPanel } from "./components/SearchPanel";
import { TripCard } from "./components/TripCard";
import { SeatMapPreview } from "./components/SeatMapPreview";
import { CheckoutPanel } from "./components/CheckoutPanel";
import { PaymentModal } from "./components/PaymentModal";
import { getLocations, getOperators, getTrips } from "./lib/api";
import { fallbackLocations, fallbackOperators, fallbackTrips } from "./data/fallback";
import { useSearchStore } from "./store/searchStore";
import { formatCurrency, formatTime } from "./lib/format";
import type { TripResponse } from "./types";
import { getTicketUnitPrice } from "./data/ticketTypes";

type ActiveTab = "search" | "compare" | "tickets" | "ai";
const PAGE_SIZE = 8;

export default function App() {
  const [activeTab, setActiveTab] = useState<ActiveTab>("search");
  const [resultsPage, setResultsPage] = useState(1);
  const [now, setNow] = useState(() => new Date());
  const search = useSearchStore();
  const locationsQuery = useQuery({ queryKey: ["locations"], queryFn: getLocations });
  const operatorsQuery = useQuery({ queryKey: ["operators"], queryFn: getOperators });
  const tripsQuery = useQuery({ queryKey: ["trips"], queryFn: getTrips });

  const locations = locationsQuery.data?.length ? locationsQuery.data : fallbackLocations;
  const operators = operatorsQuery.data?.length ? operatorsQuery.data : fallbackOperators;
  const trips = tripsQuery.data?.length ? tripsQuery.data : fallbackTrips;
  const usingFallback = locationsQuery.isError || operatorsQuery.isError || tripsQuery.isError;

  const filteredTrips = useMemo(() => {
    return trips
      .filter((trip) => trip.originLocationCode === search.origin)
      .filter((trip) => trip.destinationLocationCode === search.destination)
      .filter((trip) => search.operator === "all" || trip.operatorCode === search.operator)
      .filter((trip) => search.vehicleType === "all" || trip.vehicleTypeCode === search.vehicleType)
      .filter((trip) => Number(trip.basePrice) <= search.maxPrice)
      .sort((a, b) => Number(a.basePrice) - Number(b.basePrice));
  }, [search.destination, search.maxPrice, search.operator, search.origin, search.vehicleType, trips]);

  const selectedTrip = useMemo(() => {
    if (search.selectedTripId) {
      const found = trips.find((t) => (t.tripId && t.tripId === search.selectedTripId) || String(t.id) === search.selectedTripId);
      if (found) return found;
    }
    return filteredTrips[0] ?? trips[0];
  }, [trips, filteredTrips, search.selectedTripId]);
  const selectedUnitPrice = getTicketUnitPrice(selectedTrip?.basePrice, search.selectedTicketTypeId);
  const selectedTotal = selectedUnitPrice * search.selectedSeats.length;
  const heroTone = getHeroTone(now.getHours());
  const heroTime = new Intl.DateTimeFormat("vi-VN", {
    hour: "2-digit",
    minute: "2-digit"
  }).format(now);
  const heroPeriod = getHeroPeriodLabel(now.getHours());
  const totalPages = Math.max(Math.ceil(filteredTrips.length / PAGE_SIZE), 1);
  const currentPage = Math.min(resultsPage, totalPages);
  const paginatedTrips = filteredTrips.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);
  const resultStart = filteredTrips.length ? (currentPage - 1) * PAGE_SIZE + 1 : 0;
  const resultEnd = Math.min(currentPage * PAGE_SIZE, filteredTrips.length);

  useEffect(() => {
    setResultsPage(1);
  }, [search.destination, search.maxPrice, search.operator, search.origin, search.vehicleType]);

  useEffect(() => {
    if (resultsPage > totalPages) {
      setResultsPage(totalPages);
    }
  }, [resultsPage, totalPages]);

  useEffect(() => {
    const timer = window.setInterval(() => setNow(new Date()), 15_000);

    return () => window.clearInterval(timer);
  }, []);

  return (
    <main>
      <header className="site-header">
        <nav className="shell header-row">
          <div className="brand">
            <span className="brand-mark">
              <BusFront size={22} />
            </span>
            <div>
              <strong className="brand-name">TransitHub</strong>
              <span className="brand-tag">Multi-provider bus network</span>
            </div>
          </div>
          <div className="nav-actions">
            <button title="Bản đồ tuyến" aria-label="Bản đồ tuyến">
              <Map size={18} />
            </button>
            <button title="Lịch đi" aria-label="Lịch đi">
              <CalendarDays size={18} />
            </button>
          </div>
        </nav>

        <div className="shell top-tabs">
          {[
            ["search", "Tìm chuyến"],
            ["compare", "So sánh & xếp hạng"],
            ["tickets", "Vé của tôi"],
            ["ai", "Trợ lý AI"]
          ].map(([tab, label], index) => (
            <button
              key={tab}
              className={`top-tab ${activeTab === tab ? "active" : ""}`}
              onClick={() => setActiveTab(tab as ActiveTab)}
            >
              <span>{String(index + 1).padStart(2, "0")}</span>
              {label}
            </button>
          ))}
        </div>
      </header>

      <section className="hero-band">
        <div className="shell hero-grid">
          <div className={`moving-bus-stage full ${heroTone}`} aria-hidden="true">
            <div className="live-clock">
              <span>{heroPeriod}</span>
              <strong>{heroTime}</strong>
            </div>
            <div className="sky-object">
              <i />
            </div>
            <div className="morning-rays" />
            <div className="morning-haze" />
            <div className="cloud cloud-a" />
            <div className="cloud cloud-b" />
            <div className="cloud cloud-c" />
            <div className="cloud cloud-d" />
            <div className="bird-flock">
              <i />
              <i />
              <i />
            </div>
            <div className="star-field">
              <i />
              <i />
              <i />
            </div>
            <div className="city-skyline">
              <i />
              <i />
              <i />
            </div>
            <div className="road-line">
              <i />
              <i />
              <i />
            </div>
            <div className="moving-coach">
              <span className="vn-flag">
                <b />
              </span>
              <div className="coach-windshield" />
              <div className="coach-window row-a" />
              <div className="coach-window row-b" />
              <div className="coach-window row-c" />
              <div className="coach-door" />
              <div className="coach-stripe" />
              <span className="coach-light" />
              <span className="coach-tail-light" />
              <span className="coach-wheel left" />
              <span className="coach-wheel right" />
            </div>
          </div>
        </div>
      </section>

      <section className="shell content-shell">
        <SearchPanel locations={locations} operators={operators} trips={trips} />

        {usingFallback && (
          <div className="offline-note">
            <WifiOff size={17} />
            Backend chưa phản hồi, đang dùng dữ liệu mẫu cục bộ.
          </div>
        )}

        {activeTab === "search" && (
          <div className="workspace">
            <section className="results-pane">
              <div className="results-head">
                <div>
                  <span>{filteredTrips.length} chuyến phù hợp</span>
                  <h2>Kết quả nổi bật</h2>
                  {!!filteredTrips.length && (
                    <p className="page-range">
                      Hiển thị {resultStart}-{resultEnd} trên {filteredTrips.length}
                    </p>
                  )}
                </div>
                <div className="sort-tabs" aria-label="Sắp xếp">
                  <button className="active">Đề xuất</button>
                  <button>Giá thấp nhất</button>
                  <button>Sớm nhất</button>
                </div>
              </div>

              <div className="trip-list">
                {filteredTrips.length ? (
                  paginatedTrips.map((trip, index) => (
                    <TripCard
                      key={trip.tripId || String(trip.id)}
                      trip={trip}
                      index={(currentPage - 1) * PAGE_SIZE + index}
                      operator={operators.find((item) => item.operatorCode === trip.operatorCode)}
                    />
                  ))
                ) : (
                  <div className="empty-state">
                    <BusFront size={32} />
                    <strong>Chưa có chuyến phù hợp</strong>
                    <span>Hãy đổi tuyến, nhà xe hoặc khoảng giá.</span>
                  </div>
                )}
              </div>

              {filteredTrips.length > PAGE_SIZE && (
                <Pagination
                  page={currentPage}
                  totalPages={totalPages}
                  onPageChange={setResultsPage}
                />
              )}
            </section>

            <section className="booking-pane">
              <SeatMapPreview trip={selectedTrip} />
              <CheckoutPanel trip={selectedTrip} />
            </section>
          </div>
        )}

        {activeTab === "compare" && <ComparePanel trips={filteredTrips} />}
        {activeTab === "tickets" && <TicketPanel trip={selectedTrip} total={selectedTotal} />}
        {activeTab === "ai" && <AssistantPanel />}

        {selectedTrip && (
          <div className="sticky-mobile">
            <div>
              <span>{selectedTrip.operatorName} · {formatTime(selectedTrip.departureTime)}</span>
              <strong>{formatCurrency(selectedUnitPrice)}</strong>
            </div>
            <button onClick={() => setActiveTab("search")}>Chọn ghế</button>
          </div>
        )}

        <PaymentModal trip={selectedTrip} />
      </section>
    </main>
  );
}

function getHeroTone(hour: number) {
  if (hour >= 6 && hour < 12) {
    return "morning";
  }

  if (hour >= 12 && hour < 18) {
    return "afternoon";
  }

  return "night";
}

function getHeroPeriodLabel(hour: number) {
  if (hour >= 6 && hour < 12) {
    return "Buổi sáng";
  }

  if (hour >= 12 && hour < 18) {
    return "Buổi chiều";
  }

  return "Buổi tối";
}

function Pagination({
  page,
  totalPages,
  onPageChange
}: {
  page: number;
  totalPages: number;
  onPageChange: (page: number) => void;
}) {
  const pages = Array.from({ length: totalPages }, (_, index) => index + 1);

  return (
    <nav className="pagination" aria-label="Phân trang kết quả">
      <button disabled={page === 1} onClick={() => onPageChange(page - 1)}>
        ← Trước
      </button>
      <div>
        {pages.map((item) => (
          <button
            key={item}
            className={item === page ? "active" : ""}
            aria-current={item === page ? "page" : undefined}
            onClick={() => onPageChange(item)}
          >
            {item}
          </button>
        ))}
      </div>
      <button disabled={page === totalPages} onClick={() => onPageChange(page + 1)}>
        Sau →
      </button>
    </nav>
  );
}

function ComparePanel({ trips }: { trips: TripResponse[] }) {
  const compared = trips.slice(0, 3);

  return (
    <section className="panel-section">
      <span className="section-label">Milestone C2 · Smart ranking engine</span>
      <h2 className="section-heading">So sánh 3 chuyến bạn đã lưu</h2>
      <div className="compare-wrap">
        {compared.map((trip, index) => {
          const score = Math.max(92 - index * 9, 74);
          return (
            <article key={trip.tripId} className={`compare-card ${index === 0 ? "leading" : ""}`}>
              <h3>{trip.operatorName} · {formatTime(trip.departureTime)}</h3>
              <p>{trip.vehicleTypeName} · {formatCurrency(trip.basePrice)}</p>
              <strong className="score-total">{score.toFixed(1)}</strong>
              {[
                ["Giá tiền · 35%", Math.max(88 - index * 8, 58)],
                ["Giờ đi phù hợp · 25%", Math.max(95 - index * 10, 70)],
                ["Khoảng cách điểm đón · 25%", Math.max(97 - index * 7, 75)],
                ["Rating nhà xe · 15%", Math.max(90 - index * 5, 80)]
              ].map(([label, value]) => (
                <div className="score-row" key={label}>
                  <div>
                    <span>{label}</span>
                    <span>{value}</span>
                  </div>
                  <i><b style={{ width: `${value}%` }} /></i>
                </div>
              ))}
            </article>
          );
        })}
      </div>
    </section>
  );
}

function TicketPanel({ trip, total }: { trip: TripResponse | undefined; total: number }) {
  return (
    <section className="panel-section">
      <span className="section-label">Milestone D2 · Booking confirmation</span>
      <h2 className="section-heading">Vé của bạn</h2>
      <article className="boarding-pass">
        <div className="bp-left">
          <span className="bp-status">Đã thanh toán</span>
          <h3>{trip?.originLocationName ?? "TP. Hồ Chí Minh"} → {trip?.destinationLocationName ?? "Đà Lạt"}</h3>
          <div className="bp-grid">
            <div><span>Nhà xe</span><strong>{trip?.operatorName ?? "TransitHub"}</strong></div>
            <div><span>Khởi hành</span><strong>{formatTime(trip?.departureTime)}</strong></div>
            <div><span>Ghế</span><strong>A02, A03</strong></div>
            <div><span>Điểm đón</span><strong>{trip?.stopPoints[0]?.stopName ?? "Bến xe trung tâm"}</strong></div>
            <div><span>Điểm trả</span><strong>{trip?.destinationLocationName ?? "Đà Lạt"}</strong></div>
            <div><span>Tổng tiền</span><strong>{formatCurrency(total || Number(trip?.basePrice ?? 0) * 2)}</strong></div>
          </div>
          <div className="bp-pax">
            <span>Nguyễn Minh Anh</span>
            <span>Trần Khánh Vy</span>
          </div>
        </div>
        <div className="bp-right">
          <TicketCheck size={30} />
          <div className="qr" />
          <strong>TH-8842-KX01</strong>
        </div>
      </article>
    </section>
  );
}

function AssistantPanel() {
  return (
    <section className="panel-section">
      <span className="section-label">Milestone H1 · Spring AI tool calling</span>
      <h2 className="section-heading">Trợ lý du lịch AI</h2>
      <div className="ai-wrap">
        <div className="ai-head">
          <Bot size={18} />
          Trợ lý TransitHub · đang hoạt động
        </div>
        <div className="ai-body">
          <p className="msg user">Tìm giúp mình chuyến giường nằm từ Sài Gòn đi Đà Lạt tối thứ 6, dưới 700k.</p>
          <p className="msg bot">
            <span>TripSearchTool(origin=SGN, dest=DLT, type=SLEEPER, maxPrice=700000)</span>
            Mình tìm được các chuyến phù hợp. Bạn có thể giữ ghế ngay trong 5 phút.
          </p>
          <p className="msg user">Giữ giúp mình 2 ghế tầng dưới.</p>
          <p className="msg bot">
            <span>SeatHoldStatusTool(seats=[B03,B04])</span>
            Đã tạo hold sandbox. Hoàn tất thanh toán trước khi đồng hồ đếm ngược kết thúc nhé.
          </p>
        </div>
        <div className="ai-input">
          <input placeholder="Nhắn cho trợ lý về chuyến đi của bạn..." />
          <button aria-label="Gửi" title="Gửi">
            <Send size={16} />
          </button>
        </div>
      </div>
    </section>
  );
}
