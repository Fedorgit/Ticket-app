package com.seating;

import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.entity.place.PlaceSeat;
import com.seating.adapters.out.persistence.entity.place.SeatCategory;
import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.mapper.EventCreateMapper;
import com.seating.adapters.out.persistence.mapper.EventMapper;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.NotFoundException;
import com.seating.domain.service.EventService;
import com.seating.ports.in.command.AddSeatsCommand;
import com.seating.ports.in.command.EditEventCommand;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock private EventRepository        eventRepository;
    @Mock private EventMapper            eventMapper;
    @Mock private EventStatusRepository  eventStatusRepository;
    @Mock private OrganizationRepository organizationRepository;
    @Mock private PlaceRepository        placeRepository;
    @Mock private EventSeatRepository    eventSeatRepository;
    @Mock private TicketTypeRepository   ticketTypeRepository;
    @Mock private PlaceSeatRepository    placeSeatRepository;
    @Mock private SeatCategoryRepository seatCategoryRepository;
    @Mock private UserRepository         userRepository;
    @Mock private EventCreateMapper      mapper;

    @InjectMocks
    private EventService eventService;

    // ── shared fixtures ──────────────────────────────────────────────────────

    private Event makeEvent(String organizerId) {
        User organizer = new User();
        organizer.setId(organizerId);

        Place place = new Place();
        place.setId(1);

        EventStatus status = new EventStatus();
        status.setName("sales_open");

        Event event = new Event();
        event.setId("event-1");
        event.setName("Original name");
        event.setOrganizer(organizer);
        event.setStatus(status);
        event.setPlace(place);
        return event;
    }

    // ── editEvent ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("editEvent")
    class EditEvent {

        @Test
        @DisplayName("патчит только переданные non-null поля")
        void patchesOnlyNonNullFields() {
            Event event = makeEvent("org-1");
            when(eventRepository.findById("event-1")).thenReturn(Optional.of(event));

            EditEventCommand cmd = EditEventCommand.builder()
                    .eventId("event-1")
                    .requesterId("org-1")
                    .name("Updated name")
                    // остальные поля не указываем → будут null
                    .build();

            eventService.editEvent(cmd);

            assertThat(event.getName()).isEqualTo("Updated name");
            // статус не должен был измениться
            assertThat(event.getStatus().getName()).isEqualTo("sales_open");
            verifyNoInteractions(eventStatusRepository);
        }


        @Test
        @DisplayName("меняет статус если он передан")
        void changesStatus() {
            Event event = makeEvent("org-1");
            when(eventRepository.findById("event-1")).thenReturn(Optional.of(event));

            EventStatus closed = new EventStatus();
            closed.setName("sales_closed");
            when(eventStatusRepository.findByName("sales_closed"))
                    .thenReturn(Optional.of(closed));

            EditEventCommand cmd = EditEventCommand.builder()
                    .eventId("event-1")
                    .requesterId("org-1")
                    .status("sales_closed")
                    .build();

            eventService.editEvent(cmd);

            assertThat(event.getStatus().getName()).isEqualTo("sales_closed");
        }


        @Test
        @DisplayName("бросает AccessDeniedException если редактирует не владелец")
        void accessDenied() {
            when(eventRepository.findById("event-1"))
                    .thenReturn(Optional.of(makeEvent("org-1")));

            EditEventCommand cmd = EditEventCommand.builder()
                    .eventId("event-1")
                    .requesterId("other-user")
                    .name("Hacked name")
                    .build();

            assertThatThrownBy(() -> eventService.editEvent(cmd))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("not the organizer");
        }


        @Test
        @DisplayName("бросает EntityNotFoundException если событие не найдено")
        void eventNotFound() {
            when(eventRepository.findById("missing")).thenReturn(Optional.empty());

            EditEventCommand cmd = EditEventCommand.builder()
                    .eventId("missing")
                    .requesterId("org-1")
                    .build();

            assertThatThrownBy(() -> eventService.editEvent(cmd))
                    .isInstanceOf(EntityNotFoundException.class);
        }

        // ── deleteEvent ──────────────────────────────────────────────────────────

        @Nested
        @DisplayName("deleteEvent")
        class DeleteEvent {

            @Test
            @DisplayName("успешно удаляет событие")
            void success() {
                Event event = makeEvent("org-1");
                when(eventRepository.findById("event-1")).thenReturn(Optional.of(event));

                eventService.deleteEvent("event-1");

                verify(eventRepository).delete(event);
            }

            @Test
            @DisplayName("бросает EntityNotFoundException если событие не найдено")
            void notFound() {
                when(eventRepository.findById("missing")).thenReturn(Optional.empty());

                assertThatThrownBy(() -> eventService.deleteEvent("missing"))
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessageContaining("Event not found");
            }
        }

        // ── addSeats ─────────────────────────────────────────────────────────────

        @Nested
        @DisplayName("addSeats")
        class AddSeats {

            private AddSeatsCommand makeCommand() {
                AddSeatsCommand.SeatItem item = AddSeatsCommand.SeatItem.builder()
                        .section("A")
                        .rowNumber("1")
                        .seatNumber("5")
                        .category("STANDARD")
                        .ticketType("STANDARD")
                        .price(BigDecimal.valueOf(50))
                        .currency("BYN")
                        .build();

                return AddSeatsCommand.builder()
                        .eventId("event-1")
                        .requesterId("org-1")
                        .seats(List.of(item))
                        .build();
            }

            @Test
            @DisplayName("создаёт PlaceSeat и EventSeat для каждого места")
            void success() {
                Event event = makeEvent("org-1");
                when(eventRepository.findById("event-1")).thenReturn(Optional.of(event));

                SeatCategory category = new SeatCategory();
                category.setName("STANDARD");
                when(seatCategoryRepository.findByName("STANDARD")).thenReturn(Optional.of(category));

                TicketType ticketType = new TicketType();
                ticketType.setName("STANDARD");
                when(ticketTypeRepository.findByName("STANDARD")).thenReturn(Optional.of(ticketType));

                PlaceSeat savedPlaceSeat = new PlaceSeat();
                savedPlaceSeat.setId(100);
                when(placeSeatRepository.save(any())).thenReturn(savedPlaceSeat);

                eventService.addSeats(makeCommand());

                // PlaceSeat сохранён с правильными данными
                ArgumentCaptor<PlaceSeat> psCaptor = ArgumentCaptor.forClass(PlaceSeat.class);
                verify(placeSeatRepository).save(psCaptor.capture());
                PlaceSeat ps = psCaptor.getValue();
                assertThat(ps.getSection()).isEqualTo("A");
                assertThat(ps.getRowNumber()).isEqualTo("1");
                assertThat(ps.getSeatNumber()).isEqualTo("5");
                assertThat(ps.getPlace()).isEqualTo(event.getPlace());

                // EventSeat сохранён
                ArgumentCaptor<List<EventSeat>> esCaptor = ArgumentCaptor.forClass(List.class);
                verify(eventSeatRepository).saveAll(esCaptor.capture());
                List<EventSeat> seats = esCaptor.getValue();
                assertThat(seats).hasSize(1);
                assertThat(seats.get(0).getCurrency()).isEqualTo("BYN");
                assertThat(seats.get(0).getPrice()).isEqualByComparingTo("50");
            }

            @Test
            @DisplayName("использует BYN по умолчанию если валюта не передана")
            void defaultCurrency() {
                Event event = makeEvent("org-1");
                when(eventRepository.findById("event-1")).thenReturn(Optional.of(event));

                SeatCategory category = new SeatCategory();
                when(seatCategoryRepository.findByName(any())).thenReturn(Optional.of(category));
                TicketType ticketType = new TicketType();
                when(ticketTypeRepository.findByName(any())).thenReturn(Optional.of(ticketType));

                PlaceSeat savedPs = new PlaceSeat();
                when(placeSeatRepository.save(any())).thenReturn(savedPs);

                // передаём null currency
                AddSeatsCommand.SeatItem item = AddSeatsCommand.SeatItem.builder()
                        .section("B").rowNumber("2").seatNumber("3")
                        .category("VIP").ticketType("VIP")
                        .price(BigDecimal.valueOf(200))
                        .currency(null)
                        .build();
                AddSeatsCommand cmd = AddSeatsCommand.builder()
                        .eventId("event-1").requesterId("org-1")
                        .seats(List.of(item)).build();

                eventService.addSeats(cmd);

                ArgumentCaptor<List<EventSeat>> captor = ArgumentCaptor.forClass(List.class);
                verify(eventSeatRepository).saveAll(captor.capture());
                assertThat(captor.getValue().get(0).getCurrency()).isEqualTo("BYN");
            }

            @Test
            @DisplayName("бросает NotFoundException если событие не найдено")
            void eventNotFound() {
                when(eventRepository.findById("missing")).thenReturn(Optional.empty());

                AddSeatsCommand cmd = AddSeatsCommand.builder()
                        .eventId("missing").requesterId("org-1").seats(List.of()).build();

                assertThatThrownBy(() -> eventService.addSeats(cmd))
                        .isInstanceOf(NotFoundException.class);
            }

            @Test
            @DisplayName("бросает NotFoundException если категория не найдена")
            void categoryNotFound() {
                when(eventRepository.findById("event-1"))
                        .thenReturn(Optional.of(makeEvent("org-1")));
                when(seatCategoryRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

                AddSeatsCommand.SeatItem item = AddSeatsCommand.SeatItem.builder()
                        .section("A").rowNumber("1").seatNumber("1")
                        .category("UNKNOWN").ticketType("STANDARD")
                        .price(BigDecimal.TEN).currency("BYN").build();
                AddSeatsCommand cmd = AddSeatsCommand.builder()
                        .eventId("event-1").requesterId("org-1").seats(List.of(item)).build();

                assertThatThrownBy(() -> eventService.addSeats(cmd))
                        .isInstanceOf(NotFoundException.class)
                        .hasMessageContaining("SeatCategory not found");
            }
        }

}}
