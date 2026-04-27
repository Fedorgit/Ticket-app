package com.seating.ports.in.interfaces;

import com.seating.ports.in.command.ProcessPaymentCommand;

public interface ProcessPaymentUseCase {
    /** @return id выданного билета */
    String processPayment(ProcessPaymentCommand command);
}