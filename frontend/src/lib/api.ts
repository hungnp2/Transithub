import type { LocationResponse, TransportOperator, TripResponse } from "../types";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "";

async function request<T>(path: string): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`);

  if (!response.ok) {
    throw new Error(`Request failed: ${response.status}`);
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
