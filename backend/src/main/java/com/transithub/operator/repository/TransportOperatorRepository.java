package com.transithub.operator.repository;

import com.transithub.operator.entity.TransportOperator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransportOperatorRepository extends JpaRepository<TransportOperator, Long> {
    Optional<TransportOperator> findByNameIgnoreCase(String name);
    Optional<TransportOperator> findByOperatorCode(String operatorCode);
}
