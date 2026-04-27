package com.seating;

import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.reservation.Reservation;
import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.NotFoundException;
import com.seating.domain.exception.SeatAlreadyReservedException;
import com.seating.domain.service.OrderService;
import com.seating.ports.in.command.CancelOrderCommand;
import com.seating.ports.in.command.CreateOrderCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private EventSeatRepository         eventSeatRepository;
    @Mock private ReservationRepository       reservationRepository;
    @Mock private ReservationStatusRepository reservationStatusRepository;
    @Mock private UserOrderRepository         userOrderRepository;
    @Mock private OrderStatusRepository       orderStatusRepository;
    @Mock private UserRepository              userRepository;

    @InjectMocks
    private OrderService orderService;

    // ── shared fixtures ──────────────────────────────────────────────────────

    private EventSeat makeEventSeat(String statusName) {
        EventStatus eventStatus = new EventStatus();
        eventStatus.setName(statusName);

        Event event = new Event();
        event.setStatus(eventStatus);

        EventSeat seat = new EventSeat();
        seat.setId(1L);
        seat.setEvent(event);
        seat.setPrice(BigDecimal.valueOf(50));
        seat.setCurrency("BYN");
        return seat;
    }

    private UserOrder makeOrder(String statusName) {
        OrderStatus status = new OrderStatus();
        status.setName(statusName);

        Reservation reservation = new Reservation();
        reservation.setStatus(new ReservationStatus());

        UserOrder order = new UserOrder();
        order.setId(10L);
        order.setStatus(status);
        order.setReservation(reservation);
        return order;
    }

    // ── createOrder ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("createOrder")
    class CreateOrder {

        private CreateOrderCommand command;

        @BeforeEach
        void setup() {
            command = CreateOrderCommand.builder()
                    .eventSeatId(1L)
                    .userId("user-1")
                    .build();
        }


        @Test
        @DisplayName("успешно создаёт заказ и резервирование")
        void success() {
            EventSeat seat = makeEventSeat("sales_open");
            when(eventSeatRepository.findById(1L)).thenReturn(Optional.of(seat));
            when(reservationRepository.existsByEventSeat_IdAndStatus_NameAndExpiresAtAfter(
                    eq(1L), eq("occupied"), any())).thenReturn(false);
            when(userRepository.getReferenceById("user-1")).thenReturn(new User());

            ReservationStatus occupiedStatus = new ReservationStatus();
            occupiedStatus.setName("occupied");
            when(reservationStatusRepository.findByName("occupied"))
                    .thenReturn(Optional.of(occupiedStatus));

            OrderStatus unpaid = new OrderStatus();
            unpaid.setName("unpaid");
            when(orderStatusRepository.findByName("unpaid")).thenReturn(Optional.of(unpaid));

            // simulate save assigning id
            when(userOrderRepository.save(any())).thenAnswer(inv -> {
                UserOrder o = inv.getArgument(0);
                o.setId(42L);
                return o;
            });

            Long orderId = orderService.createOrder(command);

            assertThat(orderId).isEqualTo(42L);

            ArgumentCaptor<Reservation> resCaptor = ArgumentCaptor.forClass(Reservation.class);
            verify(reservationRepository).save(resCaptor.capture());
            assertThat(resCaptor.getValue().getStatus().getName()).isEqualTo("occupied");
            assertThat(resCaptor.getValue().getExpiresAt())
                    .isAfter(Instant.now().minusSeconds(1));

            ArgumentCaptor<UserOrder> orderCaptor = ArgumentCaptor.forClass(UserOrder.class);
            verify(userOrderRepository).save(orderCaptor.capture());
            assertThat(orderCaptor.getValue().getTotalAmount()).isEqualByComparingTo("50");
            assertThat(orderCaptor.getValue().getCurrency()).isEqualTo("BYN");
        }

        @Test
        @DisplayName("бросает NotFoundException если место не найдено")
        void seatNotFound() {
            when(eventSeatRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.createOrder(command))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("EventSeat not found");
        }

        @Test
        @DisplayName("бросает BusinessException если продажи не открыты")
        void salesNotOpen() {
            when(eventSeatRepository.findById(1L))
                    .thenReturn(Optional.of(makeEventSeat("sales_closed")));

            assertThatThrownBy(() -> orderService.createOrder(command))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Sales are not open");
        }

        @Test
        @DisplayName("бросает SeatAlreadyReservedException если место занято")
        void seatOccupied() {
            when(eventSeatRepository.findById(1L))
                    .thenReturn(Optional.of(makeEventSeat("sales_open")));
            when(reservationRepository.existsByEventSeat_IdAndStatus_NameAndExpiresAtAfter(
                    eq(1L), eq("occupied"), any())).thenReturn(true);

            assertThatThrownBy(() -> orderService.createOrder(command))
                    .isInstanceOf(SeatAlreadyReservedException.class)
                    .hasMessageContaining("already reserved");
        }
    }

    // ── cancelOrder ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("cancelOrder")
    class CancelOrder {

        @Test
        @DisplayName("успешно отменяет unpaid заказ и освобождает место")
        void success() {
            UserOrder order = makeOrder("unpaid");
            when(userOrderRepository.findById(10L)).thenReturn(Optional.of(order));

            OrderStatus cancelled = new OrderStatus();
            cancelled.setName("cancelled");
            when(orderStatusRepository.findByName("cancelled")).thenReturn(Optional.of(cancelled));

            ReservationStatus free = new ReservationStatus();
            free.setName("free");
            when(reservationStatusRepository.findByName("free")).thenReturn(Optional.of(free));

            orderService.cancelOrder(new CancelOrderCommand(10L, "user-1"));

            assertThat(order.getStatus().getName()).isEqualTo("cancelled");
            assertThat(order.getReservation().getStatus().getName()).isEqualTo("free");
            verify(userOrderRepository).save(order);
            verify(reservationRepository).save(order.getReservation());
        }

        @Test
        @DisplayName("бросает NotFoundException если заказ не найден")
        void orderNotFound() {
            when(userOrderRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.cancelOrder(new CancelOrderCommand(99L, "user-1")))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Order not found");
        }

        @Test
        @DisplayName("бросает BusinessException если заказ уже оплачен")
        void alreadyPaid() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("paid")));

            assertThatThrownBy(() -> orderService.cancelOrder(new CancelOrderCommand(10L, "user-1")))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Only unpaid orders");
        }

        @Test
        @DisplayName("бросает BusinessException если заказ уже отменён")
        void alreadyCancelled() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("cancelled")));

            assertThatThrownBy(() -> orderService.cancelOrder(new CancelOrderCommand(10L, "user-1")))
                    .isInstanceOf(BusinessException.class);
        }
    }
}
