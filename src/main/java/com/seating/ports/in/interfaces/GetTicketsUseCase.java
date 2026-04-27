package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.ticket.TicketDto;
import org.springframework.data.domain.Page;
import com.seating.ports.in.query.TicketHistoryQuery;

public interface GetTicketsUseCase {
    Page<TicketDto> getTickets(TicketHistoryQuery query);
}