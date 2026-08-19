package com.transithub.seat.repository;

import com.transithub.seat.entity.Seat;
import com.transithub.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByTrip(Trip trip);
    Optional<Seat> findByTripAndSeatCode(Trip trip, String seatCode);
    long countByTripIdAndStatus(Long tripId, String status);
}
