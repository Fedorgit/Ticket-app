package com.seating.domain.service;

import com.seating.adapters.out.persistence.entity.payment.Payment;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.NotFoundException;
import com.seating.ports.in.command.ProcessPaymentCommand;
import com.seating.ports.in.interfaces.ProcessPaymentUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService implements ProcessPaymentUseCase {

    private final UserOrderRepository    userOrderRepository;
    private final OrderStatusRepository  orderStatusRepository;
    private final PaymentRepository      paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final TicketRepository       ticketRepository;

    @Override
    public String processPayment(ProcessPaymentCommand command) {
        var order = userOrderRepository.findById(command.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

//        if (!order.getUser().getId().equals(command.getUserId())) {
//            throw new AccessDeniedException("Access denied");
//        }
        if (!"unpaid".equals(order.getStatus().getName())) {
            throw new BusinessException("Order is already processed");
        }

        Instant now = Instant.now();

        var successStatus = paymentStatusRepository.findByName("success").orElseThrow();

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setStatus(successStatus);
        payment.setAmount(command.getAmount());
        payment.setCurrency(command.getCurrency());
        payment.setProvider(command.getProvider());
        payment.setProviderRef(command.getProviderRef());
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);
        paymentRepository.save(payment);

        order.setStatus(orderStatusRepository.findByName("paid").orElseThrow());
        userOrderRepository.save(order);

        Ticket ticket = new Ticket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setOrder(order);
        ticket.setEventSeat(order.getReservation().getEventSeat());
        ticket.setUser(order.getUser());
        ticket.setIssuedAt(now);
        ticket.setIsUsed(false);
        ticketRepository.save(ticket);

        return ticket.getId();
    }
}