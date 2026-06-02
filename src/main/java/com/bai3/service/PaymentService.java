package com.bai3.service;

import com.bai3.annotation.RequireManagerApproval;
import com.bai3.annotation.RequireOtp;
import com.bai3.dto.PaymentRequest;
import com.bai3.dto.PaymentResponse;
import com.bai3.dto.RefundRequest;
import com.bai3.entity.Transaction;
import com.bai3.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository transactionRepository;

    /**
     * Process domestic payment - No security annotation needed
     */
    @Transactional
    public PaymentResponse processDomesticPayment(PaymentRequest request) {
        log.info("Processing domestic payment: amount={}, currency={}", request.getAmount(), request.getCurrency());

        Transaction transaction = new Transaction();
        transaction.setTransactionCode("DOM" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setType("DOMESTIC");
        transaction.setStatus("SUCCESS");
        transaction.setTimestamp(System.currentTimeMillis());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return new PaymentResponse(
                savedTransaction.getTransactionCode(),
                savedTransaction.getAmount(),
                savedTransaction.getCurrency(),
                savedTransaction.getStatus(),
                "Domestic payment processed successfully"
        );
    }

    /**
     * Process international payment - Requires OTP validation via Aspect
     * NO logic for OTP validation here - handled by @RequireOtp Aspect
     */
    @Transactional
    @RequireOtp
    public PaymentResponse processInternationalPayment(PaymentRequest request) {
        log.info("Processing international payment: amount={}, currency={}", request.getAmount(), request.getCurrency());

        Transaction transaction = new Transaction();
        transaction.setTransactionCode("INTL" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setType("INTERNATIONAL");
        transaction.setStatus("SUCCESS");
        transaction.setTimestamp(System.currentTimeMillis());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return new PaymentResponse(
                savedTransaction.getTransactionCode(),
                savedTransaction.getAmount(),
                savedTransaction.getCurrency(),
                savedTransaction.getStatus(),
                "International payment processed successfully with OTP verification"
        );
    }

    /**
     * Process refund - Requires Manager approval via Aspect
     * NO logic for manager role check here - handled by @RequireManagerApproval Aspect
     */
    @Transactional
    @RequireManagerApproval
    public PaymentResponse processRefund(RefundRequest request) {
        log.info("Processing refund: transactionCode={}, amount={}", request.getTransactionCode(), request.getAmount());

        Transaction originalTransaction = transactionRepository.findByTransactionCode(request.getTransactionCode())
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + request.getTransactionCode()));

        Transaction refundTransaction = new Transaction();
        refundTransaction.setTransactionCode("REFUND" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        refundTransaction.setAmount(request.getAmount());
        refundTransaction.setCurrency(originalTransaction.getCurrency());
        refundTransaction.setType("REFUND");
        refundTransaction.setStatus("SUCCESS");
        refundTransaction.setTimestamp(System.currentTimeMillis());

        Transaction savedRefundTransaction = transactionRepository.save(refundTransaction);

        return new PaymentResponse(
                savedRefundTransaction.getTransactionCode(),
                savedRefundTransaction.getAmount(),
                savedRefundTransaction.getCurrency(),
                savedRefundTransaction.getStatus(),
                "Refund processed successfully with manager approval"
        );
    }
}

