package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.ports.in.query.EventFilterQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GetEventsPageUseCase {
    Page<EventForPagesDto> getEventsPage(EventFilterQuery filter, Pageable pageable);
}