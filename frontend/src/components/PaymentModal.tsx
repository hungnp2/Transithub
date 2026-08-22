import { useState } from "react";
import {
  CreditCard,
  ShieldCheck,
  X,
  CheckCircle2,
  Loader2,
  ExternalLink,
  Mail,
  Sparkles,
  QrCode,
  Smartphone,
  TicketCheck,
  AlertCircle,
  Building2,
  Lock,
  KeyRound,
  ArrowLeft,
  Info,
  XCircle
} from "lucide-react";
import {
  createBooking,
  holdSeats,
  initiatePayment,
  triggerPaymentWebhook,
  resendConfirmationEmail,
  getTicketPreviewUrl
} from "../lib/api";
import { formatCurrency, formatTime } from "../lib/format";
import { useSearchStore } from "../store/searchStore";
import type { BookingResponse, TripResponse } from "../types";

type PaymentModalProps = {
  trip: TripResponse | undefined;
  onViewTickets?: () => void;
};

type PaymentStep = "PASSENGER_INFO" | "VNPAY_CARD_FORM" | "VNPAY_OTP_FORM" | "VNPAY_QR_SCAN" | "SUCCESS";

const BANKS = [
  { code: "NCB", name: "Ngân hàng Quốc Dân", cardNo: "9704198526191432152" },
  { code: "VIETCOMBANK", name: "Vietcombank", cardNo: "9704366812345678" },
  { code: "TECHCOMBANK", name: "Techcombank", cardNo: "9704078812345678" },
  { code: "MBBANK", name: "MB Bank Quân Đội", cardNo: "9704229912345678" },
  { code: "BIDV", name: "BIDV", cardNo: "9704180012345678" }
];

export function PaymentModal({ trip, onViewTickets }: PaymentModalProps) {
  const { selectedSeats, paymentOpen, closePayment, setLatestBookingCode } = useSearchStore();
  const [step, setStep] = useState<PaymentStep>("PASSENGER_INFO");
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [bookingResult, setBookingResult] = useState<BookingResponse | null>(null);
  const [emailStatus, setEmailStatus] = useState<string | null>(null);

  // Form Thông tin khách
  const [passengerName, setPassengerName] = useState("Nguyễn Văn A");
  const [passengerPhone, setPassengerPhone] = useState("0901234567");
  const [passengerEmail, setPassengerEmail] = useState("hungnguyen23072004@gmail.com");
  const [selectedProvider, setSelectedProvider] = useState<"VNPAY" | "VNPAY_QR" | "MOMO">("VNPAY");

  // Form Cổng VNPAY Sandbox
  const [selectedBank, setSelectedBank] = useState("NCB");
  const [cardNumber, setCardNumber] = useState("9704198526191432152");
  const [cardHolder, setCardHolder] = useState("NGUYEN VAN A");
  const [cardExpiry, setCardExpiry] = useState("07/15");
  const [otpCode, setOtpCode] = useState("123456");

  const basePrice = trip ? Number(trip.basePrice) : 300000;
  const unitPrice = basePrice;
  const subtotal = unitPrice * selectedSeats.length;
  const serviceFee = selectedSeats.length ? 12000 : 0;
  const total = subtotal + serviceFee;

  if (!paymentOpen) {
    return null;
  }

  const handleClose = () => {
    setBookingResult(null);
    setErrorMsg(null);
    setEmailStatus(null);
    setStep("PASSENGER_INFO");
    closePayment();
  };

  const handleCancelPayment = () => {
    setBookingResult(null);
    setErrorMsg(null);
    setEmailStatus(null);
    setStep("PASSENGER_INFO");
    useSearchStore.getState().setField("selectedSeats", []);
    closePayment();
  };

  const handleBankChange = (bankCode: string) => {
    setSelectedBank(bankCode);
    const found = BANKS.find((b) => b.code === bankCode);
    if (found) {
      setCardNumber(found.cardNo);
    }
  };

  // Bước 1 -> Bước 2: Chuyển sang Cổng VNPAY / Gateway tương ứng
  const handleProceedToGateway = () => {
    if (!passengerName.trim() || !passengerPhone.trim() || !passengerEmail.trim()) {
      setErrorMsg("Vui lòng điền đầy đủ Họ tên, Số điện thoại và Email!");
      return;
    }
    setErrorMsg(null);

    if (selectedProvider === "VNPAY_QR") {
      setStep("VNPAY_QR_SCAN");
    } else {
      setStep("VNPAY_CARD_FORM");
    }
  };

  // Thực hiện toàn bộ quy trình: Hold -> Booking -> Payment -> Webhook -> Auto Email
  const handleCompletePayment = async () => {
    if (!trip || selectedSeats.length === 0) return;

    setLoading(true);
    setErrorMsg(null);
    setEmailStatus(null);

    try {
      // 1. Giữ chỗ thời gian thực
      const holdRes = await holdSeats({
        tripId: trip.tripId,
        seatCodes: selectedSeats,
        sessionId: "SESSION-WEB-" + Date.now()
      });

      // 2. Tạo đơn đặt vé chính thức
      const bookingRes = await createBooking({
        tripId: trip.tripId,
        holdToken: holdRes.holdToken,
        passengerName,
        passengerPhone,
        passengerEmail
      });

      // 3. Khởi tạo thanh toán
      const providerKey = selectedProvider === "VNPAY_QR" ? "VNPAY" : selectedProvider;
      const paymentRes = await initiatePayment({
        bookingCode: bookingRes.bookingCode,
        provider: providerKey,
        returnUrl: window.location.origin
      });

      // 4. Xác nhận thanh toán thành công (Webhook kích hoạt tự động cập nhật PAID & gửi email E-ticket)
      await triggerPaymentWebhook({
        provider: paymentRes.provider,
        providerTxnId: paymentRes.providerTxnId || `${paymentRes.provider}-TXN-${Date.now()}`,
        idempotencyKey: paymentRes.idempotencyKey,
        bookingCode: bookingRes.bookingCode,
        amount: total,
        status: "SUCCESS",
        signature: "frontend_signature"
      });

      setBookingResult(bookingRes);
      setLatestBookingCode(bookingRes.bookingCode);
      useSearchStore.getState().setField("selectedSeats", []);
      setEmailStatus(`✓ Vé điện tử HTML đã được gửi tự động đến ${passengerEmail}`);
      setStep("SUCCESS");
    } catch (err: any) {
      setErrorMsg(err.message || "Có lỗi xảy ra trong quá trình thanh toán, vui lòng thử lại!");
    } finally {
      setLoading(false);
    }
  };

  const handleResendEmail = async () => {
    if (!bookingResult) return;
    try {
      const res = await resendConfirmationEmail(bookingResult.bookingCode);
      setEmailStatus("✓ " + res.message);
    } catch (err: any) {
      setEmailStatus("⚠️ Lỗi gửi mail: " + err.message);
    }
  };

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label="Thanh toán vé">
      <div className="payment-modal">
        {/* MODAL HEADER */}
        <div className="modal-head">
          <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
            {(step === "VNPAY_CARD_FORM" || step === "VNPAY_OTP_FORM" || step === "VNPAY_QR_SCAN") && (
              <button
                type="button"
                onClick={() => setStep("PASSENGER_INFO")}
                style={{ background: "none", border: "none", cursor: "pointer", color: "inherit", padding: "4px" }}
                title="Quay lại"
              >
                <ArrowLeft size={18} />
              </button>
            )}
            <div>
              <span>
                {step === "SUCCESS"
                  ? "TransitHub E-Ticket"
                  : step === "VNPAY_CARD_FORM" || step === "VNPAY_OTP_FORM" || step === "VNPAY_QR_SCAN"
                  ? "Cổng thanh toán Sandbox VNPAY"
                  : "TransitHub Secure Checkout"}
              </span>
              <h2>
                {step === "SUCCESS"
                  ? "Đặt vé & Thanh toán thành công!"
                  : step === "VNPAY_CARD_FORM"
                  ? "Nhập thông tin thẻ ATM / Tài khoản"
                  : step === "VNPAY_OTP_FORM"
                  ? "Xác thực mã OTP / PIN"
                  : step === "VNPAY_QR_SCAN"
                  ? "Quét mã VNPAY-QR"
                  : "Thanh toán & Đặt vé"}
              </h2>
            </div>
          </div>
          <button aria-label="Đóng" title="Đóng" onClick={handleClose}>
            <X size={18} />
          </button>
        </div>

        {errorMsg && (
          <div
            style={{
              margin: "16px 24px 0",
              padding: "12px 16px",
              borderRadius: "10px",
              background: "#fef2f2",
              border: "1px solid #fecaca",
              color: "#dc2626",
              fontSize: "14px",
              display: "flex",
              alignItems: "center",
              gap: "8px"
            }}
          >
            <AlertCircle size={18} />
            <span>{errorMsg}</span>
          </div>
        )}

        {/* STEP 1: THÔNG TIN HÀNH KHÁCH & CHỌN PHƯƠNG THỨC */}
        {step === "PASSENGER_INFO" && (
          <>
            <div className="payment-route">
              <div>
                <span>{trip?.originLocationCode ?? "SGN"} · {trip?.originLocationName ?? "TP. Hồ Chí Minh"}</span>
                <strong>{formatTime(trip?.departureTime)}</strong>
              </div>
              <i />
              <div>
                <span>{trip?.destinationLocationCode ?? "DLT"} · {trip?.destinationLocationName ?? "Đà Lạt"}</span>
                <strong>{formatTime(trip?.arrivalTime)}</strong>
              </div>
            </div>

            <div className="payment-grid">
              <label>
                <span>Họ và tên hành khách</span>
                <input
                  type="text"
                  placeholder="Ví dụ: Nguyễn Văn A"
                  value={passengerName}
                  onChange={(e) => setPassengerName(e.target.value)}
                />
              </label>
              <label>
                <span>Số điện thoại nhận SMS</span>
                <input
                  type="tel"
                  placeholder="0901234567"
                  value={passengerPhone}
                  onChange={(e) => setPassengerPhone(e.target.value)}
                />
              </label>
              <label className="wide">
                <span>Email nhận vé điện tử (E-Ticket tự động)</span>
                <input
                  type="email"
                  placeholder="email@example.com"
                  value={passengerEmail}
                  onChange={(e) => setPassengerEmail(e.target.value)}
                />
              </label>
            </div>

            {/* CHỌN PHƯƠNG THỨC THANH TOÁN */}
            <div style={{ padding: "8px 24px 16px" }}>
              <span
                style={{
                  display: "block",
                  color: "var(--slate)",
                  fontFamily: "JetBrains Mono, monospace",
                  fontSize: "10.5px",
                  letterSpacing: "1.2px",
                  textTransform: "uppercase",
                  marginBottom: "10px"
                }}
              >
                Phương thức thanh toán
              </span>
              <div style={{ display: "grid", gridTemplateColumns: "repeat(3, 1fr)", gap: "10px" }}>
                <button
                  type="button"
                  onClick={() => setSelectedProvider("VNPAY")}
                  style={{
                    padding: "14px 10px",
                    borderRadius: "12px",
                    border: selectedProvider === "VNPAY" ? "2px solid #0284c7" : "1px solid var(--hairline)",
                    background: selectedProvider === "VNPAY" ? "#f0f9ff" : "#fff",
                    color: selectedProvider === "VNPAY" ? "#0369a1" : "inherit",
                    fontWeight: "600",
                    cursor: "pointer",
                    textAlign: "center",
                    transition: "0.2s"
                  }}
                >
                  <div style={{ fontSize: "16px", marginBottom: "4px" }}>💳</div>
                  <div style={{ fontSize: "13px" }}>Thẻ ATM / VNPAY</div>
                </button>

                <button
                  type="button"
                  onClick={() => setSelectedProvider("VNPAY_QR")}
                  style={{
                    padding: "14px 10px",
                    borderRadius: "12px",
                    border: selectedProvider === "VNPAY_QR" ? "2px solid #0284c7" : "1px solid var(--hairline)",
                    background: selectedProvider === "VNPAY_QR" ? "#f0f9ff" : "#fff",
                    color: selectedProvider === "VNPAY_QR" ? "#0369a1" : "inherit",
                    fontWeight: "600",
                    cursor: "pointer",
                    textAlign: "center",
                    transition: "0.2s"
                  }}
                >
                  <div style={{ fontSize: "16px", marginBottom: "4px" }}>📲</div>
                  <div style={{ fontSize: "13px" }}>VNPAY QR Code</div>
                </button>

                <button
                  type="button"
                  onClick={() => setSelectedProvider("MOMO")}
                  style={{
                    padding: "14px 10px",
                    borderRadius: "12px",
                    border: selectedProvider === "MOMO" ? "2px solid #d946ef" : "1px solid var(--hairline)",
                    background: selectedProvider === "MOMO" ? "#fdf4ff" : "#fff",
                    color: selectedProvider === "MOMO" ? "#a21caf" : "inherit",
                    fontWeight: "600",
                    cursor: "pointer",
                    textAlign: "center",
                    transition: "0.2s"
                  }}
                >
                  <div style={{ fontSize: "16px", marginBottom: "4px" }}>📱</div>
                  <div style={{ fontSize: "13px" }}>Ví MoMo</div>
                </button>
              </div>
            </div>

            {/* TÓM TẮT ĐƠN HÀNG */}
            <div className="payment-summary">
              <div>
                <span>Nhà xe phục vụ</span>
                <strong>{trip?.operatorName ?? "Phương Trang"}</strong>
              </div>
              <div>
                <span>Loại xe</span>
                <strong>{trip?.vehicleTypeName ?? "Xe Limousine VIP"}</strong>
              </div>
              <div>
                <span>Ghế đã chọn ({selectedSeats.length})</span>
                <strong style={{ color: "var(--accent)" }}>{selectedSeats.join(", ") || "Chưa chọn"}</strong>
              </div>
              <div>
                <span>Đơn giá vé</span>
                <strong>{formatCurrency(unitPrice)}</strong>
              </div>
              <div>
                <span>Phí dịch vụ & bảo hiểm</span>
                <strong>{formatCurrency(serviceFee)}</strong>
              </div>
              <div className="grand-total">
                <span>Tổng tiền thanh toán</span>
                <strong>{formatCurrency(total)}</strong>
              </div>
            </div>

            <div style={{ padding: "0 24px 24px", display: "grid", gridTemplateColumns: "1fr 2fr", gap: "10px" }}>
              <button
                type="button"
                onClick={handleCancelPayment}
                style={{
                  height: "48px",
                  borderRadius: "12px",
                  border: "1px solid #e2e8f0",
                  background: "#f8fafc",
                  color: "#64748b",
                  fontWeight: "600",
                  cursor: "pointer",
                  fontSize: "14px",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px"
                }}
              >
                <XCircle size={17} />
                Hủy bỏ
              </button>

              <button
                className="confirm-payment"
                disabled={!trip || selectedSeats.length === 0}
                onClick={handleProceedToGateway}
                style={{ width: "100%", height: "48px" }}
              >
                <ShieldCheck size={18} />
                Tiếp tục đến Cổng thanh toán · {formatCurrency(total)}
              </button>
            </div>
          </>
        )}

        {/* STEP 2A: CỔNG NHẬP THẺ ATM & TÀI KHOẢN VNPAY SANDBOX */}
        {step === "VNPAY_CARD_FORM" && (
          <div style={{ padding: "20px 24px" }}>
            <div
              style={{
                background: "linear-gradient(135deg, #0284c7 0%, #0369a1 100%)",
                color: "#fff",
                borderRadius: "14px",
                padding: "16px 20px",
                marginBottom: "20px",
                boxShadow: "0 8px 20px rgba(2,132,199,0.25)"
              }}
            >
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "12px" }}>
                <span style={{ fontSize: "12px", letterSpacing: "1px", textTransform: "uppercase", opacity: 0.9 }}>
                  VNPAY SANDBOX GATEWAY
                </span>
                <span style={{ fontSize: "16px", fontWeight: "700" }}>{formatCurrency(total)}</span>
              </div>
              <div style={{ fontSize: "17px", letterSpacing: "2.5px", fontFamily: "JetBrains Mono, monospace", marginBottom: "10px" }}>
                {cardNumber.replace(/(\d{4})/g, "$1 ").trim()}
              </div>
              <div style={{ display: "flex", justifyContent: "space-between", fontSize: "12px", opacity: 0.9 }}>
                <span>{cardHolder}</span>
                <span>HẠN: {cardExpiry}</span>
              </div>
            </div>

            <div style={{ display: "grid", gap: "14px", marginBottom: "20px" }}>
              <label>
                <span style={{ display: "block", fontSize: "13px", fontWeight: "600", marginBottom: "6px" }}>
                  Chọn Ngân hàng phát hành thẻ
                </span>
                <select
                  value={selectedBank}
                  onChange={(e) => handleBankChange(e.target.value)}
                  style={{ width: "100%", height: "44px", padding: "0 12px", borderRadius: "10px", border: "1px solid var(--hairline)" }}
                >
                  {BANKS.map((bank) => (
                    <option key={bank.code} value={bank.code}>
                      {bank.name} ({bank.code})
                    </option>
                  ))}
                </select>
              </label>

              <label>
                <span style={{ display: "block", fontSize: "13px", fontWeight: "600", marginBottom: "6px" }}>
                  Số thẻ ATM / Tài khoản ngân hàng
                </span>
                <input
                  type="text"
                  value={cardNumber}
                  onChange={(e) => setCardNumber(e.target.value)}
                  placeholder="9704..."
                  style={{ width: "100%", height: "44px", padding: "0 12px", borderRadius: "10px", border: "1px solid var(--hairline)", fontFamily: "JetBrains Mono, monospace" }}
                />
              </label>

              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px" }}>
                <label>
                  <span style={{ display: "block", fontSize: "13px", fontWeight: "600", marginBottom: "6px" }}>
                    Tên chủ thẻ (Không dấu)
                  </span>
                  <input
                    type="text"
                    value={cardHolder}
                    onChange={(e) => setCardHolder(e.target.value.toUpperCase())}
                    placeholder="NGUYEN VAN A"
                    style={{ width: "100%", height: "44px", padding: "0 12px", borderRadius: "10px", border: "1px solid var(--hairline)" }}
                  />
                </label>

                <label>
                  <span style={{ display: "block", fontSize: "13px", fontWeight: "600", marginBottom: "6px" }}>
                    Ngày phát hành (MM/YY)
                  </span>
                  <input
                    type="text"
                    value={cardExpiry}
                    onChange={(e) => setCardExpiry(e.target.value)}
                    placeholder="07/15"
                    style={{ width: "100%", height: "44px", padding: "0 12px", borderRadius: "10px", border: "1px solid var(--hairline)", textAlign: "center" }}
                  />
                </label>
              </div>
            </div>

            <div style={{ background: "#f8fafc", border: "1px solid #e2e8f0", borderRadius: "10px", padding: "12px", fontSize: "12.5px", color: "#64748b", marginBottom: "20px", display: "flex", alignItems: "center", gap: "8px" }}>
              <Info size={16} color="#0284c7" />
              <span>Môi trường Sandbox VNPAY: Dùng thông tin thẻ mẫu có sẵn để thử nghiệm thanh toán tức thì.</span>
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 2fr", gap: "10px" }}>
              <button
                type="button"
                onClick={handleCancelPayment}
                style={{
                  height: "48px",
                  borderRadius: "12px",
                  border: "1px solid #e2e8f0",
                  background: "#f8fafc",
                  color: "#64748b",
                  fontWeight: "600",
                  cursor: "pointer",
                  fontSize: "14px",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px"
                }}
              >
                <XCircle size={17} />
                Hủy thanh toán
              </button>

              <button
                className="confirm-payment"
                onClick={() => setStep("VNPAY_OTP_FORM")}
                style={{ width: "100%", height: "48px" }}
              >
                Tiếp tục nhận mã OTP / PIN
              </button>
            </div>
          </div>
        )}

        {/* STEP 2B: NHẬP MÃ OTP / PIN VNPAY */}
        {step === "VNPAY_OTP_FORM" && (
          <div style={{ padding: "24px", textAlign: "center" }}>
            <div style={{ width: "52px", height: "52px", background: "#f0f9ff", borderRadius: "50%", display: "grid", placeItems: "center", margin: "0 auto 16px", color: "#0284c7" }}>
              <KeyRound size={26} />
            </div>

            <h3 style={{ fontSize: "18px", margin: "0 0 8px", color: "var(--ink)" }}>
              Xác thực giao dịch OTP
            </h3>
            <p style={{ margin: "0 0 20px", color: "var(--slate)", fontSize: "13.5px" }}>
              Mã xác thực giao dịch đã được gửi đến số điện thoại <strong>{passengerPhone}</strong>
            </p>

            <div style={{ background: "#f8fafc", border: "1px solid #e2e8f0", borderRadius: "12px", padding: "16px", marginBottom: "24px", textAlign: "left", fontSize: "13px" }}>
              <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "8px" }}>
                <span style={{ color: "#64748b" }}>Số tiền:</span>
                <strong style={{ color: "#0284c7", fontSize: "15px" }}>{formatCurrency(total)}</strong>
              </div>
              <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "8px" }}>
                <span style={{ color: "#64748b" }}>Ngân hàng:</span>
                <strong>{selectedBank}</strong>
              </div>
              <div style={{ display: "flex", justifyContent: "space-between" }}>
                <span style={{ color: "#64748b" }}>Số thẻ:</span>
                <strong style={{ fontFamily: "monospace" }}>{cardNumber.slice(0, 4)} **** {cardNumber.slice(-4)}</strong>
              </div>
            </div>

            <div style={{ marginBottom: "24px" }}>
              <span style={{ display: "block", fontSize: "13px", fontWeight: "600", marginBottom: "8px" }}>
                Nhập mã OTP (Mặc định: 123456)
              </span>
              <input
                type="text"
                value={otpCode}
                onChange={(e) => setOtpCode(e.target.value)}
                placeholder="123456"
                maxLength={6}
                style={{
                  width: "200px",
                  height: "48px",
                  fontSize: "22px",
                  letterSpacing: "6px",
                  textAlign: "center",
                  borderRadius: "12px",
                  border: "2px solid #0284c7",
                  fontFamily: "JetBrains Mono, monospace",
                  fontWeight: "700"
                }}
              />
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 2fr", gap: "10px" }}>
              <button
                type="button"
                onClick={handleCancelPayment}
                style={{
                  height: "48px",
                  borderRadius: "12px",
                  border: "1px solid #e2e8f0",
                  background: "#f8fafc",
                  color: "#64748b",
                  fontWeight: "600",
                  cursor: "pointer",
                  fontSize: "14px",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px"
                }}
              >
                <XCircle size={17} />
                Hủy thanh toán
              </button>

              <button
                className="confirm-payment"
                disabled={loading || !otpCode.trim()}
                onClick={handleCompletePayment}
                style={{ width: "100%", height: "48px" }}
              >
                {loading ? (
                  <>
                    <Loader2 size={18} className="animate-spin" />
                    Đang xác thực OTP & hoàn tất xuất vé...
                  </>
                ) : (
                  <>
                    <Lock size={18} />
                    Xác thực & Hoàn tất thanh toán
                  </>
                )}
              </button>
            </div>
          </div>
        )}

        {/* STEP 2C: QUÉT MÃ QR CODE VNPAY */}
        {step === "VNPAY_QR_SCAN" && (
          <div style={{ padding: "24px", textAlign: "center" }}>
            <div style={{ display: "inline-block", padding: "16px", background: "#fff", border: "2px dashed #0284c7", borderRadius: "16px", marginBottom: "16px" }}>
              <div style={{ width: "180px", height: "180px", background: "#f0f9ff", display: "grid", placeItems: "center", borderRadius: "8px", margin: "0 auto" }}>
                <QrCode size={130} color="#0284c7" />
              </div>
              <span style={{ display: "block", marginTop: "8px", fontSize: "12px", fontWeight: "700", color: "#0284c7" }}>
                VNPAY-QR DYNAMIC
              </span>
            </div>

            <div style={{ fontSize: "20px", fontWeight: "700", color: "#0284c7", marginBottom: "8px" }}>
              {formatCurrency(total)}
            </div>
            <p style={{ margin: "0 0 20px", color: "var(--slate)", fontSize: "13.5px" }}>
              Mở App Ngân hàng hoặc Ví VNPAY trên điện thoại và quét mã QR để thanh toán.
            </p>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 2fr", gap: "10px" }}>
              <button
                type="button"
                onClick={handleCancelPayment}
                style={{
                  height: "48px",
                  borderRadius: "12px",
                  border: "1px solid #e2e8f0",
                  background: "#f8fafc",
                  color: "#64748b",
                  fontWeight: "600",
                  cursor: "pointer",
                  fontSize: "14px",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px"
                }}
              >
                <XCircle size={17} />
                Hủy thanh toán
              </button>

              <button
                className="confirm-payment"
                disabled={loading}
                onClick={handleCompletePayment}
                style={{ width: "100%", height: "48px" }}
              >
                {loading ? (
                  <>
                    <Loader2 size={18} className="animate-spin" />
                    Đang xác nhận giao dịch chuyển khoản...
                  </>
                ) : (
                  <>
                    <CheckCircle2 size={18} />
                    Tôi đã quét mã & Chuyển tiền thành công
                  </>
                )}
              </button>
            </div>
          </div>
        )}

        {/* STEP 3: THÀNH CÔNG & BOARDING PASS */}
        {step === "SUCCESS" && bookingResult && (
          <div style={{ padding: "24px" }}>
            <div style={{ textAlign: "center", marginBottom: "20px" }}>
              <div
                style={{
                  width: "56px",
                  height: "56px",
                  background: "#ecfdf5",
                  borderRadius: "50%",
                  display: "grid",
                  placeItems: "center",
                  margin: "0 auto 12px",
                  color: "#059669"
                }}
              >
                <CheckCircle2 size={36} />
              </div>
              <h3 style={{ fontFamily: "Zilla Slab, serif", fontSize: "26px", color: "#059669", margin: "0 0 6px" }}>
                Thanh toán VNPAY thành công!
              </h3>
              <p style={{ margin: 0, color: "var(--slate)", fontSize: "14px" }}>
                Mã đơn hàng: <strong style={{ color: "var(--ink)", fontFamily: "monospace" }}>{bookingResult.bookingCode}</strong>
              </p>
            </div>

            {/* EMAIL SENT ALERT */}
            {emailStatus && (
              <div
                style={{
                  padding: "12px 16px",
                  borderRadius: "10px",
                  background: "#f0fdf4",
                  border: "1px solid #bbf7d0",
                  color: "#166534",
                  fontSize: "13.5px",
                  marginBottom: "18px",
                  display: "flex",
                  alignItems: "center",
                  gap: "8px"
                }}
              >
                <Mail size={18} color="#16a34a" />
                <span>{emailStatus}</span>
              </div>
            )}

            {/* BOARDING PASS MINI */}
            <article className="boarding-pass" style={{ margin: "0 0 20px" }}>
              <div className="bp-left">
                <span className="bp-status paid">✓ ĐÃ THANH TOÁN (VNPAY PAID)</span>
                <h3>{trip?.originLocationName ?? "TP. Hồ Chí Minh"} → {trip?.destinationLocationName ?? "Đà Lạt"}</h3>
                <div className="bp-grid">
                  <div><span>Nhà xe</span><strong>{trip?.operatorName ?? "TransitHub"}</strong></div>
                  <div><span>Khởi hành</span><strong>{formatTime(trip?.departureTime)}</strong></div>
                  <div><span>Ghế ngồi</span><strong style={{ color: "var(--accent)" }}>{bookingResult.bookedSeats.join(", ")}</strong></div>
                  <div><span>Hành khách</span><strong>{bookingResult.customerName}</strong></div>
                  <div><span>Số điện thoại</span><strong>{bookingResult.customerPhone}</strong></div>
                  <div><span>Tổng tiền</span><strong style={{ color: "var(--route)" }}>{formatCurrency(bookingResult.totalAmount)}</strong></div>
                </div>
              </div>
              <div className="bp-right">
                <TicketCheck size={28} />
                <div className="qr" />
                <strong style={{ fontFamily: "JetBrains Mono, monospace", fontSize: "13px" }}>{bookingResult.bookingCode}</strong>
              </div>
            </article>

            {/* ACTION BUTTONS */}
            <div style={{ marginBottom: "16px" }}>
              <a
                href={getTicketPreviewUrl(bookingResult.bookingCode)}
                target="_blank"
                rel="noreferrer"
                style={{
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px",
                  padding: "13px",
                  borderRadius: "10px",
                  background: "var(--ink)",
                  color: "var(--paper)",
                  textDecoration: "none",
                  fontWeight: "600",
                  fontSize: "14px",
                  boxShadow: "0 2px 8px rgba(0,0,0,0.1)"
                }}
              >
                <ExternalLink size={16} /> Mở vé điện tử (HTML)
              </a>
            </div>

            {onViewTickets && (
              <button
                type="button"
                onClick={() => {
                  handleClose();
                  onViewTickets();
                }}
                style={{
                  width: "100%",
                  padding: "12px",
                  borderRadius: "10px",
                  border: "1px solid #bbf7d0",
                  background: "#ecfdf5",
                  color: "#047857",
                  fontWeight: "600",
                  fontSize: "14px",
                  cursor: "pointer",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  gap: "6px"
                }}
              >
                <Sparkles size={16} /> Xem trong mục "Vé của tôi"
              </button>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
