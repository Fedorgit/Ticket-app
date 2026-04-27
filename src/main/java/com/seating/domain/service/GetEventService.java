package com.seating.domain.service;

import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventSeatInfoDto;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.mapper.EventMapper;
import com.seating.adapters.out.persistence.mapper.EventSeatMapper;
import com.seating.adapters.out.persistence.repository.EventRepository;
import com.seating.adapters.out.persistence.repository.EventSeatRepository;
import com.seating.adapters.out.persistence.repository.ReservationRepository;
import com.seating.domain.exception.NotFoundException;
import com.seating.ports.in.interfaces.GetEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GetEventService implements GetEventUseCase {

    private final EventRepository        eventRepository;
    private final EventSeatRepository    eventSeatRepository;
    private final ReservationRepository  reservationRepository;
    private final EventMapper            eventMapper;
    private final EventSeatMapper        eventSeatMapper;

    @Override
    @Transactional(readOnly = true)
    public EventDto getEvent(String id) {
        var event = eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Event not found: " + id));

        EventDto dto = eventMapper.toDto(event);

        List<EventSeat> seats       = eventSeatRepository.findByEvent_Id(id);
        Set<Long>       occupiedIds = reservationRepository.findOccupiedSeatIdsByEventId(id, Instant.now());

        dto.setSeats(seats.stream()
                .map(es -> {
                    EventSeatInfoDto seatDto = eventSeatMapper.toDto(es);
                    seatDto.setStatus(occupiedIds.contains(es.getId()) ? "occupied" : "free");
                    return seatDto;
                })
                .toList());

        return dto;
    }
}