package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.TripOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripOfferRepository extends JpaRepository<TripOffer, Long> {
    Optional<TripOffer> findBySourceCodeAndSourceTripId(String sourceCode, String sourceTripId);
    List<TripOffer> findByTripTripId(String tripId);
    List<TripOffer> findByTripId(Long tripId);
}
