package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.ticket.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, String> {
    @Query("SELECT t FROM Ticket t WHERE t.order.id IN :orderIds")
    List<Ticket> findByOrderIdIn(@Param("orderIds") Collection<Long> orderIds);

    @Query("""
    SELECT t FROM Ticket t
    JOIN FETCH t.eventSeat es
    JOIN FETCH es.event e
    JOIN FETCH e.place p
    JOIN FETCH es.seat s
    JOIN FETCH es.ticketType tt
    WHERE t.user.id = :userId
    """)
    Page<Ticket> findByUserIdWithDetails(@Param("userId") String userId, Pageable pageable);
}
