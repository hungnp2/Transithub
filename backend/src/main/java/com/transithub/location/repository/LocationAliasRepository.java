package com.transithub.location.repository;

import com.transithub.location.entity.LocationAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationAliasRepository extends JpaRepository<LocationAlias, Long> {
    Optional<LocationAlias> findByNormalizedAlias(String normalizedAlias);
}
