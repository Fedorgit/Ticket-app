package com.seating.domain.service;

import com.seating.adapters.out.dto.order.OrderHistoryDto;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.repository.TicketRepository;
import com.seating.adapters.out.persistence.repository.UserOrderRepository;
import com.seating.ports.in.interfaces.GetOrderHistoryUseCase;
import com.seating.ports.in.query.OrderHistoryQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderHistoryService implements GetOrderHistoryUseCase {

    private final UserOrderRepository userOrderRepository;
    private final TicketRepository    ticketRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<OrderHistoryDto> getOrderHistory(OrderHistoryQuery query) {
        PageRequest pageable = PageRequest.of(
                query.getPage(), query.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<UserOrder> orders = userOrderRepository
                .findByUserIdWithDetails(query.getUserId(), pageable);

        Set<Long> orderIds = orders.stream()
                .map(UserOrder::getId)
                .collect(Collectors.toSet());

        Map<Long, String> ticketByOrderId = ticketRepository.findByOrderIdIn(orderIds)
                .stream()
                .collect(Collectors.toMap(t -> t.getOrder().getId(), Ticket::getId));

        return orders.map(order -> toDto(order, ticketByOrderId.get(order.getId())));
    }

    private OrderHistoryDto toDto(UserOrder order, String ticketId) {
        var seat  = order.getReservation().getEventSeat();
        var event = seat.getEvent();
        var place = seat.getSeat();

        OrderHistoryDto dto = new OrderHistoryDto();
        dto.setOrderId(order.getId());
        dto.setEventId(event.getId());
        dto.setEventName(event.getName());
        dto.setEventBeginDate(event.getBeginDate());
        dto.setSection(place.getSection());
        dto.setRowNumber(place.getRowNumber());
        dto.setSeatNumber(place.getSeatNumber());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCurrency(order.getCurrency());
        dto.setOrderStatus(order.getStatus().getName());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setTicketId(ticketId);

        return dto;
    }
}