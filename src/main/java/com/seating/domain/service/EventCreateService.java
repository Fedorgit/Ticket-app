//package com.seating.domain.service;
//
//
//import com.seating.adapters.out.persistence.entity.event.Event;
//import com.seating.adapters.out.persistence.entity.event.EventStatus;
//import com.seating.adapters.out.persistence.entity.organization.Organization;
//import com.seating.adapters.out.persistence.entity.place.Place;
//import com.seating.adapters.out.persistence.entity.user.User;
//import com.seating.adapters.out.persistence.mapper.EventCreateMapper;
//import com.seating.adapters.out.persistence.repository.*;
//import com.seating.ports.in.command.CreateEventCommand;
//import com.seating.ports.in.interfaces.CreateEventUseCase;
//import jakarta.persistence.EntityNotFoundException;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class EventCreateService implements CreateEventUseCase {
//
//    private final EventRepository eventRepository;
//    private final UserRepository userRepository;
//    private final OrganizationRepository organizationRepository;
//    private final EventStatusRepository eventStatusRepository;
//    private final PlaceRepository placeRepository;
//    private final EventCreateMapper mapper;
//
//    @Override
//    public String createEvent(CreateEventCommand command) {
//
//        User organizer = userRepository.findById(command.getOrganizerId())
//                .orElseThrow(() -> new EntityNotFoundException(
//                        "Organizer not found: " + command.getOrganizerId()));
//
//        Organization organization = null;
//        if (command.getOrganizationId() != null) {
//            organization = organizationRepository.findById(command.getOrganizationId())
//                    .orElseThrow(() -> new EntityNotFoundException(
//                            "Organization not found: " + command.getOrganizationId()));
//        }
//
//        EventStatus status = eventStatusRepository.findByName(command.getStatus())
//                .orElseThrow(() -> new EntityNotFoundException(
//                        "EventStatus not found: " + command.getStatus()));
//
//        Place place = placeRepository.save(mapper.toPlaceEntity(command.getPlace()));
//
//        Event event = mapper.toEntity(command, organizer, organization, status, place);
//        eventRepository.save(event);
//
//        return event.getId();
//    }
//}
