package com.transithub.seat.repository;

import com.transithub.seat.entity.Seat;
import com.transithub.seat.entity.SeatHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface SeatHoldRepository extends JpaRepository<SeatHold, Long> {
    List<SeatHold> findBySessionIdAndStatus(String sessionId, String status);
    List<SeatHold> findByStatusAndExpiresAtBefore(String status, OffsetDateTime cutoffTime);
    boolean existsBySeatAndStatusAndExpiresAtAfter(Seat seat, String status, OffsetDateTime cutoffTime);
}

