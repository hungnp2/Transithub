import { create } from "zustand";
import { getTicketType } from "../data/ticketTypes";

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
  selectedSeats: ["A02", "A03"],
  paymentOpen: false,
  setField: (field, value) => set({ [field]: value } as Partial<SearchFields>),
  selectTrip: (tripId) =>
    set((state) => ({
      selectedTripId: tripId,
      selectedSeats: getTicketType(state.selectedTicketTypeId).defaultSeats.slice(0, state.seatCount),
      paymentOpen: false
    })),
  selectTicketType: (ticketTypeId) =>
    set((state) => ({
      selectedTicketTypeId: ticketTypeId,
      selectedSeats: getTicketType(ticketTypeId).defaultSeats.slice(0, state.seatCount),
      paymentOpen: false
    })),
  toggleSeat: (seatCode) =>
    set((state) => {
      const selectedSeats = state.selectedSeats.includes(seatCode)
        ? state.selectedSeats.filter((seat) => seat !== seatCode)
        : [...state.selectedSeats, seatCode].slice(0, state.seatCount);

      return { selectedSeats };
    }),
  openPayment: () => set({ paymentOpen: true }),
  closePayment: () => set({ paymentOpen: false })
}));
