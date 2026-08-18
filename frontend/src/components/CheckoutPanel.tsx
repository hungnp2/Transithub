import { CreditCard, Luggage, Star, UserRound } from "lucide-react";
import { getTicketType, getTicketUnitPrice } from "../data/ticketTypes";
import { formatCurrency } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { TripResponse } from "../types";

type CheckoutPanelProps = {
  trip: TripResponse | undefined;
};

export function CheckoutPanel({ trip }: CheckoutPanelProps) {
  const { selectedSeats, selectedTicketTypeId, openPayment } = useSearchStore();
  const ticketType = getTicketType(selectedTicketTypeId);
  const unitPrice = getTicketUnitPrice(trip?.basePrice, selectedTicketTypeId);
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
          <span>Loại vé</span>
          <strong>{ticketType.name}</strong>
        </div>
        <div>
          <span>Đơn giá</span>
          <strong>{formatCurrency(unitPrice)}</strong>
        </div>
        <div>
          <span>Ghế</span>
          <strong>{selectedSeats.join(", ") || "Chưa chọn"}</strong>
        </div>
        <div>
          <span>Hành lý</span>
          <strong>
            <Luggage size={15} />
            20kg
          </strong>
        </div>
        <div>
          <span>Sandbox</span>
          <strong>VNPay</strong>
        </div>
      </div>

      <div className="total-row">
        <span>Tổng</span>
        <strong>{formatCurrency(total)}</strong>
      </div>

      <button className="pay-button" disabled={!trip || selectedSeats.length === 0} onClick={openPayment}>
        Tiếp tục thanh toán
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
        <p>Xe đúng giờ, ghế êm, tài xế chạy cẩn thận. Sẽ đặt lại lần sau.</p>
      </div>
    </aside>
  );
}
