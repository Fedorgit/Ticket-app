package com.seating.ports.in.command;

import lombok.Value;

@Value
public class CancelOrderCommand {
    Long   orderId;
    String userId;
}