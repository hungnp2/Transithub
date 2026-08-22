export type LocationResponse = {
  id: number;
  code: string;
  name: string;
  province: string;
  country: string;
  latitude: number | string | null;
  longitude: number | string | null;
  aliases: string[];
};

export type TransportOperator = {
  id: number;
  operatorCode: string;
  name: string;
  phone: string | null;
  rating: number | string | null;
  active: boolean;
};

export type StopPointResponse = {
  id: number;
  stopType: "PICKUP" | "DROPOFF" | string;
  stopName: string;
  address: string | null;
  stopTime: string | null;
  locationCode: string | null;
};

export type TripResponse = {
  id: number;
  tripId: string;
  operatorDbId: number | null;
  operatorCode: string | null;
  operatorName: string | null;
  routeId: number | null;
  originLocationCode: string | null;
  originLocationName: string | null;
  destinationLocationCode: string | null;
  destinationLocationName: string | null;
  departureTime: string;
  arrivalTime: string;
  basePrice: number | string;
  vehicleTypeCode: string | null;
  vehicleTypeName: string | null;
  totalSeats: number | null;
  status: string;
  stopPoints: StopPointResponse[];
};

export type TripOffer = {
  sourceCode: string;
  sourceName: string;
  sourceTripId: string;
  price: number;
  bookingUrl: string;
  isBestPrice: boolean;
};

export type SearchTripItem = {
  tripId: string;
  operatorCode: string;
  operatorName: string;
  operatorRating: number;
  originLocationCode: string;
  originLocationName: String;
  destinationLocationCode: string;
  destinationLocationName: string;
  departureTime: string;
  arrivalTime: string;
  basePrice: number;
  minOfferPrice: number;
  vehicleTypeCode: string;
  vehicleTypeName: string;
  totalSeats: number;
  availableSeats: number;
  recommendationScore: number;
  offers: TripOffer[];
  stopPoints: StopPointResponse[];
};

export type SearchTripResponse = {
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
  originLocationInfo: string;
  destinationLocationInfo: string;
  content: SearchTripItem[];
};

export type SeatResponse = {
  id: number;
  seatCode: string;
  status: "AVAILABLE" | "HELD" | "BOOKED" | string;
  version: number;
};

export type SeatHoldRequest = {
  tripId: string;
  seatCodes: string[];
  sessionId?: string;
};

export type SeatHoldResponse = {
  holdToken: string;
  tripId: string;
  heldSeatCodes: string[];
  expiresAt: string;
  totalAmount: number;
};

export type CreateBookingRequest = {
  tripId: string;
  holdToken: string;
  passengerName: string;
  passengerPhone: string;
  passengerEmail: string;
};

export type BookingResponse = {
  id: number;
  bookingCode: string;
  tripId: string;
  operatorName: string;
  customerName: string;
  customerPhone: string;
  customerEmail: string;
  bookedSeats: string[];
  totalAmount: number;
  status: string;
  createdAt: string;
};

export type SeatState = "available" | "held" | "booked" | "selected";

export type TicketType = {
  id: "standard" | "sleeper" | "limousine";
  name: string;
  subtitle: string;
  priceOffset: number;
  rows: string[];
  seatsPerRow: number;
  defaultSeats: string[];
  heldSeats: string[];
  bookedSeats: string[];
};

export type CreatePaymentRequest = {
  bookingCode: string;
  provider: "VNPAY" | "MOMO" | "STRIPE" | string;
  returnUrl?: string;
};

export type PaymentResponse = {
  id: number;
  bookingCode: string;
  provider: string;
  providerTxnId: string | null;
  idempotencyKey: string;
  amount: number;
  status: "INITIATED" | "SUCCESS" | "FAILED" | string;
  paymentUrl?: string;
  createdAt: string;
};

export type PaymentWebhookRequest = {
  provider: string;
  providerTxnId: string;
  idempotencyKey: string;
  bookingCode: string;
  amount: number;
  status: "SUCCESS" | "FAILED" | string;
  signature?: string;
};

export type PaymentWebhookResponse = {
  success: boolean;
  message: string;
  bookingStatus: string;
  paymentStatus: string;
  bookingCode: string;
};
