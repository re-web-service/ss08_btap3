package com.bai3.controller;

import com.bai3.dto.PaymentRequest;
import com.bai3.dto.PaymentResponse;
import com.bai3.dto.RefundRequest;
import com.bai3.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * POST /api/payments/domestic
     * Domestic payment without security checks
     */
    @PostMapping("/domestic")
    public ResponseEntity<PaymentResponse> processDomesticPayment(@RequestBody PaymentRequest request) {
        log.info("Received domestic payment request: {}", request);
        PaymentResponse response = paymentService.processDomesticPayment(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * POST /api/payments/international
     * International payment with OTP validation (Header: X-OTP)
     * Aspect handles OTP validation
     */
    @PostMapping("/international")
    public ResponseEntity<PaymentResponse> processInternationalPayment(@RequestBody PaymentRequest request) {
        log.info("Received international payment request: {}", request);
        PaymentResponse response = paymentService.processInternationalPayment(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * POST /api/payments/refund
     * Refund request with manager approval check (Header: X-Role)
     * Aspect handles manager role validation
     */
    @PostMapping("/refund")
    public ResponseEntity<PaymentResponse> processRefund(@Valid @RequestBody RefundRequest request) {
        log.info("Received refund request: {}", request);
        PaymentResponse response = paymentService.processRefund(request);
        return ResponseEntity.ok(response);
    }
}

