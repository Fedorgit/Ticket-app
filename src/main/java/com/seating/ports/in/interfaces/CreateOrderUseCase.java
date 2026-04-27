package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.CreateOrderCommand;

public interface CreateOrderUseCase {
    Long createOrder(CreateOrderCommand command);
}