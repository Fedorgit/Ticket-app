package com.seating.domain.service;

import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.entity.place.PlaceSeat;
import com.seating.adapters.out.persistence.entity.place.SeatCategory;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.mapper.EventCreateMapper;
import com.seating.adapters.out.persistence.mapper.EventMapper;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.adapters.out.specification.EventSpecifications;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.NotFoundException;
import com.seating.domain.exception.SeatAlreadyReservedException;
import com.seating.ports.in.command.AddSeatsCommand;
import com.seating.ports.in.command.CreateEventCommand;
import com.seating.ports.in.command.EditEventCommand;
import com.seating.ports.in.interfaces.*;
import com.seating.ports.in.query.EventFilterQuery;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EventService implements GetEventsPageUseCase,
//        GetEventUseCase,
        EditEventUseCase,
        CreateEventUseCase,
        DeleteEventUseCase,
        AddSeatsUseCase {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final EventStatusRepository eventStatusRepository;
    private final OrganizationRepository organizationRepository;
    private final PlaceRepository placeRepository;
    private final EventSeatRepository eventSeatRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final PlaceSeatRepository placeSeatRepository;
    private final SeatCategoryRepository seatCategoryRepository;

    private final UserRepository userRepository;
    private final EventCreateMapper mapper;

    @Override
    public String createEvent(CreateEventCommand command) {

        User organizer = userRepository.findById(command.getOrganizerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Organizer not found: " + command.getOrganizerId()));

        Organization organization = null;
        if (command.getOrganizationId() != null) {
            organization = organizationRepository.findById(command.getOrganizationId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Organization not found: " + command.getOrganizationId()));
        }

        EventStatus status = eventStatusRepository.findByName(command.getStatus())
                .orElseThrow(() -> new EntityNotFoundException(
                        "EventStatus not found: " + command.getStatus()));

        Place place = placeRepository.save(mapper.toPlaceEntity(command.getPlace()));

        Event event = mapper.toEntity(command, organizer, organization, status, place);
        eventRepository.save(event);

        return event.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventForPagesDto> getEventsPage(EventFilterQuery filter, Pageable pageable) {
        Specification<Event> spec = EventSpecifications.buildFilter(filter);
        return eventRepository.findAll(spec, pageable)
                .map(eventMapper::toDtoForPages);
    }


//    @Override
//    public EventDto getEvent(String id) {
//        return eventRepository.findById(id).map(eventMapper::toDto)
//                .orElseThrow(()->new EntityNotFoundException("Event not found"));
//    }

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

    @Override
    @Transactional
    public void deleteEvent(String eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found: " + eventId));
        eventRepository.delete(event);
    }

    @Override
    @Transactional
    public void addSeats(AddSeatsCommand command) {
        Event event = eventRepository.findById(command.getEventId())
                .orElseThrow(() -> new NotFoundException(
                        "Event not found: " + command.getEventId()));

//        if (!event.getOrganizer().getId().equals(command.getRequesterId())) {
//            throw new AccessDeniedException("You are not the organizer of this event");
//        }

        Place place = event.getPlace();

        List<EventSeat> eventSeats = command.getSeats().stream().map(item -> {
            SeatCategory category = seatCategoryRepository.findByName(item.getCategory())
                    .orElseThrow(() -> new NotFoundException(
                            "SeatCategory not found: " + item.getCategory()));

            TicketType ticketType = ticketTypeRepository.findByName(item.getTicketType())
                    .orElseThrow(() -> new NotFoundException(
                            "TicketType not found: " + item.getTicketType()));

            // Создаём PlaceSeat для зала этого события
            PlaceSeat placeSeat = new PlaceSeat();
            placeSeat.setPlace(place);
            placeSeat.setCategory(category);
            placeSeat.setSection(item.getSection());
            placeSeat.setRowNumber(item.getRowNumber());
            placeSeat.setSeatNumber(item.getSeatNumber());
            PlaceSeat savedPlaceSeat = placeSeatRepository.save(placeSeat);

            // Создаём EventSeat на основе сохранённого PlaceSeat
            EventSeat eventSeat = new EventSeat();
            eventSeat.setEvent(event);
            eventSeat.setSeat(savedPlaceSeat);
            eventSeat.setTicketType(ticketType);
            eventSeat.setPrice(item.getPrice());
            eventSeat.setCurrency(item.getCurrency() != null ? item.getCurrency() : "BYN");

            return eventSeat;
        }).toList();

        eventSeatRepository.saveAll(eventSeats);
    }


}