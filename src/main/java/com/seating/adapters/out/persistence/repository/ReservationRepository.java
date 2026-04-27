package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.reservation.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Set;

public interface ReservationRepository extends JpaRepository<Reservation,Long> {
    @Query("SELECT r.eventSeat.id FROM Reservation r " +
            "WHERE r.eventSeat.event.id = :eventId " +
            "AND r.status.name = 'occupied' AND r.expiresAt > :now")
    Set<Long> findOccupiedSeatIdsByEventId(@Param("eventId") String eventId,
                                           @Param("now") Instant now);

    boolean existsByEventSeat_IdAndStatus_NameAndExpiresAtAfter(
            Long eventSeatId, String statusName, Instant now);
}
