package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.entity.PaymentTransaction;
import com.ecommerce.payment.exception.PaymentProcessingException;
import com.ecommerce.payment.exception.ResourceNotFoundException;
import com.ecommerce.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // Idempotency Check: Return cached response if idempotency key was already processed
        Optional<PaymentTransaction> existing = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existing.isPresent()) {
            return mapToResponse(existing.get());
        }

        // Simulate payment authorization (e.g. Reject payments ending with amount 999.00 for testing failure compensation)
        boolean isSuccess = request.getAmount().doubleValue() != 999.00;

        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .orderId(request.getOrderId())
                .idempotencyKey(request.getIdempotencyKey())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .status(isSuccess ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                .failureReason(isSuccess ? null : "Simulated payment gateway refusal")
                .build();

        PaymentTransaction saved = paymentRepository.save(transaction);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(RefundRequest request) {
        PaymentTransaction transaction = paymentRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + request.getTransactionId()));

        if (transaction.getStatus() == PaymentStatus.REFUNDED) {
            return mapToResponse(transaction); // Idempotent refund
        }

        transaction.setStatus(PaymentStatus.REFUNDED);
        PaymentTransaction updated = paymentRepository.save(transaction);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(String orderId) {
        PaymentTransaction transaction = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order ID: " + orderId));

        return mapToResponse(transaction);
    }

    private PaymentResponse mapToResponse(PaymentTransaction transaction) {
        return PaymentResponse.builder()
                .transactionId(transaction.getTransactionId())
                .orderId(transaction.getOrderId())
                .amount(transaction.getAmount())
                .paymentMode(transaction.getPaymentMode())
                .status(transaction.getStatus())
                .failureReason(transaction.getFailureReason())
                .build();
    }
}
