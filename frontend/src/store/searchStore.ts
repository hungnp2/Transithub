import { create } from "zustand";

type SearchFields = {
  origin: string;
  destination: string;
  travelDate: string;
  seatCount: number;
  operator: string;
  vehicleType: string;
  maxPrice: number;
  selectedTripId: string | null;
  selectedTicketTypeId: string;
  selectedSeats: string[];
  paymentOpen: boolean;
  latestBookingCode: string | null;
};

type SearchState = SearchFields & {
  setField: <K extends keyof SearchFields>(
    field: K,
    value: SearchFields[K]
  ) => void;
  selectTrip: (tripId: string) => void;
  selectTicketType: (ticketTypeId: string) => void;
  toggleSeat: (seatCode: string) => void;
  openPayment: () => void;
  closePayment: () => void;
  setLatestBookingCode: (code: string) => void;
};


const tomorrow = new Date();
tomorrow.setDate(tomorrow.getDate() + 1);

export const useSearchStore = create<SearchState>((set) => ({
  origin: "SGN",
  destination: "DLT",
  travelDate: tomorrow.toISOString().slice(0, 10),
  seatCount: 2,
  operator: "all",
  vehicleType: "all",
  maxPrice: 750000,
  selectedTripId: null,
  selectedTicketTypeId: "standard",
  selectedSeats: [], // NO seats auto-selected by default! User must click to pick seats.
  paymentOpen: false,
  latestBookingCode: null,
  setField: (field, value) => set({ [field]: value } as Partial<SearchFields>),
  selectTrip: (tripId) =>
    set({
      selectedTripId: tripId,
      selectedSeats: [], // Reset selected seats when switching trips
      paymentOpen: false
    }),
  selectTicketType: (ticketTypeId) =>
    set({
      selectedTicketTypeId: ticketTypeId,
      selectedSeats: [],
      paymentOpen: false
    }),
  toggleSeat: (seatCode) =>
    set((state) => {
      const isAlreadySelected = state.selectedSeats.includes(seatCode);
      if (isAlreadySelected) {
        return { selectedSeats: state.selectedSeats.filter((seat) => seat !== seatCode) };
      }
      if (state.selectedSeats.length >= 3) {
        return state; // Limit max 3 seats
      }
      return { selectedSeats: [...state.selectedSeats, seatCode] };
    }),
  openPayment: () => set({ paymentOpen: true }),
  closePayment: () => set({ paymentOpen: false }),
  setLatestBookingCode: (code) => set({ latestBookingCode: code })
}));

