package com.transithub.route.repository;

import com.transithub.location.entity.Location;
import com.transithub.route.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findByOriginLocationAndDestinationLocation(Location origin, Location destination);
    Optional<Route> findByOriginLocationCodeAndDestinationLocationCode(String originCode, String destinationCode);
}
