package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.CrawlJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CrawlJobRepository extends JpaRepository<CrawlJob, Long> {
    Optional<CrawlJob> findByJobCode(String jobCode);
}
