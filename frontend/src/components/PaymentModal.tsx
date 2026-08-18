import { CreditCard, ShieldCheck, X } from "lucide-react";
import { getTicketType, getTicketUnitPrice } from "../data/ticketTypes";
import { formatCurrency, formatTime } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { TripResponse } from "../types";

type PaymentModalProps = {
  trip: TripResponse | undefined;
};

export function PaymentModal({ trip }: PaymentModalProps) {
  const {
    paymentOpen,
    closePayment,
    selectedSeats,
    selectedTicketTypeId
  } = useSearchStore();
  const ticketType = getTicketType(selectedTicketTypeId);
  const unitPrice = getTicketUnitPrice(trip?.basePrice, selectedTicketTypeId);
  const subtotal = unitPrice * selectedSeats.length;
  const serviceFee = selectedSeats.length ? 12000 : 0;
  const total = subtotal + serviceFee;

  if (!paymentOpen) {
    return null;
  }

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label="Thanh toán vé">
      <div className="payment-modal">
        <div className="modal-head">
          <div>
            <span>Payment sandbox</span>
            <h2>Thanh toán giữ chỗ</h2>
          </div>
          <button aria-label="Đóng" title="Đóng" onClick={closePayment}>
            <X size={18} />
          </button>
        </div>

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

        <div className="payment-grid">
          <label>
            <span>Họ tên</span>
            <input defaultValue="Nguyễn Minh Anh" />
          </label>
          <label>
            <span>Số điện thoại</span>
            <input defaultValue="090 123 4567" />
          </label>
          <label className="wide">
            <span>Email nhận vé</span>
            <input defaultValue="minhanh@example.com" />
          </label>
        </div>

        <div className="payment-summary">
          <div>
            <span>Nhà xe</span>
            <strong>{trip?.operatorName ?? "TransitHub"}</strong>
          </div>
          <div>
            <span>Loại vé</span>
            <strong>{ticketType.name}</strong>
          </div>
          <div>
            <span>Ghế</span>
            <strong>{selectedSeats.join(", ") || "Chưa chọn"}</strong>
          </div>
          <div>
            <span>Đơn giá</span>
            <strong>{formatCurrency(unitPrice)}</strong>
          </div>
          <div>
            <span>Phí dịch vụ</span>
            <strong>{formatCurrency(serviceFee)}</strong>
          </div>
          <div className="grand-total">
            <span>Tổng thanh toán</span>
            <strong>{formatCurrency(total)}</strong>
          </div>
        </div>

        <div className="payment-methods">
          <button className="active">
            <CreditCard size={17} />
            VNPay sandbox
          </button>
          <button>Momo test</button>
          <button>Thẻ nội địa</button>
        </div>

        <button className="confirm-payment" disabled={!trip || selectedSeats.length === 0}>
          <ShieldCheck size={18} />
          Xác nhận thanh toán thử
        </button>
      </div>
    </div>
  );
}
