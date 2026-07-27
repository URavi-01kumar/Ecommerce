package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.entity.PaymentMode;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.entity.PaymentTransaction;
import com.ecommerce.payment.repository.PaymentTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentTransactionRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private PaymentTransaction sampleTransaction;
    private PaymentRequest paymentRequest;

    @BeforeEach
    void setUp() {
        sampleTransaction = PaymentTransaction.builder()
                .id(1L)
                .transactionId("TXN-12345678")
                .orderId("ORD-5001")
                .idempotencyKey("IDEM-999")
                .amount(new BigDecimal("150.00"))
                .paymentMode(PaymentMode.CREDIT_CARD)
                .status(PaymentStatus.SUCCESS)
                .build();

        paymentRequest = PaymentRequest.builder()
                .orderId("ORD-5001")
                .idempotencyKey("IDEM-999")
                .amount(new BigDecimal("150.00"))
                .paymentMode(PaymentMode.CREDIT_CARD)
                .build();
    }

    @Test
    void processPayment_ShouldProcessNewPayment_WhenIdempotencyKeyIsNew() {
        when(paymentRepository.findByIdempotencyKey("IDEM-999")).thenReturn(Optional.empty());
        when(paymentRepository.save(any(PaymentTransaction.class))).thenReturn(sampleTransaction);

        PaymentResponse response = paymentService.processPayment(paymentRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(response.getTransactionId()).isEqualTo("TXN-12345678");
        verify(paymentRepository, times(1)).save(any(PaymentTransaction.class));
    }

    @Test
    void processPayment_ShouldReturnCachedTransaction_WhenDuplicateIdempotencyKey() {
        when(paymentRepository.findByIdempotencyKey("IDEM-999")).thenReturn(Optional.of(sampleTransaction));

        PaymentResponse response = paymentService.processPayment(paymentRequest);

        assertThat(response).isNotNull();
        assertThat(response.getTransactionId()).isEqualTo("TXN-12345678");
        verify(paymentRepository, never()).save(any(PaymentTransaction.class));
    }
}
