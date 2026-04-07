package com.seating.adapters.out.dto.event;

import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import com.seating.adapters.out.dto.place.PlaceSeatDto;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EventSeatDto {
    private EventDto eventDto;
    private PlaceSeatDto placeSeatDto;
    private TicketType ticketTypeDto;
    private BigDecimal price;
    private String currency;

}
