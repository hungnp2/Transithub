package com.transithub.ingestion.repository;

import com.transithub.ingestion.entity.DataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {
    Optional<DataSource> findByCode(String code);
    java.util.List<DataSource> findByStatus(String status);
}
