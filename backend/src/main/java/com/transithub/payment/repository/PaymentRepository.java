package com.transithub.payment.repository;

import com.transithub.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    Optional<Payment> findByProviderAndProviderTxnId(String provider, String providerTxnId);
    List<Payment> findByBooking_BookingCode(String bookingCode);
    Optional<Payment> findFirstByBooking_BookingCodeOrderByCreatedAtDesc(String bookingCode);
}

