import { useState } from "react";
import { CreditCard, ShieldCheck, X, CheckCircle2, Loader2 } from "lucide-react";
import { createBooking, holdSeats } from "../lib/api";
import { formatCurrency, formatTime } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { BookingResponse, TripResponse } from "../types";

type PaymentModalProps = {
  trip: TripResponse | undefined;
};

export function PaymentModal({ trip }: PaymentModalProps) {
  const { paymentOpen, closePayment, selectedSeats } = useSearchStore();

  const [passengerName, setPassengerName] = useState("Nguyễn Minh Anh");
  const [passengerPhone, setPassengerPhone] = useState("0901234567");
  const [passengerEmail, setPassengerEmail] = useState("minhanh@example.com");

  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [bookingResult, setBookingResult] = useState<BookingResponse | null>(null);

  const unitPrice = trip ? Number(trip.basePrice) : 300000;
  const subtotal = unitPrice * selectedSeats.length;
  const serviceFee = selectedSeats.length ? 12000 : 0;
  const total = subtotal + serviceFee;

  if (!paymentOpen) {
    return null;
  }

  const handleConfirmPayment = async () => {
    if (!trip || selectedSeats.length === 0) return;

    setLoading(true);
    setErrorMsg(null);

    try {
      // 1. Hold Seats Real-time API
      const holdRes = await holdSeats({
        tripId: trip.tripId,
        seatCodes: selectedSeats,
        sessionId: "SESSION-WEB-" + Date.now()
      });

      // 2. Create Core Booking API
      const bookingRes = await createBooking({
        tripId: trip.tripId,
        holdToken: holdRes.holdToken,
        passengerName,
        passengerPhone,
        passengerEmail
      });

      setBookingResult(bookingRes);
    } catch (err: any) {
      setErrorMsg(err.message || "Có lỗi xảy ra trong quá trình giữ chỗ và đặt vé!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label="Thanh toán vé">
      <div className="payment-modal">
        <div className="modal-head">
          <div>
            <span>Payment Core Engine</span>
            <h2>Thanh toán & Đặt vé</h2>
          </div>
          <button aria-label="Đóng" title="Đóng" onClick={() => { setBookingResult(null); closePayment(); }}>
            <X size={18} />
          </button>
        </div>

        {bookingResult ? (
          <div style={{ textAlign: "center", padding: "1.5rem 0" }}>
            <CheckCircle2 size={48} color="#10B981" style={{ margin: "0 auto 1rem" }} />
            <h3 style={{ fontSize: "1.3rem", fontWeight: "700", color: "#10B981", marginBottom: "0.5rem" }}>
              ĐẶT VÉ THÀNH CÔNG!
            </h3>
            <p style={{ fontSize: "0.95rem", color: "var(--text-muted)", marginBottom: "1rem" }}>
              Mã vé duy nhất của bạn: <strong style={{ color: "var(--accent)", fontSize: "1.1rem" }}>{bookingResult.bookingCode}</strong>
            </p>
            <div style={{ background: "rgba(255,255,255,0.05)", borderRadius: "8px", padding: "1rem", textAlign: "left", fontSize: "0.85rem", marginBottom: "1.5rem" }}>
              <div><strong>Hành khách:</strong> {bookingResult.customerName} ({bookingResult.customerPhone})</div>
              <div><strong>Chuyến xe:</strong> {trip?.originLocationName} $\rightarrow$ {trip?.destinationLocationName} ({trip?.operatorName})</div>
              <div><strong>Ghế đã đặt:</strong> {bookingResult.bookedSeats.join(", ")}</div>
              <div><strong>Tổng tiền:</strong> {formatCurrency(bookingResult.totalAmount)}</div>
            </div>
            <button
              className="confirm-payment"
              onClick={() => { setBookingResult(null); closePayment(); }}
              style={{ width: "100%" }}
            >
              Hoàn tất & Đóng
            </button>
          </div>
        ) : (
          <>
            <div className="payment-route">
              <div>
                <span>{trip?.originLocationCode ?? "SGN"}</span>
                <strong>{formatTime(trip?.departureTime)}</strong>
              </div>
              <i />
              <div>
                <span>{trip?.destinationLocationCode ?? "DLT"}</span>
                <strong>{formatTime(trip?.arrivalTime)}</strong>
              </div>
            </div>

            {errorMsg && (
              <div style={{ padding: "0.75rem", borderRadius: "6px", background: "rgba(239, 68, 68, 0.15)", border: "1px solid #EF4444", color: "#FCA5A5", fontSize: "0.85rem", marginBottom: "1rem" }}>
                ⚠️ {errorMsg}
              </div>
            )}

            <div className="payment-grid">
              <label>
                <span>Họ tên hành khách</span>
                <input value={passengerName} onChange={(e) => setPassengerName(e.target.value)} />
              </label>
              <label>
                <span>Số điện thoại</span>
                <input value={passengerPhone} onChange={(e) => setPassengerPhone(e.target.value)} />
              </label>
              <label className="wide">
                <span>Email nhận vé</span>
                <input value={passengerEmail} onChange={(e) => setPassengerEmail(e.target.value)} />
              </label>
            </div>

            <div className="payment-summary">
              <div>
                <span>Nhà xe</span>
                <strong>{trip?.operatorName ?? "Phương Trang"}</strong>
              </div>
              <div>
                <span>Loại xe</span>
                <strong>{trip?.vehicleTypeName ?? "Xe Limousine VIP"}</strong>
              </div>
              <div>
                <span>Ghế chọn</span>
                <strong>{selectedSeats.join(", ") || "Chưa chọn"}</strong>
              </div>
              <div>
                <span>Đơn giá</span>
                <strong>{formatCurrency(unitPrice)}</strong>
              </div>
              <div>
                <span>Phí bảo hiểm & dịch vụ</span>
                <strong>{formatCurrency(serviceFee)}</strong>
              </div>
              <div className="grand-total">
                <span>Tổng thanh toán</span>
                <strong>{formatCurrency(total)}</strong>
              </div>
            </div>

            <button
              className="confirm-payment"
              disabled={!trip || selectedSeats.length === 0 || loading}
              onClick={handleConfirmPayment}
            >
              {loading ? (
                <>
                  <Loader2 size={18} className="animate-spin" />
                  Đang xử lý giữ chỗ & tạo đơn...
                </>
              ) : (
                <>
                  <ShieldCheck size={18} />
                  Xác nhận giữ chỗ & Thanh toán
                </>
              )}
            </button>
          </>
        )}
      </div>
    </div>
  );
}
