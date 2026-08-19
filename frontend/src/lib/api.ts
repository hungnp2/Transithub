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
    throw new Error(`Request failed (${response.status}): ${errorText}`);
  }

  return response.json() as Promise<T>;
}

export function getLocations() {
  return request<LocationResponse[]>("/api/v1/locations");
}

export function getOperators() {
  return request<TransportOperator[]>("/api/v1/operators");
}

export function getTrips() {
  return request<TripResponse[]>("/api/v1/trips");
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
