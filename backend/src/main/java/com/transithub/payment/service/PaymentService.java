package com.transithub.payment.service;

import com.transithub.booking.entity.Booking;
import com.transithub.booking.repository.BookingRepository;
import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.notification.service.EmailNotificationService;
import com.transithub.payment.dto.CreatePaymentRequestDto;
import com.transithub.payment.dto.PaymentResponseDto;
import com.transithub.payment.dto.PaymentWebhookRequestDto;
import com.transithub.payment.dto.PaymentWebhookResponseDto;
import com.transithub.payment.entity.Payment;
import com.transithub.payment.repository.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final EmailNotificationService emailNotificationService;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository,
                          EmailNotificationService emailNotificationService) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.emailNotificationService = emailNotificationService;
    }

    /**
     * Khởi tạo giao dịch thanh toán Sandbox (VNPay, MoMo, Stripe).
     */
    public PaymentResponseDto initiatePayment(CreatePaymentRequestDto request) {
        Booking booking = bookingRepository.findByBookingCode(request.bookingCode())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + request.bookingCode()));

        if ("PAID".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalStateException("Đơn hàng này đã được thanh toán thành công trước đó!");
        }

        String provider = request.provider().toUpperCase();
        long timestamp = Instant.now().toEpochMilli();
        int randomSuffix = new Random().nextInt(9000) + 1000;
        String idempotencyKey = "PAY-" + booking.getBookingCode() + "-" + provider + "-" + timestamp + "-" + randomSuffix;
        String mockTxnId = provider + "-" + timestamp + "-" + randomSuffix;

        Payment payment = Payment.builder()
                .booking(booking)
                .provider(provider)
                .providerTxnId(mockTxnId)
                .idempotencyKey(idempotencyKey)
                .amount(booking.getTotalAmount())
                .status("INITIATED")
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        String sandboxPaymentUrl = String.format("/api/v1/payments/sandbox-gateway?paymentId=%d&provider=%s",
                savedPayment.getId(), provider);

        log.info("Initiated sandbox payment for booking {} via {} (idempotencyKey={})",
                booking.getBookingCode(), provider, idempotencyKey);

        return mapToDto(savedPayment, sandboxPaymentUrl);
    }

    /**
     * Xử lý Webhook / IPN từ cổng thanh toán với cơ chế Idempotency chống gọi trùng lặp.
     */
    public PaymentWebhookResponseDto handleWebhook(PaymentWebhookRequestDto webhook) {
        String idempotencyKey = webhook.idempotencyKey();
        String provider = webhook.provider().toUpperCase();
        String providerTxnId = webhook.providerTxnId();

        // 1. Kiểm tra Idempotency theo idempotencyKey
        Optional<Payment> existingByIdempotency = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingByIdempotency.isPresent()) {
            Payment payment = existingByIdempotency.get();
            if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
                log.info("Idempotent webhook hit: Payment {} already processed with status {}",
                        payment.getId(), payment.getStatus());
                return new PaymentWebhookResponseDto(
                        true,
                        "Idempotent response: Webhook has already been processed previously",
                        payment.getBooking().getStatus(),
                        payment.getStatus(),
                        payment.getBooking().getBookingCode()
                );
            }
        }

        // 2. Kiểm tra Idempotency theo (provider, providerTxnId)
        Optional<Payment> existingByTxn = paymentRepository.findByProviderAndProviderTxnId(provider, providerTxnId);
        if (existingByTxn.isPresent()) {
            Payment payment = existingByTxn.get();
            if (!"INITIATED".equalsIgnoreCase(payment.getStatus())) {
                log.info("Idempotent webhook hit: Provider txn {} already processed", providerTxnId);
                return new PaymentWebhookResponseDto(
                        true,
                        "Idempotent response: Provider transaction already processed",
                        payment.getBooking().getStatus(),
                        payment.getStatus(),
                        payment.getBooking().getBookingCode()
                );
            }
        }

        // 3. Tìm đơn hàng
        Booking booking = bookingRepository.findByBookingCode(webhook.bookingCode())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + webhook.bookingCode()));

        // Tìm hoặc tạo Payment entity
        Payment payment = existingByIdempotency
                .or(() -> existingByTxn)
                .orElseGet(() -> paymentRepository.findFirstByBooking_BookingCodeOrderByCreatedAtDesc(booking.getBookingCode())
                        .orElseGet(() -> Payment.builder()
                                .booking(booking)
                                .provider(provider)
                                .amount(webhook.amount())
                                .idempotencyKey(idempotencyKey)
                                .build()));

        payment.setProvider(provider);
        payment.setProviderTxnId(providerTxnId);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setAmount(webhook.amount());

        String targetStatus = webhook.status().toUpperCase();
        if ("SUCCESS".equals(targetStatus)) {
            payment.setStatus("SUCCESS");
            booking.setStatus("PAID");
            bookingRepository.save(booking);

            // Kích hoạt gửi email xác nhận vé điện tử
            emailNotificationService.sendBookingConfirmationEmail(booking);
            log.info("Booking {} successfully marked as PAID. E-ticket dispatched.", booking.getBookingCode());
        } else {
            payment.setStatus("FAILED");
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);
            log.warn("Payment failed for booking {}. Marked as CANCELLED.", booking.getBookingCode());
        }

        paymentRepository.save(payment);

        return new PaymentWebhookResponseDto(
                true,
                "Webhook processed successfully. Booking status updated to " + booking.getStatus(),
                booking.getStatus(),
                payment.getStatus(),
                booking.getBookingCode()
        );
    }

    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentsByBookingCode(String bookingCode) {
        return paymentRepository.findByBooking_BookingCode(bookingCode).stream()
                .map(p -> mapToDto(p, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponseDto getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thanh toán: " + id));
        return mapToDto(payment, null);
    }

    private PaymentResponseDto mapToDto(Payment payment, String paymentUrl) {
        return new PaymentResponseDto(
                payment.getId(),
                payment.getBooking() != null ? payment.getBooking().getBookingCode() : null,
                payment.getProvider(),
                payment.getProviderTxnId(),
                payment.getIdempotencyKey(),
                payment.getAmount(),
                payment.getStatus(),
                paymentUrl,
                payment.getCreatedAt()
        );
    }
}
