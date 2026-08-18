package com.transithub.trip.repository;

import com.transithub.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long>, JpaSpecificationExecutor<Trip> {
    Optional<Trip> findByTripId(String tripId);
    Optional<Trip> findByCanonicalTripKey(String canonicalTripKey);
    List<Trip> findByRouteIdAndDepartureTimeBetween(Long routeId, OffsetDateTime start, OffsetDateTime end);
}
