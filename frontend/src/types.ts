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
