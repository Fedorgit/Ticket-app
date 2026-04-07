package com.seating.adapters.out.persistence.entity.event;

import com.seating.adapters.out.persistence.entity.place.PlaceSeat;
import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "event_seat", uniqueConstraints = {
        @UniqueConstraint(name = "event_seat_event_id_seat_id_key", columnNames = {"event_id", "seat_id"})
})
public class EventSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private PlaceSeat seat;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    private TicketType ticketType;

    @NotNull
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Size(max = 3)
    @NotNull
    @ColumnDefault("'BYN'")
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

}