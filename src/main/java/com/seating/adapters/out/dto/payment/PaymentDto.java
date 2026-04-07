package com.seating.adapters.out.dto.payment;

import com.seating.adapters.out.persistence.entity.payment.PaymentStatus;
import com.seating.adapters.out.dto.order.UserOrderDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class PaymentDto {
    private UserOrderDto orderDto;
    private PaymentStatus status;
    private BigDecimal amount;
    private String currency;
    private String provider;
    private String providerRef;
    private Instant createdAt;
    private Instant updatedAt;

}
