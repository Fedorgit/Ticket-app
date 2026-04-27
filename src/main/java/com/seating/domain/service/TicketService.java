package com.seating.domain.service;

import com.seating.adapters.out.dto.ticket.TicketDto;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.repository.TicketRepository;
import com.seating.ports.in.interfaces.GetTicketsUseCase;
import com.seating.ports.in.query.TicketHistoryQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService implements GetTicketsUseCase {

    private final TicketRepository ticketRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<TicketDto> getTickets(TicketHistoryQuery query) {
        PageRequest pageable = PageRequest.of(
                query.getPage(), query.getSize(),
                Sort.by(Sort.Direction.DESC, "issuedAt"));

        return ticketRepository
                .findByUserIdWithDetails(query.getUserId(), pageable)
                .map(this::toDto);
    }

    private TicketDto toDto(Ticket ticket) {
        var es    = ticket.getEventSeat();
        var event = es.getEvent();
        var place = event.getPlace();
        var seat  = es.getSeat();

        TicketDto dto = new TicketDto();
        dto.setTicketId(ticket.getId());
        dto.setEventId(event.getId());
        dto.setEventName(event.getName());
        dto.setEventBeginDate(event.getBeginDate());
        dto.setPlaceName(place.getName());
        dto.setPlaceCity(place.getCity());
        dto.setSection(seat.getSection());
        dto.setRowNumber(seat.getRowNumber());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setTicketType(es.getTicketType().getName());
        dto.setPrice(es.getPrice());
        dto.setCurrency(es.getCurrency());
        dto.setIssuedAt(ticket.getIssuedAt());
        dto.setIsUsed(ticket.getIsUsed());
        dto.setUsedAt(ticket.getUsedAt());

        return dto;
    }
}