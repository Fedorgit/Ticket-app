package com.seating.adapters.out.persistence.repository;

import com.seating.adapters.out.persistence.entity.event.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, String>,
        JpaSpecificationExecutor<Event> {
}