package com.ecommerce.saga.dto;

import com.ecommerce.saga.entity.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SagaExecutionResponse {

    private String sagaId;
    private String orderNumber;
    private SagaStatus status;
    private String failureReason;
}
