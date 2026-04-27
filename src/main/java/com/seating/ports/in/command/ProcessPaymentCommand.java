package com.seating.ports.in.command;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import java.math.BigDecimal;

@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
@Value
public class ProcessPaymentCommand {
    Long     orderId;
    String     userId;
    BigDecimal amount;
    String     currency;
    String     provider;
    String     providerRef;
}