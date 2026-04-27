package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.event.EventSeat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventSeatRepository extends JpaRepository<EventSeat,Long> {
    @EntityGraph(attributePaths = {"seat", "seat.category", "ticketType"})
    List<EventSeat> findByEvent_Id(String eventId);

    boolean existsByEventIdAndSeatId(String eventId, Integer seatId);
}
