package com.transithub.trip.repository;

import com.transithub.trip.entity.TripStopPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripStopPointRepository extends JpaRepository<TripStopPoint, Long> {
    List<TripStopPoint> findByTripId(Long tripId);
    List<TripStopPoint> findByTripIdAndStopType(Long tripId, String stopType);
}
