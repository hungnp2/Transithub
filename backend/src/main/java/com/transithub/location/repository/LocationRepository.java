package com.transithub.location.repository;

import com.transithub.location.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    
    Optional<Location> findByCode(String code);

    Optional<Location> findByNameIgnoreCase(String name);

    @Query("SELECT l FROM Location l JOIN l.aliases a WHERE a.normalizedAlias = :normalizedAlias")
    Optional<Location> findByNormalizedAlias(@Param("normalizedAlias") String normalizedAlias);
}
