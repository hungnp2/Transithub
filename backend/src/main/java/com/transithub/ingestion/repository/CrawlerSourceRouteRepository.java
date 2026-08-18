package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.CrawlerSourceRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CrawlerSourceRouteRepository extends JpaRepository<CrawlerSourceRoute, Long> {
    Optional<CrawlerSourceRoute> findBySourceCodeAndDepartureCodeAndDestinationCode(String sourceCode, String departureCode, String destinationCode);
}
