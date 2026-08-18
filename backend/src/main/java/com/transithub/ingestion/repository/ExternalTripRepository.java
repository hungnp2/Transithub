package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.DataSource;
import com.transithub.ingestion.entity.ExternalTrip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExternalTripRepository extends JpaRepository<ExternalTrip, Long> {
    Optional<ExternalTrip> findBySourceAndSourceTripId(DataSource source, String sourceTripId);
    Optional<ExternalTrip> findBySourceCodeAndSourceTripId(String sourceCode, String sourceTripId);
}
