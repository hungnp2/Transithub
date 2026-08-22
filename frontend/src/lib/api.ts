import type {
  LocationResponse,
  TransportOperator,
  TripResponse,
  SearchTripResponse,
  SeatResponse,
  SeatHoldRequest,
  SeatHoldResponse,
  CreateBookingRequest,
  BookingResponse
} from "../types";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "";

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, options);

  if (!response.ok) {
    const errorText = await response.text().catch(() => "");
    let cleanMessage = errorText;
    try {
      const parsed = JSON.parse(errorText);
      if (parsed && parsed.message) {
        cleanMessage = parsed.message;
      }
    } catch {
      // Not JSON, keep errorText
    }
    throw new Error(cleanMessage || `Yêu cầu thất bại (${response.status})`);
  }

  return response.json() as Promise<T>;
}


export function getLocations() {
  return request<LocationResponse[]>("/api/v1/locations");
}

export function getOperators() {
  return request<TransportOperator[]>("/api/v1/operators");
}

export function getTrips(origin?: string, destination?: string) {
  const params = new URLSearchParams();
  if (origin) params.set("origin", origin);
  if (destination) params.set("destination", destination);
  const qs = params.toString();
  return request<TripResponse[]>(`/api/v1/trips${qs ? `?${qs}` : ""}`);
}

export function searchTrips(params: {
  origin?: string;
  destination?: string;
  departureDate?: string;
  minPrice?: number;
  maxPrice?: number;
  operatorCode?: string;
  vehicleTypeCode?: string;
  timeRange?: string;
  sortBy?: string;
  page?: number;
  size?: number;
}) {
  const query = new URLSearchParams();
  if (params.origin) query.set("origin", params.origin);
  if (params.destination) query.set("destination", params.destination);
  if (params.departureDate) query.set("departureDate", params.departureDate);
  if (params.minPrice) query.set("minPrice", String(params.minPrice));
  if (params.maxPrice) query.set("maxPrice", String(params.maxPrice));
  if (params.operatorCode && params.operatorCode !== "all") query.set("operatorCode", params.operatorCode);
  if (params.vehicleTypeCode && params.vehicleTypeCode !== "all") query.set("vehicleTypeCode", params.vehicleTypeCode);
  if (params.timeRange) query.set("timeRange", params.timeRange);
  if (params.sortBy) query.set("sortBy", params.sortBy);
  if (params.page !== undefined) query.set("page", String(params.page));
  if (params.size !== undefined) query.set("size", String(params.size));

  return request<SearchTripResponse>(`/api/v1/search/trips?${query.toString()}`);
}

export function getSeatMap(tripId: string) {
  return request<SeatResponse[]>(`/api/v1/seats/map/${encodeURIComponent(tripId)}`);
}

export function holdSeats(data: SeatHoldRequest) {
  return request<SeatHoldResponse>("/api/v1/seats/hold", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  });
}

export function createBooking(data: CreateBookingRequest) {
  return request<BookingResponse>("/api/v1/bookings", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  });
}

export function getBookingByCode(bookingCode: string) {
  return request<BookingResponse>(`/api/v1/bookings/${encodeURIComponent(bookingCode)}`);
}

export function initiatePayment(data: {
  bookingCode: string;
  provider: string;
  returnUrl?: string;
}) {
  return request<import("../types").PaymentResponse>("/api/v1/payments/initiate", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  });
}

export function triggerPaymentWebhook(data: import("../types").PaymentWebhookRequest) {
  return request<import("../types").PaymentWebhookResponse>("/api/v1/payments/webhook", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  });
}

export function getPaymentsByBookingCode(bookingCode: string) {
  return request<import("../types").PaymentResponse[]>(`/api/v1/payments/booking/${encodeURIComponent(bookingCode)}`);
}

export function resendConfirmationEmail(bookingCode: string) {
  return request<{ success: boolean; message: string; bookingCode: string }>(
    `/api/v1/notifications/email/resend/${encodeURIComponent(bookingCode)}`,
    { method: "POST" }
  );
}

export function getTicketPreviewUrl(bookingCode: string) {
  return `/api/v1/notifications/email/preview/${encodeURIComponent(bookingCode)}`;
}
