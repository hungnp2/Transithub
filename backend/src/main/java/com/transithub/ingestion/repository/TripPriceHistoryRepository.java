package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.TripPriceHistory;
import com.transithub.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripPriceHistoryRepository extends JpaRepository<TripPriceHistory, Long> {
    List<TripPriceHistory> findByTripOrderByObservedAtDesc(Trip trip);
}
