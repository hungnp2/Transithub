import type { LocationResponse, TransportOperator, TripResponse } from "../types";

export const fallbackLocations: LocationResponse[] = [
  {
    id: 1,
    code: "SGN",
    name: "TP. Ho Chi Minh",
    province: "TP. Ho Chi Minh",
    country: "VN",
    latitude: 10.7769,
    longitude: 106.7009,
    aliases: ["Sai Gon", "TPHCM", "Ho Chi Minh"]
  },
  {
    id: 2,
    code: "DLT",
    name: "Da Lat",
    province: "Lam Dong",
    country: "VN",
    latitude: 11.9404,
    longitude: 108.4583,
    aliases: ["Da Lat", "Lam Dong"]
  },
  {
    id: 3,
    code: "NTR",
    name: "Nha Trang",
    province: "Khanh Hoa",
    country: "VN",
    latitude: 12.2388,
    longitude: 109.1967,
    aliases: ["Nha Trang", "Khanh Hoa"]
  },
  {
    id: 4,
    code: "HAN",
    name: "Ha Noi",
    province: "Ha Noi",
    country: "VN",
    latitude: 21.0278,
    longitude: 105.8342,
    aliases: ["Ha Noi", "Thu do"]
  }
];

export const fallbackOperators: TransportOperator[] = [
  {
    id: 1,
    operatorCode: "FUTA",
    name: "Phuong Trang FUTA",
    phone: "1900 6067",
    rating: 4.7,
    active: true
  },
  {
    id: 2,
    operatorCode: "TB",
    name: "Thanh Buoi",
    phone: "1900 6079",
    rating: 4.6,
    active: true
  },
  {
    id: 3,
    operatorCode: "HL",
    name: "Hoang Long",
    phone: "1900 988 920",
    rating: 4.4,
    active: true
  }
];

export const fallbackTrips: TripResponse[] = [
  {
    id: 101,
    tripId: "FUTA-SGN-DLT-2230",
    operatorDbId: 1,
    operatorCode: "FUTA",
    operatorName: "Phuong Trang FUTA",
    routeId: 1,
    originLocationCode: "SGN",
    originLocationName: "TP. Ho Chi Minh",
    destinationLocationCode: "DLT",
    destinationLocationName: "Da Lat",
    departureTime: nextIsoAt(22, 30),
    arrivalTime: nextIsoAt(5, 45, 1),
    basePrice: 320000,
    vehicleTypeCode: "SLEEPER",
    vehicleTypeName: "Giuong nam 34 phong",
    totalSeats: 34,
    status: "SCHEDULED",
    stopPoints: [
      {
        id: 1,
        stopType: "PICKUP",
        stopName: "Ben xe Mien Dong moi",
        address: "TP. Thu Duc",
        stopTime: nextIsoAt(22, 0),
        locationCode: "SGN"
      },
      {
        id: 2,
        stopType: "DROPOFF",
        stopName: "Ben xe lien tinh Da Lat",
        address: "Duong To Hien Thanh",
        stopTime: nextIsoAt(5, 45, 1),
        locationCode: "DLT"
      }
    ]
  },
  {
    id: 102,
    tripId: "TB-SGN-DLT-0630",
    operatorDbId: 2,
    operatorCode: "TB",
    operatorName: "Thanh Buoi",
    routeId: 1,
    originLocationCode: "SGN",
    originLocationName: "TP. Ho Chi Minh",
    destinationLocationCode: "DLT",
    destinationLocationName: "Da Lat",
    departureTime: nextIsoAt(6, 30),
    arrivalTime: nextIsoAt(13, 20),
    basePrice: 360000,
    vehicleTypeCode: "LIMOUSINE",
    vehicleTypeName: "Limousine 22 phong",
    totalSeats: 22,
    status: "SCHEDULED",
    stopPoints: [
      {
        id: 3,
        stopType: "PICKUP",
        stopName: "Van phong Le Hong Phong",
        address: "Quan 10",
        stopTime: nextIsoAt(6, 10),
        locationCode: "SGN"
      }
    ]
  },
  {
    id: 103,
    tripId: "FUTA-SGN-NTR-2100",
    operatorDbId: 1,
    operatorCode: "FUTA",
    operatorName: "Phuong Trang FUTA",
    routeId: 2,
    originLocationCode: "SGN",
    originLocationName: "TP. Ho Chi Minh",
    destinationLocationCode: "NTR",
    destinationLocationName: "Nha Trang",
    departureTime: nextIsoAt(21, 0),
    arrivalTime: nextIsoAt(6, 15, 1),
    basePrice: 410000,
    vehicleTypeCode: "SLEEPER",
    vehicleTypeName: "Giuong nam 40 cho",
    totalSeats: 40,
    status: "SCHEDULED",
    stopPoints: []
  },
  {
    id: 104,
    tripId: "HL-HAN-SGN-1900",
    operatorDbId: 3,
    operatorCode: "HL",
    operatorName: "Hoang Long",
    routeId: 3,
    originLocationCode: "HAN",
    originLocationName: "Ha Noi",
    destinationLocationCode: "SGN",
    destinationLocationName: "TP. Ho Chi Minh",
    departureTime: nextIsoAt(19, 0),
    arrivalTime: nextIsoAt(14, 10, 2),
    basePrice: 720000,
    vehicleTypeCode: "SEATER",
    vehicleTypeName: "Ghe ngoi cao cap",
    totalSeats: 42,
    status: "SCHEDULED",
    stopPoints: []
  }
];

function nextIsoAt(hour: number, minute: number, dayOffset = 0) {
  const date = new Date();
  date.setDate(date.getDate() + 1 + dayOffset);
  date.setHours(hour, minute, 0, 0);
  return date.toISOString();
}
