import type { SeatState, TicketType } from "../types";

export const ticketTypes: TicketType[] = [
  {
    id: "standard",
    name: "Phổ thông",
    subtitle: "Ghế ngồi VIP · 34 chỗ",
    priceOffset: 0,
    rows: ["A", "B", "C", "D"],
    seatsPerRow: 6,
    defaultSeats: ["A02", "A03"],
    heldSeats: ["A05", "C02"],
    bookedSeats: ["A01", "B04", "C03", "D06"]
  },
  {
    id: "sleeper",
    name: "Giường nằm",
    subtitle: "Cabin tầng dưới · 22 chỗ",
    priceOffset: 70000,
    rows: ["L", "M", "N", "P"],
    seatsPerRow: 4,
    defaultSeats: ["L02", "L03"],
    heldSeats: ["M01", "P02"],
    bookedSeats: ["L01", "N03", "P04"]
  },
  {
    id: "limousine",
    name: "Limousine",
    subtitle: "Phòng riêng · 18 chỗ",
    priceOffset: 140000,
    rows: ["V", "W", "X"],
    seatsPerRow: 5,
    defaultSeats: ["V02", "V03"],
    heldSeats: ["W04"],
    bookedSeats: ["V01", "X02", "X05"]
  }
];

export function getTicketType(ticketTypeId: string) {
  return ticketTypes.find((type) => type.id === ticketTypeId) ?? ticketTypes[0];
}

export function getTicketUnitPrice(basePrice: number | string | null | undefined, ticketTypeId: string) {
  return Number(basePrice ?? 0) + getTicketType(ticketTypeId).priceOffset;
}

export function buildMockSeats(ticketTypeId: string, selectedSeats: string[]) {
  const ticketType = getTicketType(ticketTypeId);
  const booked = new Set(ticketType.bookedSeats);
  const held = new Set(ticketType.heldSeats);

  return ticketType.rows.flatMap((row) =>
    Array.from({ length: ticketType.seatsPerRow }, (_, index) => {
      const code = `${row}${(index + 1).toString().padStart(2, "0")}`;
      let state: SeatState = "available";

      if (booked.has(code)) {
        state = "booked";
      } else if (held.has(code)) {
        state = "held";
      } else if (selectedSeats.includes(code)) {
        state = "selected";
      }

      return { code, state };
    })
  );
}
