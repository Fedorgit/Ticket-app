package com.seating.adapters.out.dto.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProcessPaymentDto {
    @NotNull
    private Long       orderId;
    @NotNull
    private BigDecimal amount;
    @NotNull @Size(max = 3)
    private String     currency;
    @Size(max = 50)
    private String     provider;
    @Size(max = 255)
    private String     providerRef;
}