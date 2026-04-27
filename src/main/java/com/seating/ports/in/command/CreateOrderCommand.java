package com.seating.ports.in.command;

import lombok.*;

@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
@Value
public class CreateOrderCommand {
    String userId;
    Long   eventSeatId;
}