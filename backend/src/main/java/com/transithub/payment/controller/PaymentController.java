package com.transithub.payment.controller;

import com.transithub.payment.dto.CreatePaymentRequestDto;
import com.transithub.payment.dto.PaymentResponseDto;
import com.transithub.payment.dto.PaymentWebhookRequestDto;
import com.transithub.payment.dto.PaymentWebhookResponseDto;
import com.transithub.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payment Sandbox", description = "Quản lý thanh toán sandbox và Webhook Idempotency")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    @Operation(summary = "Khởi tạo thanh toán Sandbox (VNPay, MoMo, Stripe)")
    public ResponseEntity<PaymentResponseDto> initiatePayment(@Valid @RequestBody CreatePaymentRequestDto request) {
        PaymentResponseDto response = paymentService.initiatePayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/webhook")
    @Operation(summary = "Xử lý Webhook / IPN từ cổng thanh toán (Hỗ trợ Idempotency)")
    public ResponseEntity<PaymentWebhookResponseDto> handleWebhook(@Valid @RequestBody PaymentWebhookRequestDto webhook) {
        PaymentWebhookResponseDto response = paymentService.handleWebhook(webhook);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{paymentId}")
    @Operation(summary = "Lấy thông tin chi tiết giao dịch thanh toán theo ID")
    public ResponseEntity<PaymentResponseDto> getPaymentById(@PathVariable Long paymentId) {
        PaymentResponseDto response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/booking/{bookingCode}")
    @Operation(summary = "Lấy lịch sử giao dịch thanh toán theo mã đơn vé")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsByBookingCode(@PathVariable String bookingCode) {
        List<PaymentResponseDto> responses = paymentService.getPaymentsByBookingCode(bookingCode);
        return ResponseEntity.ok(responses);
    }

    @GetMapping(value = "/sandbox-gateway", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Giao diện mô phỏng cổng thanh toán Sandbox")
    public ResponseEntity<String> renderSandboxGateway(@RequestParam Long paymentId,
                                                       @RequestParam(defaultValue = "VNPAY") String provider) {
        PaymentResponseDto payment = paymentService.getPaymentById(paymentId);
        String html = """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <title>Sandbox Payment Gateway - %s</title>
                    <style>
                        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #0f172a; color: #f8fafc; display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; padding: 20px; }
                        .card { background: #1e293b; border-radius: 16px; border: 1px solid #334155; max-width: 480px; width: 100%%; padding: 32px; box-shadow: 0 20px 40px rgba(0,0,0,0.5); }
                        .title { font-size: 20px; font-weight: 700; margin-bottom: 20px; color: #38bdf8; text-align: center; }
                        .info-row { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #334155; font-size: 14px; }
                        .info-row span { color: #94a3b8; }
                        .info-row strong { color: #f1f5f9; }
                        .btn-group { display: flex; gap: 12px; margin-top: 28px; }
                        button { flex: 1; padding: 14px; border: none; border-radius: 10px; font-weight: 600; cursor: pointer; transition: 0.2s; font-size: 15px; }
                        .btn-pay { background: #0284c7; color: white; }
                        .btn-pay:hover { background: #0369a1; }
                        .btn-cancel { background: #334155; color: #cbd5e1; }
                        .btn-cancel:hover { background: #475569; }
                        .badge { background: #0284c7; color: white; padding: 3px 8px; border-radius: 6px; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <div class="title">Mô Phỏng Cổng Thanh Toán <span class="badge">%s</span></div>
                        <div class="info-row"><span>Mã đơn đặt vé:</span><strong>%s</strong></div>
                        <div class="info-row"><span>Mã giao dịch:</span><strong>%s</strong></div>
                        <div class="info-row"><span>Idempotency Key:</span><strong style="font-family: monospace; font-size: 11px;">%s</strong></div>
                        <div class="info-row"><span>Số tiền:</span><strong style="color: #38bdf8; font-size: 18px;">%s đ</strong></div>
                        <div class="info-row"><span>Trạng thái:</span><strong>%s</strong></div>
                        
                        <div class="btn-group">
                            <button class="btn-cancel" onclick="submitWebhook('FAILED')">✕ Hủy thanh toán</button>
                            <button class="btn-pay" onclick="submitWebhook('SUCCESS')">✓ Giả lập Thành công</button>
                        </div>
                    </div>
                    <script>
                        function submitWebhook(status) {
                            fetch('/api/v1/payments/webhook', {
                                method: 'POST',
                                headers: { 'Content-Type': 'application/json' },
                                body: JSON.stringify({
                                    provider: '%s',
                                    providerTxnId: '%s',
                                    idempotencyKey: '%s',
                                    bookingCode: '%s',
                                    amount: %s,
                                    status: status
                                })
                            }).then(r => r.json()).then(data => {
                                alert('Kết quả: ' + data.message);
                                window.location.href = '/api/v1/notifications/email/preview/' + '%s';
                            }).catch(err => alert('Lỗi: ' + err));
                        }
                    </script>
                </body>
                </html>
                """.formatted(
                payment.provider(),
                payment.provider(),
                payment.bookingCode(),
                payment.providerTxnId(),
                payment.idempotencyKey(),
                payment.amount(),
                payment.status(),
                payment.provider(),
                payment.providerTxnId(),
                payment.idempotencyKey(),
                payment.bookingCode(),
                payment.amount(),
                payment.bookingCode()
        );
        return ResponseEntity.ok(html);
    }
}
