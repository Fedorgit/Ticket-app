package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.ticket.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketTypeRepository extends JpaRepository<TicketType,Short> {
    Optional<TicketType> findByName(String name);
}
