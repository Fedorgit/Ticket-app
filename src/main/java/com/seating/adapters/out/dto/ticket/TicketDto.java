package com.seating.adapters.out.dto.ticket;

import com.seating.adapters.out.dto.event.EventSeatDto;
import com.seating.adapters.out.dto.order.UserOrderDto;
import com.seating.adapters.out.dto.user.UserDto;
import lombok.Data;

import java.time.Instant;

@Data
public class TicketDto {

    private UserOrderDto order;
    private EventSeatDto eventSeatDto;
    private UserDto userDto;
    private Instant issuedAt;
    private Boolean isUsed;
    private Instant usedAt;

}
