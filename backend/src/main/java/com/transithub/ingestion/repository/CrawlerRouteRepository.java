package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.CrawlerRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrawlerRouteRepository extends JpaRepository<CrawlerRoute, Long> {
    List<CrawlerRoute> findByStatusOrderByPriorityAsc(String status);
    Optional<CrawlerRoute> findByDepartureCodeAndDestinationCode(String departureCode, String destinationCode);
}
