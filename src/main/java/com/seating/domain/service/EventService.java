package com.seating.domain.service;

import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.mapper.EventMapper;
import com.seating.adapters.out.persistence.repository.EventRepository;
import com.seating.adapters.out.specification.EventSpecifications;
import com.seating.ports.in.interfaces.GetEventUseCase;
import com.seating.ports.in.interfaces.GetEventsPageUseCase;
import com.seating.ports.in.query.EventFilterQuery;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventService implements GetEventsPageUseCase, GetEventUseCase {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<EventForPagesDto> getEventsPage(EventFilterQuery filter, Pageable pageable) {
        Specification<Event> spec = EventSpecifications.buildFilter(filter);
        return eventRepository.findAll(spec, pageable)
                .map(eventMapper::toDtoForPages);
    }


    @Override
    public EventDto getEvent(String id) {
        return eventRepository.findById(id).map(eventMapper::toDto)
                .orElseThrow(()->new EntityNotFoundException("Event not found"));
    }
}