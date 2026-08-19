import { CreditCard, Luggage, Star, UserRound } from "lucide-react";
import { formatCurrency } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { TripResponse } from "../types";

type CheckoutPanelProps = {
  trip: TripResponse | undefined;
};

export function CheckoutPanel({ trip }: CheckoutPanelProps) {
  const { selectedSeats, openPayment } = useSearchStore();
  const unitPrice = trip ? Number(trip.basePrice) : 300000;
  const total = unitPrice * selectedSeats.length;

  return (
    <aside className="side-card mini">
      <div className="side-head">
        <span>Checkout</span>
        <CreditCard size={22} />
      </div>
      <h2>Tạm tính vé</h2>

      <div className="passenger-card">
        <UserRound size={18} />
        <div>
          <strong>Nguyễn Minh Anh</strong>
          <span>minhanh@example.com</span>
        </div>
      </div>

      <div className="fare-lines">
        <div>
          <span>Nhà xe</span>
          <strong>{trip?.operatorName ?? "Phương Trang"}</strong>
        </div>
        <div>
          <span>Loại xe</span>
          <strong>{trip?.vehicleTypeName ?? "Xe Limousine VIP"}</strong>
        </div>
        <div>
          <span>Đơn giá</span>
          <strong>{formatCurrency(unitPrice)}</strong>
        </div>
        <div>
          <span>Ghế chọn ({selectedSeats.length})</span>
          <strong>{selectedSeats.join(", ") || "Chưa chọn"}</strong>
        </div>
        <div>
          <span>Hành lý</span>
          <strong>
            <Luggage size={15} />
            20kg hành lý xách tay
          </strong>
        </div>
      </div>

      <div className="total-row">
        <span>Tổng cộng</span>
        <strong>{formatCurrency(total)}</strong>
      </div>

      <button className="pay-button" disabled={!trip || selectedSeats.length === 0} onClick={openPayment}>
        Tiếp tục giữ chỗ & thanh toán
      </button>

      <div className="review-block">
        <span>Khách vừa đánh giá</span>
        <div>
          <strong>Minh Trang</strong>
          <em>
            <Star size={13} fill="currentColor" />
            <Star size={13} fill="currentColor" />
            <Star size={13} fill="currentColor" />
            <Star size={13} fill="currentColor" />
            <Star size={13} fill="currentColor" />
          </em>
        </div>
        <p>Xe đúng giờ, ghế êm, tài xế chạy cẩn thận. Đặt vé trực tiếp rất tiện lợi.</p>
      </div>
    </aside>
  );
}
