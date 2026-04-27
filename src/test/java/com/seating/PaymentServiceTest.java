package com.seating;

import com.seating.adapters.out.persistence.entity.event.EventSeat;
import com.seating.adapters.out.persistence.entity.order.OrderStatus;
import com.seating.adapters.out.persistence.entity.order.UserOrder;
import com.seating.adapters.out.persistence.entity.payment.Payment;
import com.seating.adapters.out.persistence.entity.payment.PaymentStatus;
import com.seating.adapters.out.persistence.entity.reservation.Reservation;
import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.adapters.out.persistence.repository.*;
import com.seating.domain.exception.BusinessException;
import com.seating.domain.exception.NotFoundException;
import com.seating.domain.service.PaymentService;
import com.seating.ports.in.command.ProcessPaymentCommand;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private UserOrderRepository     userOrderRepository;
    @Mock private OrderStatusRepository   orderStatusRepository;
    @Mock private PaymentRepository       paymentRepository;
    @Mock private PaymentStatusRepository paymentStatusRepository;
    @Mock private TicketRepository        ticketRepository;

    @InjectMocks
    private PaymentService paymentService;

    // ── shared fixtures ──────────────────────────────────────────────────────

    private UserOrder makeOrder(String statusName) {
        OrderStatus status = new OrderStatus();
        status.setName(statusName);

        User user = new User();
        user.setId("user-1");

        EventSeat eventSeat = new EventSeat();
        eventSeat.setId(1L);

        Reservation reservation = new Reservation();
        reservation.setEventSeat(eventSeat);

        UserOrder order = new UserOrder();
        order.setId(10L);
        order.setStatus(status);
        order.setUser(user);
        order.setReservation(reservation);
        order.setTotalAmount(BigDecimal.valueOf(100));
        order.setCurrency("BYN");
        return order;
    }

    private ProcessPaymentCommand makeCommand() {
        return ProcessPaymentCommand.builder()
                .orderId(10L)
                .userId("user-1")
                .amount(BigDecimal.valueOf(100))
                .currency("BYN")
                .provider("stripe")
                .providerRef("pi_test_123")
                .build();
    }


    // ── processPayment ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("processPayment")
    class ProcessPayment {

        @BeforeEach
        void setupStatuses() {
            PaymentStatus success = new PaymentStatus();
            success.setName("success");
            when(paymentStatusRepository.findByName("success")).thenReturn(Optional.of(success));

            OrderStatus paid = new OrderStatus();
            paid.setName("paid");
            when(orderStatusRepository.findByName("paid")).thenReturn(Optional.of(paid));
        }

        @Test
        @DisplayName("успешно проводит оплату, создаёт Payment и Ticket")
        void success() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("unpaid")));

            String ticketId = paymentService.processPayment(makeCommand());

            // ticket id — валидный UUID
            assertThat(ticketId).matches(
                    "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

            // Payment сохранён с правильными данными
            ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
            verify(paymentRepository).save(paymentCaptor.capture());
            Payment savedPayment = paymentCaptor.getValue();
            assertThat(savedPayment.getProvider()).isEqualTo("stripe");
            assertThat(savedPayment.getProviderRef()).isEqualTo("pi_test_123");
            assertThat(savedPayment.getAmount()).isEqualByComparingTo("100");
            assertThat(savedPayment.getStatus().getName()).isEqualTo("success");

            // Заказ переведён в статус paid
            ArgumentCaptor<UserOrder> orderCaptor = ArgumentCaptor.forClass(UserOrder.class);
            verify(userOrderRepository).save(orderCaptor.capture());
            assertThat(orderCaptor.getValue().getStatus().getName()).isEqualTo("paid");

            // Ticket сохранён
            ArgumentCaptor<Ticket> ticketCaptor = ArgumentCaptor.forClass(Ticket.class);
            verify(ticketRepository).save(ticketCaptor.capture());
            Ticket savedTicket = ticketCaptor.getValue();
            assertThat(savedTicket.getId()).isEqualTo(ticketId);
            assertThat(savedTicket.getIsUsed()).isFalse();
            assertThat(savedTicket.getIssuedAt()).isNotNull();
        }

        @Test
        @DisplayName("бросает NotFoundException если заказ не найден")
        void orderNotFound() {
            when(userOrderRepository.findById(99L)).thenReturn(Optional.empty());

            ProcessPaymentCommand cmd = ProcessPaymentCommand.builder()
                    .orderId(99L)
                    .userId("user-1")
                    .amount(BigDecimal.valueOf(100))
                    .currency("BYN")
                    .provider("stripe")
                    .providerRef("pi_test_123")
                    .build();

            assertThatThrownBy(() -> paymentService.processPayment(cmd))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Order not found");

            verifyNoInteractions(paymentRepository, ticketRepository);
        }


        @Test
        @DisplayName("бросает BusinessException если заказ уже оплачен")
        void alreadyPaid() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("paid")));

            assertThatThrownBy(() -> paymentService.processPayment(makeCommand()))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already processed");

            verifyNoInteractions(paymentRepository, ticketRepository);
        }

        @Test
        @DisplayName("бросает BusinessException если заказ отменён")
        void cancelledOrder() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("cancelled")));

            assertThatThrownBy(() -> paymentService.processPayment(makeCommand()))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already processed");
        }

        @Test
        @DisplayName("каждый вызов генерирует уникальный ticketId")
        void uniqueTicketId() {
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("unpaid")));

            // Второй вызов — новый объект заказа, иначе статус уже "paid"
            UserOrder order2 = makeOrder("unpaid");
            when(userOrderRepository.findById(10L))
                    .thenReturn(Optional.of(makeOrder("unpaid")))
                    .thenReturn(Optional.of(order2));

            String id1 = paymentService.processPayment(makeCommand());

            when(userOrderRepository.findById(10L)).thenReturn(Optional.of(makeOrder("unpaid")));
            String id2 = paymentService.processPayment(makeCommand());

            assertThat(id1).isNotEqualTo(id2);
        }
    }
}
