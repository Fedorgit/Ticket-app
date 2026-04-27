package com.seating.domain.service;

import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.reservation.Reservation;
import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.NotFoundException;
import com.seating.domain.exception.SeatAlreadyReservedException;
import com.seating.ports.in.command.CancelOrderCommand;
import com.seating.ports.in.command.CreateOrderCommand;
import com.seating.ports.in.interfaces.CancelOrderUseCase;
import com.seating.ports.in.interfaces.CreateOrderUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService implements CreateOrderUseCase, CancelOrderUseCase {

    private final EventSeatRepository          eventSeatRepository;
    private final ReservationRepository        reservationRepository;
    private final ReservationStatusRepository  reservationStatusRepository;
    private final UserOrderRepository          userOrderRepository;
    private final OrderStatusRepository        orderStatusRepository;
    private final UserRepository               userRepository;

    @Override
    public Long createOrder(CreateOrderCommand command) {
        var eventSeat = eventSeatRepository.findById(command.getEventSeatId())
                .orElseThrow(() -> new NotFoundException("EventSeat not found"));

        if (!"sales_open".equals(eventSeat.getEvent().getStatus().getName())) {
            throw new BusinessException("Sales are not open for this event");
        }

        boolean occupied = reservationRepository
                .existsByEventSeat_IdAndStatus_NameAndExpiresAtAfter(
                        command.getEventSeatId(), "occupied", Instant.now());
        if (occupied) {
            throw new SeatAlreadyReservedException("Seat is already reserved");
        }

        var user = userRepository.getReferenceById(command.getUserId());

        ReservationStatus occupiedStatus = reservationStatusRepository.findByName("occupied")
                .orElse(new ReservationStatus());

        Instant now       = Instant.now();
        Instant expiresAt = now.plus(15, ChronoUnit.MINUTES);

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setEventSeat(eventSeat);
        reservation.setStatus(occupiedStatus);
        reservation.setCreatedAt(now);
        reservation.setExpiresAt(expiresAt);
        reservationRepository.save(reservation);

        OrderStatus unpaid = orderStatusRepository.findByName("unpaid").orElseThrow();

        UserOrder order = new UserOrder();
        order.setUser(user);
        order.setReservation(reservation);
        order.setStatus(unpaid);
        order.setTotalAmount(eventSeat.getPrice());
        order.setCurrency(eventSeat.getCurrency());
        order.setCreatedAt(now);
        order.setExpiresAt(expiresAt);
        userOrderRepository.save(order);

        return order.getId();
    }

    @Override
    public void cancelOrder(CancelOrderCommand command) {
        var order = userOrderRepository.findById(command.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

//        if (!order.getUser().getId().equals(command.getUserId())) {
//            throw new AccessDeniedException("Access denied");
//        }
        if (!"unpaid".equals(order.getStatus().getName())) {
            throw new BusinessException("Only unpaid orders can be cancelled");
        }

        OrderStatus cancelled = orderStatusRepository.findByName("cancelled").orElseThrow();
        order.setStatus(cancelled);
        userOrderRepository.save(order);

        ReservationStatus free = reservationStatusRepository.findByName("free").orElseThrow();
        var reservation = order.getReservation();
        reservation.setStatus(free);
        reservationRepository.save(reservation);
    }
}