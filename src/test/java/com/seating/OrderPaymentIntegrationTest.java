package com.seating;

import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.payment.PaymentStatus;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.entity.place.PlaceSeat;
import com.seating.adapters.out.persistence.entity.place.SeatCategory;
import com.seating.adapters.out.persistence.entity.reservation.Reservation;
import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import com.seating.adapters.out.persistence.entity.user.Role;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.SeatAlreadyReservedException;
import com.seating.domain.service.OrderService;
import com.seating.domain.service.PaymentService;
import com.seating.ports.in.command.CancelOrderCommand;
import com.seating.ports.in.command.CreateOrderCommand;
import com.seating.ports.in.command.ProcessPaymentCommand;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderPaymentIntegrationTest {

    // ── Testcontainers — реальная PostgreSQL ─────────────────────────────────

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Liquibase запустится сам и накатит все миграции
    }

    // ── Spring beans ─────────────────────────────────────────────────────────

    @Autowired private OrderService   orderService;
    @Autowired private PaymentService paymentService;

    @Autowired private UserRepository              userRepository;
    @Autowired private RoleRepository              roleRepository;
    @Autowired private EventRepository             eventRepository;
    @Autowired private EventStatusRepository       eventStatusRepository;
    @Autowired private EventSeatRepository         eventSeatRepository;
    @Autowired private PlaceRepository             placeRepository;
    @Autowired private PlaceSeatRepository         placeSeatRepository;
    @Autowired private SeatCategoryRepository      seatCategoryRepository;
    @Autowired private TicketTypeRepository        ticketTypeRepository;
    @Autowired private ReservationRepository       reservationRepository;
    @Autowired private ReservationStatusRepository reservationStatusRepository;
    @Autowired private OrderStatusRepository       orderStatusRepository;
    @Autowired private PaymentStatusRepository     paymentStatusRepository;
    @Autowired private UserOrderRepository         userOrderRepository;
    @Autowired private TicketRepository            ticketRepository;

    // ── test state shared between ordered tests ──────────────────────────────

    static Long  createdOrderId;
    static String createdTicketId;

    // ── setUp: persist minimum required reference data ────────────────────────

    private User      testUser;
    private EventSeat testEventSeat;

    @BeforeEach
    void setUp() {
        // справочники — Liquibase должен был уже вставить их,
        // но на случай пустой БД создаём через findOrCreate
        ensureReferenceData();

        testUser      = ensureUser();
        testEventSeat = ensureEventSeat();
    }

    // ── Test 1: создание заказа ──────────────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("IT: createOrder — создаёт Reservation + UserOrder в БД")
    void createOrder_persistsReservationAndOrder() {
        CreateOrderCommand cmd = CreateOrderCommand.builder()
                .eventSeatId(testEventSeat.getId())
                .userId(testUser.getId())
                .build();

        Long orderId = orderService.createOrder(cmd);
        createdOrderId = orderId;

        assertThat(orderId).isNotNull();

        UserOrder order = userOrderRepository.findById(orderId).orElseThrow();
        assertThat(order.getStatus().getName()).isEqualTo("unpaid");
        assertThat(order.getTotalAmount()).isEqualByComparingTo(testEventSeat.getPrice());
        assertThat(order.getCurrency()).isEqualTo(testEventSeat.getCurrency());
        assertThat(order.getExpiresAt()).isAfter(Instant.now());

        Reservation reservation = order.getReservation();
        assertThat(reservation).isNotNull();
        assertThat(reservation.getStatus().getName()).isEqualTo("occupied");
        assertThat(reservation.getEventSeat().getId()).isEqualTo(testEventSeat.getId());
    }


    // ── Test 2: дублирующее бронирование ────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("IT: createOrder — бросает SeatAlreadyReservedException при дубле")
    void createOrder_throwsWhenSeatOccupied() {
        CreateOrderCommand cmd = CreateOrderCommand.builder()
                .eventSeatId(testEventSeat.getId())
                .userId(testUser.getId())
                .build();

        assertThatThrownBy(() -> orderService.createOrder(cmd))
                .isInstanceOf(SeatAlreadyReservedException.class);
    }


    // ── Test 3: оплата заказа ────────────────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("IT: processPayment — создаёт Payment и Ticket, меняет статус заказа")
    void processPayment_createsPaymentAndTicket() {
        assertThat(createdOrderId).isNotNull();

        ProcessPaymentCommand cmd = ProcessPaymentCommand.builder()
                .orderId(createdOrderId)
                .userId(testUser.getId())
                .amount(testEventSeat.getPrice())
                .currency("BYN")
                .provider("stripe")
                .providerRef("pi_" + UUID.randomUUID())
                .build();

        String ticketId = paymentService.processPayment(cmd);
        createdTicketId = ticketId;

        // Заказ paid
        UserOrder order = userOrderRepository.findById(createdOrderId).orElseThrow();
        assertThat(order.getStatus().getName()).isEqualTo("paid");

        // Билет создан
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();
        assertThat(ticket.getIsUsed()).isFalse();
        assertThat(ticket.getIssuedAt()).isNotNull();
        assertThat(ticket.getUser().getId()).isEqualTo(testUser.getId());
    }


    // ── Test 4: повторная оплата ─────────────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("IT: processPayment — бросает BusinessException для уже оплаченного заказа")
    void processPayment_throwsWhenAlreadyPaid() {
        assertThat(createdOrderId).isNotNull();

        ProcessPaymentCommand cmd = ProcessPaymentCommand.builder()
                .orderId(createdOrderId)
                .userId(testUser.getId())
                .amount(BigDecimal.valueOf(50))
                .currency("BYN")
                .provider("stripe")
                .providerRef("pi_duplicate")
                .build();

        assertThatThrownBy(() -> paymentService.processPayment(cmd))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already processed");
    }


    // ── Test 5: отмена заказа ────────────────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("IT: cancelOrder — переводит заказ в cancelled, место в free")
    void cancelOrder_setsStatusAndFreesReservation() {
        // создаём свежий заказ для отмены (прежний уже оплачен)
        EventSeat freshSeat = ensureExtraEventSeat();

        CreateOrderCommand createCmd = CreateOrderCommand.builder()
                .eventSeatId(freshSeat.getId())
                .userId(testUser.getId())
                .build();

        Long orderId = orderService.createOrder(createCmd);

        orderService.cancelOrder(new CancelOrderCommand(orderId, testUser.getId()));

        UserOrder order = userOrderRepository.findById(orderId).orElseThrow();
        assertThat(order.getStatus().getName()).isEqualTo("cancelled");
        assertThat(order.getReservation().getStatus().getName()).isEqualTo("free");
    }


    // ── Test 6: отмена оплаченного заказа ────────────────────────────────────

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("IT: cancelOrder — бросает BusinessException для paid заказа")
    void cancelOrder_throwsForPaidOrder() {
        assertThat(createdOrderId).isNotNull();

        assertThatThrownBy(() ->
                orderService.cancelOrder(new CancelOrderCommand(createdOrderId, testUser.getId())))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only unpaid");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void ensureReferenceData() {
        ensureOrderStatus("unpaid");
        ensureOrderStatus("paid");
        ensureOrderStatus("cancelled");
        ensureReservationStatus("occupied");
        ensureReservationStatus("free");
        ensurePaymentStatus("success");
        ensurePaymentStatus("failed");
        ensureEventStatus("sales_open");
        ensureEventStatus("sales_closed");
    }

    private void ensureOrderStatus(String name) {
        if (orderStatusRepository.findByName(name).isEmpty()) {
            OrderStatus s = new OrderStatus(); s.setName(name);
            orderStatusRepository.save(s);
        }
    }

    private void ensureReservationStatus(String name) {
        if (reservationStatusRepository.findByName(name).isEmpty()) {
            ReservationStatus s = new ReservationStatus(); s.setName(name);
            reservationStatusRepository.save(s);
        }
    }

    private void ensurePaymentStatus(String name) {
        if (paymentStatusRepository.findByName(name).isEmpty()) {
            PaymentStatus s = new PaymentStatus(); s.setName(name);
            paymentStatusRepository.save(s);
        }
    }

    private void ensureEventStatus(String name) {
        if (eventStatusRepository.findByName(name).isEmpty()) {
            EventStatus s = new EventStatus(); s.setName(name);
            eventStatusRepository.save(s);
        }
    }

    private User ensureUser() {
        return userRepository.findAll().stream().findFirst().orElseGet(() -> {
            Role role = new Role();
            role.setName("USER");
            roleRepository.save(role);

            User u = new User();
            u.setId(UUID.randomUUID().toString());
            u.setFirstName("Test");
            u.setLastName("User");
            u.setBirthDay(java.time.LocalDate.of(1990, 1, 1));
            u.setEmail("test@example.com");
            u.setRole(role);
            u.setCreatedAt(Instant.now());
            return userRepository.save(u);
        });
    }

    private EventSeat ensureEventSeat() {
        return eventSeatRepository.findAll().stream().findFirst().orElseGet(() ->
                buildEventSeat("A", "1", "1"));
    }

    private EventSeat ensureExtraEventSeat() {
        return buildEventSeat("B", "2", "2");
    }

    private EventSeat buildEventSeat(String section, String row, String seat) {
        Place place = new Place();
        place.setName("Test Hall");
        place.setCity("Minsk");
        place.setStreet("Main St");
        place.setSchemaRef("schema-1");
        placeRepository.save(place);

        SeatCategory category = seatCategoryRepository.findByName("STANDARD")
                .orElseGet(() -> {
                    SeatCategory c = new SeatCategory(); c.setName("STANDARD");
                    return seatCategoryRepository.save(c);
                });

        PlaceSeat placeSeat = new PlaceSeat();
        placeSeat.setPlace(place);
        placeSeat.setCategory(category);
        placeSeat.setSection(section);
        placeSeat.setRowNumber(row);
        placeSeat.setSeatNumber(seat);
        placeSeatRepository.save(placeSeat);

        EventStatus openStatus = eventStatusRepository.findByName("sales_open").orElseThrow();

        User organizer = testUser != null ? testUser : ensureUser();
        Event event = new Event();
        event.setId(UUID.randomUUID().toString());
        event.setName("Test Event " + section);
        event.setOrganizer(organizer);
        event.setStatus(openStatus);
        event.setPlace(place);
        event.setBeginDate(Instant.now().plus(7, ChronoUnit.DAYS));
        event.setEndDate(Instant.now().plus(8, ChronoUnit.DAYS));
        eventRepository.save(event);

        TicketType ticketType = ticketTypeRepository.findByName("STANDARD")
                .orElseGet(() -> {
                    TicketType t = new TicketType(); t.setName("STANDARD");
                    return ticketTypeRepository.save(t);
                });

        EventSeat es = new EventSeat();
        es.setEvent(event);
        es.setSeat(placeSeat);
        es.setTicketType(ticketType);
        es.setPrice(BigDecimal.valueOf(50));
        es.setCurrency("BYN");
        return eventSeatRepository.save(es);
    }
}
