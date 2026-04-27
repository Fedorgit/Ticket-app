package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.reservation.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationStatusRepository extends JpaRepository<ReservationStatus,Long> {
    Optional<ReservationStatus> findByName(String name);
}
