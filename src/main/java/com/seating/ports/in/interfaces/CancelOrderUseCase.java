package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.CancelOrderCommand;

public interface CancelOrderUseCase {
    void cancelOrder(CancelOrderCommand command);
}