package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.event.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventStatusRepository extends JpaRepository<EventStatus, Short> {
    Optional<EventStatus> findByName(String name);
}
