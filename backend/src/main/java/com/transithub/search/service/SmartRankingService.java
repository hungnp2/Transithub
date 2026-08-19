package com.transithub.search.service;

import com.transithub.trip.entity.Trip;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class SmartRankingService {

    /**
     * Thuật toán chấm điểm chuyến xe Smart Ranking Engine (Thang điểm 0.0 - 100.0)
     * Trọng số:
     * - Giá bán cạnh tranh (Price Competitiveness): 35%
     * - Đánh giá chất lượng nhà xe (Operator Rating): 25%
     * - Tỷ lệ ghế trống sẵn có (Seat Availability): 20%
     * - Loại xe & Độ tiện nghi (Vehicle Comfort): 20%
     */
    public double calculateScore(Trip trip, BigDecimal minOfferPrice, int availableSeats, BigDecimal routeAvgPrice) {
        if (trip == null) return 50.0;

        // 1. Price Competitiveness Score (35%)
        double priceScore = 70.0;
        BigDecimal actualPrice = (minOfferPrice != null && minOfferPrice.compareTo(BigDecimal.ZERO) > 0)
                ? minOfferPrice : trip.getBasePrice();

        if (routeAvgPrice != null && routeAvgPrice.compareTo(BigDecimal.ZERO) > 0 && actualPrice != null) {
            double ratio = actualPrice.divide(routeAvgPrice, 4, RoundingMode.HALF_UP).doubleValue();
            if (ratio <= 0.8) priceScore = 100.0;
            else if (ratio <= 0.9) priceScore = 90.0;
            else if (ratio <= 1.0) priceScore = 80.0;
            else if (ratio <= 1.1) priceScore = 70.0;
            else priceScore = 50.0;
        }

        // 2. Operator Rating Score (25%)
        double ratingScore = 80.0;
        if (trip.getOperator() != null && trip.getOperator().getRating() != null) {
            double rating = trip.getOperator().getRating().doubleValue();
            ratingScore = (rating / 5.0) * 100.0;
        }

        // 3. Seat Availability Score (20%)
        double seatScore = 70.0;
        int totalSeats = (trip.getTotalSeats() != null && trip.getTotalSeats() > 0) ? trip.getTotalSeats() : 34;
        if (totalSeats > 0) {
            double seatRatio = (double) availableSeats / totalSeats;
            seatScore = Math.min(100.0, seatRatio * 100.0 + 20.0);
        }

        // 4. Vehicle Comfort Score (20%)
        double comfortScore = 75.0;
        if (trip.getVehicleType() != null && trip.getVehicleType().getCode() != null) {
            String vCode = trip.getVehicleType().getCode().toUpperCase();
            switch (vCode) {
                case "CABIN":
                case "LIMOUSINE":
                    comfortScore = 100.0;
                    break;
                case "SLEEPER":
                    comfortScore = 85.0;
                    break;
                case "SEATER":
                default:
                    comfortScore = 70.0;
                    break;
            }
        }

        // Calculate weighted sum
        double totalScore = (priceScore * 0.35) + (ratingScore * 0.25) + (seatScore * 0.20) + (comfortScore * 0.20);
        return Math.round(totalScore * 10.0) / 10.0;
    }
}
