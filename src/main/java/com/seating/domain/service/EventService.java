package com.seating.domain.service;

import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.mapper.EventMapper;
import com.seating.adapters.out.persistence.repository.EventRepository;
import com.seating.adapters.out.persistence.repository.EventStatusRepository;
import com.seating.adapters.out.persistence.repository.OrganizationRepository;
import com.seating.adapters.out.persistence.repository.PlaceRepository;
import com.seating.adapters.out.specification.EventSpecifications;
import com.seating.ports.in.command.EditEventCommand;
import com.seating.ports.in.interfaces.EditEventUseCase;
import com.seating.ports.in.interfaces.GetEventUseCase;
import com.seating.ports.in.interfaces.GetEventsPageUseCase;
import com.seating.ports.in.query.EventFilterQuery;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EventService implements GetEventsPageUseCase, GetEventUseCase, EditEventUseCase {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final EventStatusRepository eventStatusRepository;
    private final OrganizationRepository organizationRepository;
    private final PlaceRepository placeRepository;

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

    @Override
    public void editEvent(EditEventCommand cmd) {

        Event event = eventRepository.findById(cmd.getEventId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Event not found: " + cmd.getEventId()));

        // Только организатор может редактировать своё мероприятие
        if (!event.getOrganizer().getId().equals(cmd.getRequesterId())) {
            throw new AccessDeniedException("You are not the organizer of this event");
        }

        // Патчим только non-null поля
        if (cmd.getName() != null) {
            event.setName(cmd.getName());
        }
        if (cmd.getImageRef() != null) {
            event.setImageRef(cmd.getImageRef());
        }
        if (cmd.getBeginDate() != null) {
            event.setBeginDate(cmd.getBeginDate());
        }
        if (cmd.getEndDate() != null) {
            event.setEndDate(cmd.getEndDate());
        }
        if (cmd.getSalesStart() != null) {
            event.setSalesStart(cmd.getSalesStart());
        }
        if (cmd.getSalesEnd() != null) {
            event.setSalesEnd(cmd.getSalesEnd());
        }
        if (cmd.getStatus() != null) {
            EventStatus status = eventStatusRepository.findByName(cmd.getStatus())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "EventStatus not found: " + cmd.getStatus()));
            event.setStatus(status);
        }
        if (cmd.getOrganizationId() != null) {
            Organization org = organizationRepository.findById(cmd.getOrganizationId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Organization not found: " + cmd.getOrganizationId()));
            event.setOrganization(org);
        }
        if (cmd.getPlaceId() != null) {
            Place place = placeRepository.findById(cmd.getPlaceId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Place not found: " + cmd.getPlaceId()));
            event.setPlace(place);
        }

    }
}