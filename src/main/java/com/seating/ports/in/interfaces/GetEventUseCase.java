package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.event.EventDto;

public interface GetEventUseCase {
    EventDto getEvent(String id);
}
